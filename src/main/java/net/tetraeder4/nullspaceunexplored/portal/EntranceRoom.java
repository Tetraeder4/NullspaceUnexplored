package net.tetraeder4.nullspaceunexplored.portal;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.AABB;
import net.tetraeder4.nullspaceunexplored.NullspaceUnexplored;
import net.tetraeder4.nullspaceunexplored.block.ModBlocks;
import net.tetraeder4.nullspaceunexplored.block.custom.CeilingSupport;
import net.tetraeder4.nullspaceunexplored.worldgen.EntranceTemplate;
import net.tetraeder4.nullspaceunexplored.worldgen.NullspaceGenerator;

import static net.tetraeder4.nullspaceunexplored.portal.DoorView.*;

final class EntranceRoom {
    private static final TicketType PRELOAD = new TicketType(600, TicketType.FLAG_LOADING);

    static void register() {
        Registry.register(BuiltInRegistries.TICKET_TYPE, NullspaceUnexplored.id("entrance"), PRELOAD);
    }

    static void preload(ServerLevel level, BlockPos landing) {
        // The room straddles the middle of its sector. Load all four pieces.
        for (int x = 0; x < WIDTH; x += WIDTH - 1) {
            for (int z = 0; z < DEPTH; z += DEPTH - 1) {
                var chunk = ChunkPos.containing(landing.offset(x - WIDTH / 2, 0, z - BEHIND));
                level.getChunkSource().addTicketWithRadius(PRELOAD, chunk, 0);
            }
        }
    }

    // Cover both ends of a moving border's tick. Vanilla's zero-argument
    // getters read the previous size during interpolation.
    private record Bounds(double minX, double maxX, double minZ, double maxZ) {
        private static final double MARGIN = 0.31; // half a standing player's width plus rounding room

        static Bounds of(WorldBorder border) {
            return new Bounds(Math.max(border.getMinX(), border.getMinX(1)),
                    Math.min(border.getMaxX(), border.getMaxX(1)),
                    Math.max(border.getMinZ(), border.getMinZ(1)),
                    Math.min(border.getMaxZ(), border.getMaxZ(1)));
        }

        boolean contains(BlockPos pos) {
            double x = pos.getX() + 0.5, z = pos.getZ() + 0.5;
            return x >= minX + MARGIN && x <= maxX - MARGIN && z >= minZ + MARGIN && z <= maxZ - MARGIN;
        }
    }

    static BlockPos findLanding(ServerLevel level) {
        var chunks = level.getChunkSource();
        if (!(chunks.getGenerator() instanceof NullspaceGenerator generator)) return null;
        Bounds border = Bounds.of(level.getWorldBorder());
        int minX = (int) Math.ceil(border.minX + Bounds.MARGIN - 0.5);
        int maxX = (int) Math.floor(border.maxX - Bounds.MARGIN - 0.5);
        int minZ = (int) Math.ceil(border.minZ + Bounds.MARGIN - 0.5);
        int maxZ = (int) Math.floor(border.maxZ - Bounds.MARGIN - 0.5);
        if (minX > maxX || minZ > maxZ) return null;

        BlockPos landing = generator.findEntrance(chunks.randomState(), level.getRandom(), minX, maxX, minZ, maxZ,
                pos -> matchesTemplate(level, pos, false));
        if (landing != null) preload(level, landing);
        return landing;
    }

    static boolean insideBorder(ServerLevel level, BlockPos pos) {
        return Bounds.of(level.getWorldBorder()).contains(pos);
    }

    static boolean insideBorder(ServerLevel level, AABB box) {
        Bounds bounds = Bounds.of(level.getWorldBorder());
        return box.minX >= bounds.minX && box.maxX <= bounds.maxX && box.minZ >= bounds.minZ && box.maxZ <= bounds.maxZ;
    }

    static boolean isSafe(ServerLevel level, BlockPos pos) {
        return insideBorder(level, pos) && matchesTemplate(level, pos, true);
    }

    static boolean ready(ServerLevel level, BlockPos landing) {
        for (int x = 0; x < WIDTH; x += WIDTH - 1) {
            for (int z = 0; z < DEPTH; z += DEPTH - 1) {
                int wx = landing.getX() + x - WIDTH / 2;
                int wz = landing.getZ() + z - BEHIND;
                if (level.getChunkSource().getChunkNow(wx >> 4, wz >> 4) == null) return false;
            }
        }
        return true;
    }

