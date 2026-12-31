package net.tetraeder4.nullspaceunexplored.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.tetraeder4.nullspaceunexplored.block.ModBlocks;

import java.util.Arrays;

import static net.tetraeder4.nullspaceunexplored.worldgen.FloorPlan.AIR;

enum VerticalLink {
    NONE, STAIRS, ATRIUM, PIT, SMALL_X, SMALL_Z;

    // Opposite halves of a shuffled district are allocated to even and odd
    // floor pairs. An arriving stair and the next outgoing stair cannot overlap.
    static VerticalLink choose(int slot, int pair, boolean betweenLevels, PositionalRandomFactory seeds, int sx, int sz) {
        int position = pair % 2 == 0 ? slot : 8 - slot;
        if (position >= 4) return NONE;
        int rx = Math.floorDiv(sx, 3), rz = Math.floorDiv(sz, 3);
        int main = seeds.at(rx, 42000 + pair, rz).nextInt(4);
        if (betweenLevels) {
            // Each 2x2 group of districts keeps one two-way route. The other
            // three districts each have a single drop to the level below.
            if (position != main) return NONE;
            int stairDistrict = seeds.at(Math.floorDiv(rx, 2), 43000 + pair, Math.floorDiv(rz, 2)).nextInt(4);
            int district = Math.floorMod(rz, 2) * 2 + Math.floorMod(rx, 2);
            return district == stairDistrict ? STAIRS : PIT;
        }
        if (position == main) return ATRIUM;
        return seeds.at(sx, 41000 + pair, sz).nextBoolean() ? SMALL_X : SMALL_Z;
    }

    // Leave a walkable bypass around the opening on both floors. Each of these
    // rooms intersects at least one of the four innermost connected room centers.
    void prepare(FloorPlan plan) {
        switch (this) {
            case NONE -> {}
            case PIT -> plan.room(11, 11, 20, 20, 3);
            case SMALL_X -> plan.room(9, 12, 22, 19, 3);
            case SMALL_Z -> plan.room(12, 9, 19, 22, 3);
            case STAIRS -> plan.room(8, 11, 23, 20, plan.ceiling());
            case ATRIUM -> plan.room(8, 8, 23, 23, plan.ceiling());
        }
    }

    void write(BlockState[] column, int x, int z, FloorPlan lower, FloorPlan upper) {
        if (this == NONE || x < 10 || x > 21 || z < 10 || z > 21) return;
        int low = lower.y, high = upper.y;
        if (this == PIT) {
            if (x >= 14 && x <= 16 && z >= 14 && z <= 16) {
                Arrays.fill(column, low + 1, high + 1, AIR);
                column[low] = Blocks.WATER.defaultBlockState();
            }
            return;
        }

        boolean compact = this == SMALL_X || this == SMALL_Z;
        int along = this == SMALL_Z ? z : x;
        int across = this == SMALL_Z ? x : z;
        int run = compact ? 6 : 8;
        int startX = 16 - run / 2;
        int endX = startX + run;
        int halfWidth = compact ? 2 : 3;
        boolean inStairs = along >= startX - 2 && along < endX + 2
                && across >= 16 - halfWidth && across < 16 + halfWidth;
        if (!inStairs && this != ATRIUM) return;
        Arrays.fill(column, low + 1, high + 1, AIR);
        if (!inStairs) {
            if ((x == 10 || x == 21) && (z == 10 || z == 21)) {
                Arrays.fill(column, low + 1, high + 1, lower.level.wall());
            }
            return;
        }

        Direction forward = this == SMALL_Z ? Direction.SOUTH : Direction.EAST;
        int rise = high - low;
        int flights = (rise + run - 1) / run;
        for (int i = 0; i < flights; i++) {
            boolean outbound = i % 2 == 0;
            int start = low + i * rise / flights;
            int end = low + (i + 1) * rise / flights;
            if (outbound ? along >= endX : along < startX) {
                column[end] = across == 15 ? Blocks.SEA_LANTERN.defaultBlockState() : LevelSpec.BRICK;
            } else if (along >= startX && along < endX
                    && (outbound ? across < 16 - halfWidth + 2 : across >= 16 + halfWidth - 2)) {
                int step = outbound ? along - startX + 1 : endX - along;
                if (start + step <= end) {
                    column[start + step] = ModBlocks.YELLOW_WALL_STAIRS.defaultBlockState()
                            .setValue(StairBlock.FACING, outbound ? forward : forward.getOpposite());
                } else {
                    column[end] = LevelSpec.BRICK;
                }
            }
        }
    }
}
