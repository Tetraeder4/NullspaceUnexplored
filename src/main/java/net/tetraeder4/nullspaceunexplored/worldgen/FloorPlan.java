package net.tetraeder4.nullspaceunexplored.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.tetraeder4.nullspaceunexplored.block.ModBlocks;

import java.util.Arrays;

/** A 32x32 sector. The first row and column own the shared north and west walls. */
public final class FloorPlan {
    public static final int SIZE = 32;
    static final BlockState AIR = Blocks.AIR.defaultBlockState();
    final LevelSpec level;
    final int y;
    public final int originX, originZ;
    public final int floorOffset;
    private final int baseY;
    private final byte[] drop = new byte[SIZE * SIZE];
    private final Direction[] uphill = new Direction[SIZE * SIZE];
    private final byte[] height = new byte[SIZE * SIZE];
    private final boolean[] route = new boolean[SIZE * SIZE];
    private final RandomSource random;
    private final int[] xs = new int[16], zs = new int[16];

    FloorPlan(PositionalRandomFactory seeds, int sx, int sz, LevelSpec level, int offset) {
        this.level = level;
        this.originX = sx * SIZE;
        this.originZ = sz * SIZE;
        this.floorOffset = offset;
        int nominal = level.center() + offset;
        random = seeds.at(sx, nominal, sz);
        baseY = nominal - level.relief();
        y = elevation(random);
        double openness = density(seeds, sx, nominal, sz);

        // Every room links to a previously connected room. Additional loops and
        // overlapping rectangles break up the tree without removing its paths.
        for (int i = 0; i < 16; i++) {
            int x = xs[i] = (i % 4) * 6 + random.nextIntBetweenInclusive(6, 8);
            int z = zs[i] = (i / 4) * 6 + random.nextIntBetweenInclusive(6, 8);
            boolean west = i % 4 > 0;
            boolean north = i >= 4;
            boolean horizontal = west && (!north || random.nextBoolean());
            boolean loop = random.nextDouble() < 0.12 + openness * 0.45;
            if (west && (horizontal || loop)) connect(x, z, xs[i - 1], zs[i - 1]);
            if (north && (!horizontal || loop)) connect(x, z, xs[i - 4], zs[i - 4]);
        }

        // Keep the first flat landing and turn inside the room network, clear
        // of the four blocks that a ramp can occupy at a sector boundary.
        for (int side = 0; side < 2; side++) {
            int gateZ = seeds.at(sx + side, nominal + 10000, sz).nextIntBetweenInclusive(8, 24);
            int gateX = seeds.at(sx, nominal + 20000, sz + side).nextIntBetweenInclusive(8, 24);
            int we = gateZ / 8 * 4 + side * 3;
            int ns = gateX / 8 + side * 12;
            passage(side * 31, gateZ, xs[we], gateZ, 1);
            passage(xs[we], gateZ, xs[we], zs[we], 1);
            passage(gateX, side * 31, gateX, zs[ns], 1);
            passage(gateX, zs[ns], xs[ns], zs[ns], 1);
            gateway(seeds, sx, nominal, sz, gateZ, side == 0 ? Direction.WEST : Direction.EAST);
            gateway(seeds, sx, nominal, sz, gateX, side == 0 ? Direction.NORTH : Direction.SOUTH);
        }

        level.layout().generate(this, random, openness);
    }

    private int elevation(RandomSource sectorRandom) {
        return baseY + sectorRandom.nextInt(2 * level.relief() + 1);
    }

    // Only the higher side descends. Both sectors derive the same elevation
    // from the neighboring sector seed without reading a neighboring chunk.
    private void gateway(PositionalRandomFactory seeds, int sx, int nominal, int sz, int gate, Direction out) {
        var neighbor = seeds.at(sx + out.getStepX(), nominal, sz + out.getStepZ());
        int delta = y - elevation(neighbor);
        if (delta <= 0) return;
        for (int step = 0; step < delta; step++) {
            int depth = out == Direction.WEST || out == Direction.NORTH ? step : SIZE - 1 - step;
            for (int across = gate - 1; across <= gate + 1; across++) {
                int cell = out.getStepX() == 0 ? index(across, depth) : index(depth, across);
                drop[cell] = (byte) (delta - step - 1);
                uphill[cell] = out.getOpposite();
            }
        }
    }

    public int ceiling() {
        return level.ceiling();
    }

    @FunctionalInterface
    public interface RoomBuilder {
        void carve(int x, int z);
    }

    /** Each center already has a route to the other rooms and neighboring sectors. */
    public void rooms(RoomBuilder builder) {
        for (int i = 0; i < xs.length; i++) builder.carve(xs[i], zs[i]);
    }

    public void pillar(int x, int z) {
        int cell = index(x, z);
        if (!route[cell]) height[cell] = 0;
    }