    // Reject old terrain or edited entrances instead of overwriting player builds.
    // Only the final crossing may wait for a chunk that hasn't finished preloading.
    private static boolean matchesTemplate(ServerLevel level, BlockPos landing, boolean crossing) {
        for (int z = 0; z < DEPTH; z++) {
            for (int x = 0; x < WIDTH; x++) {
                BlockPos base = landing.offset(x - WIDTH / 2, -1, z - BEHIND);
                var chunk = level.getChunkSource().getChunkNow(base.getX() >> 4, base.getZ() >> 4);
                if (chunk == null) {
                    if (!crossing) continue;
                    chunk = level.getChunk(base.getX() >> 4, base.getZ() >> 4);
                }
                for (int y = 0; y < HEIGHT; y++) {
                    BlockState actual = chunk.getBlockState(base.above(y));
                    // The surrounding ceiling height determines which panels need
                    // an edge cover. The template still requires the exact panel type.
                    if (actual.is(ModBlocks.CEILING_SUPPORT)) {
                        actual = actual.setValue(CeilingSupport.ENCLOSED, false);
                    }
                    if (actual != EntranceTemplate.block(x, y, z)) return false;
                }
            }
        }
        return true;
    }

    static byte[] snapshot(ServerLevel level, BlockPos landing) {
        var chunks = level.getChunkSource();
        byte[] blocks = new byte[SIZE];
        boolean planned = false;
        for (int z = 0; z < DEPTH; z++) {
            for (int x = 0; x < WIDTH; x++) {
                int wx = landing.getX() + x - WIDTH / 2, wz = landing.getZ() + z - BEHIND;
                var loaded = chunks.getChunkNow(wx >> 4, wz >> 4);
                planned |= loaded == null;
                for (int y = 0; y < HEIGHT; y++) {
                    int wy = landing.getY() - 1 + y;
                    if (loaded == null) {
                        byte block = material(EntranceTemplate.block(x, y, z));
                        blocks[index(x, y, z)] = pack(block, block == LIGHT ? 15 : 0);
                    } else {
                        BlockPos pos = new BlockPos(wx, wy, wz);
                        blocks[index(x, y, z)] = pack(material(loaded.getBlockState(pos)), level.getBrightness(LightLayer.BLOCK, pos));
                    }
                }
            }
        }
        if (planned) lightPreview(blocks);
        return blocks;
    }

    // Spread light from panels through planned air, one block per light level.
    private static void lightPreview(byte[] blocks) {
        for (int light = 15; light > 1; light--) {
            for (int i = 0; i < SIZE; i++) {
                if (lightLevel(blocks[i]) != light) continue;
                int x = i % WIDTH;
                int y = i / WIDTH % HEIGHT;
                int z = i / (WIDTH * HEIGHT);
                if (x > 0) illuminate(blocks, i - 1, light - 1);
                if (x < WIDTH - 1) illuminate(blocks, i + 1, light - 1);
                if (y > 0) illuminate(blocks, i - WIDTH, light - 1);
                if (y < HEIGHT - 1) illuminate(blocks, i + WIDTH, light - 1);
                if (z > 0) illuminate(blocks, i - WIDTH * HEIGHT, light - 1);
                if (z < DEPTH - 1) illuminate(blocks, i + WIDTH * HEIGHT, light - 1);
            }
        }
    }

    private static void illuminate(byte[] blocks, int i, int light) {
        int material = materialId(blocks[i]);
        if ((material == AIR || material == CEILING) && lightLevel(blocks[i]) < light) {
            blocks[i] = pack((byte) material, light);
        }
    }

    private static byte material(BlockState state) {
        if (state.isAir()) return AIR;
        if (state.is(ModBlocks.BACKROOMS_CARPET_BLOCK)) return CARPET;
        if (state.is(ModBlocks.CEILING_SUPPORT)) {
            return state.getValue(CeilingSupport.TYPE) == CeilingSupport.Type.LIGHT_PANEL ? LIGHT : CEILING;
        }
        return WALL;
    }
}
