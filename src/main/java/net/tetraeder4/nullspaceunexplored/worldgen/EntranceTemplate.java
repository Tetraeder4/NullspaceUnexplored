package net.tetraeder4.nullspaceunexplored.worldgen;

import net.minecraft.world.level.block.state.BlockState;
import net.tetraeder4.nullspaceunexplored.block.ModBlocks;

/** Original doorway room, always facing south. X and Z locate the player's feet in the sector. */
public final class EntranceTemplate {
    public static final int WIDTH = 11, HEIGHT = 5, BEHIND = 2, DEPTH = 14;
    static final int X = 16, Z = 11;
    private static final int LEFT = X - WIDTH / 2, NORTH = Z - BEHIND;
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

    static void prepare(FloorPlan floor) {
        // The two side exits and the open south end all join the connected rooms.
        floor.room(LEFT - 2, NORTH - 2, LEFT + WIDTH + 1, NORTH + DEPTH + 1, 3);
    }

    public static BlockState block(int u, int dy, int v) {
        if (dy == 0) return ModBlocks.BACKROOMS_CARPET_BLOCK.defaultBlockState();
        if (dy == HEIGHT - 1) return u % 4 == 1 && (v - BEHIND) % 4 == 1 ? LevelSpec.LIGHT : LevelSpec.TILE;
        return PLAN[v].charAt(u) == '#' ? ModBlocks.BACKROOMS_WALL_BLOCK.defaultBlockState() : FloorPlan.AIR;
    }

    static void write(BlockState[] column, int x, int z, FloorPlan floor) {
        int u = x - LEFT, v = z - NORTH;
        if (u < 0 || u >= PLAN[0].length() || v < 0 || v >= PLAN.length) return;
        int y = floor.y;
        LevelSpec level = floor.level;
        for (int dy = 0; dy < HEIGHT; dy++) column[y + dy] = block(u, dy, v);
        // Close off any taller room originally carved over the template.
        for (int dy = HEIGHT; dy <= level.ceiling() + 1; dy++) column[y + dy] = level.wall();
    }
}
