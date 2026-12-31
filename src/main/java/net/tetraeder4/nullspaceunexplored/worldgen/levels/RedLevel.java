package net.tetraeder4.nullspaceunexplored.worldgen.levels;

import net.minecraft.util.RandomSource;
import net.tetraeder4.nullspaceunexplored.worldgen.FloorPlan;

final class RedLevel {
    static void generate(FloorPlan plan, RandomSource random, double openness) {
        plan.rooms((x, z) -> plan.room(x - 4, z - 4, x + 4, z + 4, plan.ceiling()));
        int spacing = openness > 0.5 ? 6 : 4;
        int firstX = Math.floorMod(3 - plan.originX, spacing);
        int firstZ = Math.floorMod(3 - plan.originZ, spacing);
        for (int z = firstZ; z < FloorPlan.SIZE; z += spacing) {
            for (int x = firstX; x < FloorPlan.SIZE; x += spacing) plan.pillar(x, z);
        }
        plan.partitions(4, 6);
    }
}
