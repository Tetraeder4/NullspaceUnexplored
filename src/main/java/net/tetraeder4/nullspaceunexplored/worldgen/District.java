package net.tetraeder4.nullspaceunexplored.worldgen;

import net.minecraft.world.level.levelgen.PositionalRandomFactory;

/** One entrance and two disjoint sets of four connector sites per 3x3 sectors. */
final class District {
    static final int SIZE = 3 * FloorPlan.SIZE;
    static final int ENTRANCE = 4;
    private final int[] sectors = {0, 1, 2, 3, 4, 5, 6, 7, 8};

    District(PositionalRandomFactory seeds, int rx, int rz) {
        var random = seeds.at(rx, 40000, rz);
        for (int i = sectors.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int tmp = sectors[i];
            sectors[i] = sectors[j];
            sectors[j] = tmp;
        }
        // Keep one entrance near the origin for worlds with a small border.
        if (rx == 0 && rz == 0) {
            int origin = slot(0, 0);
            sectors[origin] = sectors[ENTRANCE];
            sectors[ENTRANCE] = 0;
        }
    }

    int slot(int sx, int sz) {
        int sector = Math.floorMod(sz, 3) * 3 + Math.floorMod(sx, 3);
        for (int i = 0; i < sectors.length; i++) {
            if (sectors[i] == sector) return i;
        }
        throw new IllegalStateException("Missing sector in district");
    }

    int entryX() {
        return sectors[ENTRANCE] % 3 * FloorPlan.SIZE + EntranceTemplate.X;
    }

    int entryZ() {
        return sectors[ENTRANCE] / 3 * FloorPlan.SIZE + EntranceTemplate.Z;
    }
}