    public void partitions(int count, int maxLength) {
        for (int i = 0; i < count; i++) {
            int x = 2 + random.nextInt(26);
            int z = 2 + random.nextInt(26);
            boolean alongX = random.nextBoolean();
            int length = 1 + random.nextInt(maxLength);
            for (int n = 0; n < length; n++) {
                int px = x + (alongX ? n : 0), pz = z + (alongX ? 0 : n);
                if (px >= SIZE || pz >= SIZE) break;
                pillar(px, pz);
            }
        }
    }

    private static double density(PositionalRandomFactory seeds, int sx, int y, int sz) {
        int x = Math.floorDiv(sx, 4), z = Math.floorDiv(sz, 4);
        double u = Math.floorMod(sx, 4) / 4.0, v = Math.floorMod(sz, 4) / 4.0;
        double a = seeds.at(x, y + 30000, z).nextDouble();
        double b = seeds.at(x + 1, y + 30000, z).nextDouble();
        double c = seeds.at(x, y + 30000, z + 1).nextDouble();
        double d = seeds.at(x + 1, y + 30000, z + 1).nextDouble();
        return (a + (b - a) * u) * (1 - v) + (c + (d - c) * u) * v;
    }

    private static int index(int x, int z) {
        return z * SIZE + x;
    }

    /** Carve a footprint and suggest a height for the shared ceiling. */
    public void room(int x0, int z0, int x1, int z1, int h) {
        if (h < 3 || h > level.ceiling()) throw new IllegalArgumentException("Invalid room height " + h);
        for (int z = Math.max(1, z0); z <= Math.min(31, z1); z++) {
            for (int x = Math.max(1, x0); x <= Math.min(31, x1); x++) {
                int i = index(x, z);
                height[i] = (byte) Math.max(height[i], h);
            }
        }
    }

    // The median gives large rooms more influence without tracing every overlap.
    private int medianCeiling() {
        int[] counts = new int[ceiling() + 1];
        for (byte h : height) counts[h]++;
        int middle = (height.length - counts[0]) / 2; // Ignore walls and pillars.
        for (int h = 3; h < ceiling(); h++) {
            if (middle < counts[h]) return h;
            middle -= counts[h];
        }
        return ceiling();
    }

    // Resolve the ceiling after rooms and connector halls have all been carved.
    void finishCeiling(boolean tallHall, boolean entrance) {
        int base = tallHall ? ceiling() : medianCeiling();
        // Most sectors stay flat. Occasional steps and wide bands follow the
        // four-block light grid and span the floor along a single axis.
        int start = SIZE, end = SIZE, alternate = base;
        boolean alongX = false;
        if (!tallHall && !entrance && ceiling() > 3 && random.nextInt(3) == 0) {
            alongX = random.nextBoolean();
            if (random.nextInt(4) == 0) {
                start = 8 + 4 * random.nextInt(3);
                end = start + 8;
            } else {
                start = 12 + 4 * random.nextInt(3);
            }
            // Pick a different height, including the occasional full-height drop.
            alternate = random.nextIntBetweenInclusive(3, ceiling() - 1);
            if (alternate >= base) alternate++;
        }

        for (int z = 0; z < SIZE; z++) {
            for (int x = 0; x < SIZE; x++) {
                int i = index(x, z);
                if (height[i] == 0) continue;
                int axis = alongX ? x : z;
                height[i] = (byte) (axis >= start && axis < end ? alternate : base);
            }
        }
    }

    private void connect(int x, int z, int endX, int endZ) {
        int radius = random.nextInt(3) == 0 ? 0 : 1;
        if (random.nextBoolean()) {
            passage(x, z, endX, z, radius);
            passage(endX, z, endX, endZ, radius);
        } else {
            passage(x, z, x, endZ, radius);
            passage(x, endZ, endX, endZ, radius);
        }
    }

    private void passage(int x0, int z0, int x1, int z1, int radius) {
        int minX = Math.max(x0 == 0 ? 0 : 1, Math.min(x0, x1) - radius);
        int minZ = Math.max(z0 == 0 ? 0 : 1, Math.min(z0, z1) - radius);
        for (int z = minZ; z <= Math.min(31, Math.max(z0, z1) + radius); z++) {
            for (int x = minX; x <= Math.min(31, Math.max(x0, x1) + radius); x++) {
                int i = index(x, z);
                route[i] = true;
                height[i] = (byte) Math.max(height[i], 3);
            }
        }
    }

    void write(BlockState[] column, int x, int z) {
        int i = index(x, z);
        int h = height[i];
        int ground = y - drop[i];
        Arrays.fill(column, baseY, y + level.ceiling() + 2, level.wall());
        if (h == 0) return;
        column[ground] = uphill[i] == null ? level.ground()
                : ModBlocks.SOGGY_CARPET_STAIRS.defaultBlockState().setValue(StairBlock.FACING, uphill[i]);
        Arrays.fill(column, ground + 1, y + h + 1, AIR);
        column[y + h + 1] = level.roof(x, z);
    }
}
