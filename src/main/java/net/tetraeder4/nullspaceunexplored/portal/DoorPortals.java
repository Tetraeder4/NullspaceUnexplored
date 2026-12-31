package net.tetraeder4.nullspaceunexplored.portal;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import net.tetraeder4.nullspaceunexplored.NullspaceUnexplored;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class DoorPortals {
    public static final ResourceKey<Level> BACKROOMS = ResourceKey.create(Registries.DIMENSION,
            NullspaceUnexplored.id("backrooms"));
    private static final int CHANCE_PERCENT = 1;
    private static final Set<UUID> guaranteed = new HashSet<>();
    private static final Map<Integer, Portal> active = new HashMap<>();
    private static int nextViewId;

    public static void register() {
        EntranceRoom.register();
        PayloadTypeRegistry.clientboundPlay().register(DoorView.TYPE, DoorView.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(DoorCrossing.TYPE, DoorCrossing.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(DoorSight.TYPE, DoorSight.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(DoorSight.TYPE, (notice, context) -> {
            Portal portal = active.get(notice.id());
            if (portal == null) return;
            Observer observer = portal.observers.get(context.player());
            if (observer != null) observer.visibleTicks = notice.visible() ? 60 : 0;
        });
        // Also catch a frame broken and replaced by another player within one tick.
        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, entity) -> {
            for (Portal portal : active.values()) {
                if (portal.source == level && portal.frame.contains(pos)) portal.invalidated = true;
            }
        });
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) ->
                dispatcher.register(Commands.literal("nullspace")
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.literal("nextdoor").executes(context -> {
                            guaranteed.add(context.getSource().getPlayerOrException().getUUID());
                            context.getSource().sendSuccess(
                                    () -> Component.translatable("commands.nullspaceunexplored.nextdoor"), false);
                            return 1;
                        }))));

        ServerTickEvents.END_SERVER_TICK.register(server -> active.values().removeIf(portal -> !portal.tick()));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            for (Portal portal : active.values()) portal.observers.remove(handler.player);
            guaranteed.remove(handler.player.getUUID());
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            active.clear();
            guaranteed.clear();
        });
    }

    public static void onDoorUse(ServerPlayer player, BlockPos clicked, BlockState state) {
        ServerLevel level = player.level();
        if (level.dimension() == BACKROOMS || player.isSpectator() || !(state.getBlock() instanceof DoorBlock)) return;

        BlockPos lower = state.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER ? clicked.below() : clicked;
        UUID id = player.getUUID();
        // A close and reopen in the same tick still ends the previous opening.
        for (Portal portal : active.values()) {
            if (portal.source == level && portal.frame.lower().equals(lower)) portal.invalidated = true;
        }
        if (!state.getValue(DoorBlock.OPEN)) return;
        Frame frame = Frame.at(lower, state);
        if (!frame.intact(level)) return;
        if (!guaranteed.remove(id) && level.getRandom().nextInt(100) >= CHANCE_PERCENT) return;

        ServerLevel target = level.getServer().getLevel(BACKROOMS);
        BlockPos landing = target == null ? null : EntranceRoom.findLanding(target);
        if (landing == null || !ServerPlayNetworking.canSend(player, DoorView.TYPE)) {
            player.sendSystemMessage(Component.translatable("message.nullspaceunexplored.unavailable"));
            return;
        }

        // Determine the opener's side from the closed leaf. Recess the portal to the
        // far edge of the frame so the swung-open door stays in front of it.
        Direction facing = state.getValue(DoorBlock.FACING);
        Vec3 closed = lower.getBottomCenter().relative(facing, -13.0 / 32);
        Direction forward = closed.subtract(player.position()).dot(facing.getUnitVec3()) >= 0
                ? facing : facing.getOpposite();
        boolean hingeLeft = (state.getValue(DoorBlock.HINGE) == DoorHingeSide.LEFT) == (forward == facing);
        Vec3 bottom = lower.getBottomCenter().relative(forward, 0.499);
        DoorView view = new DoorView(++nextViewId, bottom, forward, hingeLeft, EntranceRoom.snapshot(target, landing));
        Portal portal = new Portal(level, frame, view, landing);
        active.put(view.id(), portal);
        portal.trackPlayers();
    }

    private record Frame(BlockPos lower, BlockState openState, List<BlockPos> supports) {
        static Frame at(BlockPos pos, BlockState state) {
            Direction side = state.getValue(DoorBlock.FACING).getClockWise();
            BlockPos a = pos.relative(side);
            BlockPos b = pos.relative(side.getOpposite());
            return new Frame(pos.immutable(), state.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER),
                    List.of(pos.below(), pos.above(2), a, a.above(), b, b.above()));
        }

        boolean contains(BlockPos pos) {
            return lower.equals(pos) || lower.above().equals(pos) || supports.contains(pos);
        }

        boolean intact(ServerLevel level) {
            if (level.getBlockState(lower) != openState
                    || level.getBlockState(lower.above()) != openState.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER)) {
                return false;
            }
            for (BlockPos pos : supports) {
                if (!level.isLoaded(pos) || !level.getBlockState(pos).isCollisionShapeFullBlock(level, pos)) return false;
            }
            return true;
        }
    }

    private static final class Observer {
        Vec3 previous;
        int visibleTicks = 60; // Allow time for the first rendered frame and network round trip.

        Observer(ServerPlayer player) {
            previous = player.position();
        }
    }

    private static final class Portal {
        private final ServerLevel source;
        private final Frame frame;
        private DoorView view;
        private BlockPos landing;
        private boolean checkedRoom;
        private final Map<ServerPlayer, Observer> observers = new HashMap<>();
        private boolean invalidated;

        Portal(ServerLevel source, Frame frame, DoorView view, BlockPos landing) {
            this.source = source;
            this.frame = frame;
            this.view = view;
            this.landing = landing;
        }

        void trackPlayers() {
            var tracking = PlayerLookup.tracking(source, frame.lower());
            observers.keySet().removeIf(player -> {
                if (player.level() == source && player.isAlive() && tracking.contains(player)) return false;
                ServerPlayNetworking.send(player, view.closed());
                return true;
            });
            for (ServerPlayer player : tracking) {
                if (player.level() != source || !player.isAlive() || observers.containsKey(player)
                        || !ServerPlayNetworking.canSend(player, DoorView.TYPE)) continue;
                observers.put(player, new Observer(player));
                ServerPlayNetworking.send(player, view);
            }
        }

        private boolean close() {
            for (ServerPlayer player : observers.keySet()) ServerPlayNetworking.send(player, view.closed());
            return false;
        }

        boolean tick() {
            if (invalidated || !source.isLoaded(frame.lower()) || !frame.intact(source)) return close();
            trackPlayers();
            if (observers.values().stream().noneMatch(observer -> observer.visibleTicks > 0)) return close();

            ServerLevel target = source.getServer().getLevel(BACKROOMS);
            if (target == null) return close();
            boolean replace = !EntranceRoom.insideBorder(target, landing);
            if (!replace && !checkedRoom && EntranceRoom.ready(target, landing)) {
                // Preloading can reveal edited terrain or chunks from an earlier generator.
                replace = !EntranceRoom.isSafe(target, landing);
                checkedRoom = true;
            }
            if (replace) {
                // Update the destination for everyone together.
                BlockPos replacement = EntranceRoom.findLanding(target);
                if (replacement == null) return close();
                landing = replacement;
                checkedRoom = false;
                view = new DoorView(view.id(), view.bottom(), view.forward(), view.hingeLeft(),
                        EntranceRoom.snapshot(target, landing));
                for (ServerPlayer observer : observers.keySet()) ServerPlayNetworking.send(observer, view);
            } else if (source.getServer().getTickCount() % 400 == 0) {
                EntranceRoom.preload(target, landing);
            }

            boolean watched = false;
            var iterator = observers.entrySet().iterator();
            while (iterator.hasNext()) {
                var entry = iterator.next();
                ServerPlayer player = entry.getKey();
                Observer observer = entry.getValue();
                if (!player.isSpectator() && crossed(player, observer.previous)) {
                    if (!enter(player, target)) return close();
                    ServerPlayNetworking.send(player, view.closed());
                    iterator.remove();
                    continue;
                }
                observer.previous = player.position();
                if (observer.visibleTicks > 0) {
                    observer.visibleTicks--;
                    watched = true;
                }
            }
            if (!watched) return close();
            return true;
        }

        private boolean crossed(ServerPlayer player, Vec3 previous) {
            Vec3 normal = view.forward().getUnitVec3();
            Vec3 now = player.position();
            if (previous.distanceToSqr(now) > 16 * 16) return false; // Discontinuous movement, e.g. /tp.
            double before = view.bottom().subtract(previous).dot(normal);
            double distance = view.bottom().subtract(now).dot(normal);
            // Cross near eye level, unless a wall immediately behind the door stops the player first.
            double threshold = player.horizontalCollision ? player.getBbWidth() / 2 : 0.05;
            if (before > 0 && distance < before && distance <= threshold) {
                double t = Math.clamp((before - threshold) / (before - distance), 0.0, 1.0);
                Vec3 crossing = previous.lerp(now, t).subtract(view.bottom());
                return view.insideWidth(crossing) && crossing.y >= -0.5 && crossing.y < 2;
            }
            return false;
        }

        private boolean enter(ServerPlayer player, ServerLevel target) {
            if (!EntranceRoom.isSafe(target, landing)) {
                player.sendSystemMessage(Component.translatable("message.nullspaceunexplored.unavailable"));
                return false;
            }
            // The door plane maps to the north edge of the landing block, facing south.
            Vec3 offset = player.position().subtract(view.bottom());
            double x = offset.dot(view.forward().getCounterClockWise().getUnitVec3());
            double z = offset.dot(view.forward().getUnitVec3());
            Vec3 destination = landing.getBottomCenter().add(Math.clamp(x, -0.49, 0.49),
                    Math.clamp(offset.y, 0.0, 1.2), Math.clamp(z, 0.01, 0.99) - 0.5);
            var box = player.getBoundingBox().move(destination.subtract(player.position()));
            if (!EntranceRoom.insideBorder(target, box) || !target.noCollision(player, box) || target.containsAnyLiquid(box)) {
                destination = landing.getBottomCenter();
                box = player.getBoundingBox().move(destination.subtract(player.position()));
                if (!EntranceRoom.insideBorder(target, box) || !target.noCollision(player, box) || target.containsAnyLiquid(box)) {
                    player.sendSystemMessage(Component.translatable("message.nullspaceunexplored.unavailable"));
                    return false;
                }
            }

            if (ServerPlayNetworking.canSend(player, DoorCrossing.TYPE)) {
                ServerPlayNetworking.send(player, new DoorCrossing(view.id(), landing));
            }
            // Vanilla rotates both the server's movement and the client's predicted velocity.
            var transition = new TeleportTransition(target, destination, Vec3.ZERO, -view.forward().toYRot(), 0,
                    Relative.union(Relative.ROTATION, Relative.DELTA), TeleportTransition.DO_NOTHING);
            if (player.teleport(transition) == null) return false;
            player.resetFallDistance();
            return true;
        }
    }
}
