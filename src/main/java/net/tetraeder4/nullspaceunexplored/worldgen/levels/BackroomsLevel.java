package net.tetraeder4.nullspaceunexplored.worldgen.levels;

import net.minecraft.util.RandomSource;
import net.tetraeder4.nullspaceunexplored.worldgen.FloorPlan;

final class BackroomsLevel {
    static void generate(FloorPlan plan, RandomSource random, double openness) {
        int span = 2 + (int) (openness * 4);
        plan.rooms((x, z) -> plan.room(x - 1 - random.nextInt(span), z - 1 - random.nextInt(span),
                x + 2 + random.nextInt(span), z + 2 + random.nextInt(span),
                random.nextIntBetweenInclusive(3, plan.ceiling())));
        plan.partitions(10, 4);
    }
}
