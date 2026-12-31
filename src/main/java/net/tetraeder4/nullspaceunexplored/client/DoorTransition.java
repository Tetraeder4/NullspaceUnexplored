package net.tetraeder4.nullspaceunexplored.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Util;
import net.tetraeder4.nullspaceunexplored.mixin.AttackTimersAccessor;
import net.tetraeder4.nullspaceunexplored.mixin.PlayerHandAccessor;
import net.tetraeder4.nullspaceunexplored.portal.DoorPortals;

public final class DoorTransition {
    private static BlockPos pending;
    private static int pendingId;
    private static Direction forward;
    private static BlockPos landing;
    private static Screen fallback;
    private static long started;
    private static long fadeStart;

    static void expect(int id, BlockPos pos, Direction direction) {
        pendingId = id;
        pending = pos;
        forward = direction;
    }

    public static boolean begin(Minecraft client, Screen screen, LocalPlayer newPlayer) {
        LocalPlayer old = client.player;
        if (pending == null || old == null || newPlayer.level().dimension() != DoorPortals.BACKROOMS) {
            reset();
            return false;
        }

        carryAttackState(old, newPlayer);
        if (client.screen != null || !client.options.getCameraType().isFirstPerson()) {
            reset();
            return false;
        }

        landing = pending;
        pending = null;
        fallback = screen;
        started = Util.getMillis();
        fadeStart = 0;

        // Vanilla replaces LocalPlayer on a dimension change. Carry over the first-person
        // hand angles and walk phase so the new player doesn't start looking from yaw zero.
        float turn = -forward.toYRot();
        newPlayer.yRotO = old.getYRot();
        newPlayer.xRotO = old.getXRot();
        newPlayer.yBob = old.yBob + turn;
        newPlayer.yBobO = old.yBobO + turn;
        newPlayer.xBob = old.xBob;
        newPlayer.xBobO = old.xBobO;
        newPlayer.avatarState().addWalkDistance(old.avatarState().getInterpolatedWalkDistance(1));
        newPlayer.avatarState().tick(old.position(), old.getDeltaMovement());
        newPlayer.avatarState().updateBob(old.avatarState().getInterpolatedBob(1));
        return true;
    }

    private static void carryAttackState(LocalPlayer old, LocalPlayer replacement) {
        AttackTimersAccessor previous = (AttackTimersAccessor) old;
        AttackTimersAccessor current = (AttackTimersAccessor) replacement;
        current.nullspace$setAttackTicks(previous.nullspace$getAttackTicks());
        current.nullspace$setSwapTicks(previous.nullspace$getSwapTicks());

        // Player.tick resets both timers on a main-hand change. Preserve its comparison
        // baseline so the incoming inventory sync doesn't look like a weapon switch.
        var lastItem = ((PlayerHandAccessor) old).nullspace$getLastMainHandItem();
        ((PlayerHandAccessor) replacement).nullspace$setLastMainHandItem(lastItem.copy());
        replacement.getInventory().setSelectedSlot(old.getInventory().getSelectedSlot());
    }

    static void tick(Minecraft client) {
        if (landing == null) return;
        if (client.level == null || client.level.dimension() != DoorPortals.BACKROOMS
                || client.player == null || !client.player.isAlive()) {
            reset();
        } else if (client.player.connection.hasClientLoaded()) {
            if (fadeStart == 0) fadeStart = Util.getMillis();
            if (opacity() == 0) reset();
        } else if (Util.getMillis() - started > 2000) {
            // A slow connection should still get the normal loading UI.
            if (client.screen == null) client.setScreen(fallback);
            reset();
        }
    }

    static BlockPos landing() {
        return landing;
    }

    static int opacity() {
        if (fadeStart == 0) return 255;
        return (int) (255 * Math.clamp(1.0 - (Util.getMillis() - fadeStart) / 180.0, 0.0, 1.0));
    }

    static void cancelPending(int id) {
        if (pendingId == id) pending = null;
    }

    static void reset() {
        pending = null;
        landing = null;
        fallback = null;
    }
}
