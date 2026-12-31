package net.tetraeder4.nullspaceunexplored.worldgen.levels;

import net.minecraft.util.RandomSource;
import net.tetraeder4.nullspaceunexplored.worldgen.FloorPlan;

final class PurpleLevel {
    static void generate(FloorPlan plan, RandomSource random, double openness) {
        plan.rooms((x, z) -> {
            int radius = 1 + random.nextInt(3);
            plan.room(x - radius, z - 2, x + radius, z + 1, 3);
            if (random.nextDouble() < openness) plan.room(x - 1, z - 3, x + 1, z + 3, plan.ceiling());
        });
        plan.partitions(12, 3);
    }
}
