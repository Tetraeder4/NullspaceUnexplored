package net.tetraeder4.nullspaceunexplored.portal;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.tetraeder4.nullspaceunexplored.NullspaceUnexplored;
import net.tetraeder4.nullspaceunexplored.block.ModBlocks;
import net.tetraeder4.nullspaceunexplored.block.custom.CeilingSupport;

import static net.tetraeder4.nullspaceunexplored.portal.DoorView.*;

final class EntranceRoom {
    // All of the entrance fits in one chunk of the existing flat carpet dimension.
    private static final BlockPos ENTRY = new BlockPos(8, 1, 3);
    private static final TicketType PRELOAD = new TicketType(600, TicketType.FLAG_LOADING);
    private static final String[] PLAN = {
            "###########",
            "#.........#",
            "#.........#",
            "#..#...#..#",
            "...#...#...",
            "...#...#...",
            "#......#..#",
            "#......#..#",
            "####...#..#",
            "#.........#",
            "#.........#",
            "#..#####..#",
            "#.........#",
            "#.........#"
    };

    static void register() {
        Registry.register(BuiltInRegistries.TICKET_TYPE, NullspaceUnexplored.id("entrance"), PRELOAD);
    }

    static void preload(ServerLevel level) {
        // Schedule just the entrance chunk, without simulation or a persistent force-load.
        if (level != null) level.getChunkSource().addTicketWithRadius(PRELOAD, ChunkPos.containing(ENTRY), 0);
    }

    static BlockPos findLanding(ServerLevel level) {
        for (BlockPos pos : BlockPos.withinManhattan(ENTRY, 5, 0, 5)) {
            if (isSafe(level, pos)) return pos.immutable();
        }
        return null;
    }

    static boolean isSafe(ServerLevel level, BlockPos pos) {
        return level.getWorldBorder().isWithinBounds(pos)
                && level.getBlockState(pos.below()).is(ModBlocks.BACKROOMS_CARPET_BLOCK)
                && level.getBlockState(pos).isAir() && level.getBlockState(pos.above()).isAir();
    }

    private static boolean untouched(ServerLevel level) {
        for (BlockPos pos : BlockPos.betweenClosed(ENTRY.offset(-5, 0, -BEHIND), ENTRY.offset(5, 3, 11))) {
            if (!level.getBlockState(pos).isAir()) return false;
            if (pos.getY() == ENTRY.getY() && !level.getBlockState(pos.below()).is(ModBlocks.BACKROOMS_CARPET_BLOCK)) {
                return false;
            }
        }
        return true;
    }

    private static byte planned(int x, int y, int z) {
        if (y == 0) return CARPET;
        if (y == HEIGHT - 1) return x % 4 == 1 && z % 4 == 1 ? LIGHT : CEILING;
        return PLAN[z + BEHIND].charAt(x) == '#' ? WALL : AIR;
    }

    // Preview the planned room without placing anything until someone walks through.
    static byte[] snapshot(ServerLevel level, BlockPos landing) {
        boolean generate = landing.equals(ENTRY) && untouched(level);
        byte[] blocks = new byte[SIZE];
        for (int z = 0; z < DEPTH; z++) {
            int localZ = z - BEHIND;
            for (int y = 0; y < HEIGHT; y++) {
                for (int x = 0; x < WIDTH; x++) {
                    int i = index(x, y, z);
                    if (generate) {
                        byte block = planned(x, y, localZ);
                        blocks[i] = pack(block, block == LIGHT ? 15 : 0);
                    } else {
                        BlockPos pos = landing.offset(x - WIDTH / 2, y - 1, localZ);
                        blocks[i] = pack(material(level.getBlockState(pos)), level.getBrightness(LightLayer.BLOCK, pos));
                    }
                }
            }
        }
        if (generate) lightPreview(blocks);
        return blocks;
    }

    // The first doorway previews a room that hasn't been placed yet. Spread light from
    // its panels one level per block, brightest first, so walls cast the same shadows.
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

    static void prepare(ServerLevel level, BlockPos landing) {
        if (!landing.equals(ENTRY) || !untouched(level)) return;

        BlockState panel = ModBlocks.CEILING_SUPPORT.defaultBlockState();
        BlockState ceiling = panel.setValue(CeilingSupport.TYPE, CeilingSupport.Type.CEILING_PANEL);
        BlockState light = panel.setValue(CeilingSupport.TYPE, CeilingSupport.Type.LIGHT_PANEL);
        for (int z = -BEHIND; z < DEPTH - BEHIND; z++) {
            for (int y = 1; y < HEIGHT; y++) {
                for (int x = 0; x < WIDTH; x++) {
                    BlockState state = switch (planned(x, y, z)) {
                        case WALL -> ModBlocks.BACKROOMS_WALL_BLOCK.defaultBlockState();
                        case CEILING -> ceiling;
                        case LIGHT -> light;
                        default -> null;
                    };
                    if (state != null) {
                        level.setBlock(landing.offset(x - WIDTH / 2, y - 1, z), state, Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
    }
}
