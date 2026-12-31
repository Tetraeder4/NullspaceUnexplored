package net.tetraeder4.nullspaceunexplored.worldgen;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;

import java.util.Arrays;
import java.util.List;

/** Shared by the four chunks in a sector and the portal preview. Never modified after construction. */
final class SectorPlan {
    private final FloorPlan[] floors;
    private final VerticalLink[] links;
    private final FloorPlan entrance;

    SectorPlan(PositionalRandomFactory seeds, int sx, int sz, List<LevelSpec> levels, int entryFloor) {
        District district = new District(seeds, Math.floorDiv(sx, 3), Math.floorDiv(sz, 3));
        int slot = district.slot(sx, sz);
        int count = levels.stream().mapToInt(level -> level.floors().size()).sum();
        floors = new FloorPlan[count];
        links = new VerticalLink[count + 1];
        Arrays.fill(links, VerticalLink.NONE);
        int i = 0;
        for (LevelSpec level : levels) {
            for (int j = 0; j < level.floors().size(); j++) {
                if (i > 0) links[i] = VerticalLink.choose(slot, i, j == 0, seeds, sx, sz);
                i++;
            }
        }
        boolean hasEntrance = slot == District.ENTRANCE;
        i = 0;
        for (LevelSpec level : levels) {
            for (int offset : level.floors()) {
                FloorPlan floor = new FloorPlan(seeds, sx, sz, level, offset);
                // Consecutive links use disjoint sectors, so at most one touches this floor.
                VerticalLink link = links[i] != VerticalLink.NONE ? links[i] : links[i + 1];
                link.prepare(floor);
                boolean entry = hasEntrance && i == entryFloor;
                if (entry) EntranceTemplate.prepare(floor);
                floor.finishCeiling(link == VerticalLink.STAIRS || link == VerticalLink.ATRIUM, entry);
                floors[i++] = floor;
            }
        }
        entrance = hasEntrance ? floors[entryFloor] : null;
    }

    int landingY() {
        return entrance.y + 1;
    }

    void write(BlockState[] column, int x, int z) {
        Arrays.fill(column, LevelSpec.BRICK);
        for (FloorPlan floor : floors) floor.write(column, x, z);
        if (entrance != null) EntranceTemplate.write(column, x, z, entrance);
        for (int i = 1; i < floors.length; i++) {
            links[i].write(column, x, z, floors[i - 1], floors[i]);
        }
    }
}
