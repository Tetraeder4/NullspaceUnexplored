package net.tetraeder4.nullspaceunexplored.worldgen.levels;

import net.minecraft.util.RandomSource;
import net.tetraeder4.nullspaceunexplored.worldgen.FloorPlan;

final class OrangeLevel {
    static void generate(FloorPlan plan, RandomSource random, double openness) {
        // Reverse the dominant gallery direction on the upper floor.
        boolean alongX = plan.floorOffset > 0;
        plan.rooms((x, z) -> {
            int length = 4 + random.nextInt(5);
            int dx = alongX ? length : 2;
            int dz = alongX ? 2 : length;
            plan.room(x - dx, z - dz, x + dx, z + dz, random.nextIntBetweenInclusive(3, plan.ceiling()));
        });
        plan.partitions(6, 3);
    }
}
