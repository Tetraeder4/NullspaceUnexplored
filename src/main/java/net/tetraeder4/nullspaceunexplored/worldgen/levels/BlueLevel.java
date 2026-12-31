package net.tetraeder4.nullspaceunexplored.worldgen.levels;

import net.minecraft.util.RandomSource;
import net.tetraeder4.nullspaceunexplored.worldgen.FloorPlan;

final class BlueLevel {
    static void generate(FloorPlan plan, RandomSource random, double openness) {
        plan.rooms((x, z) -> {
            int radius = random.nextIntBetweenInclusive(2, 3);
            plan.room(x - radius, z - radius, x + radius, z + radius, random.nextIntBetweenInclusive(3, plan.ceiling()));
        });
    }
}
