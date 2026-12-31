package net.tetraeder4.nullspaceunexplored.worldgen;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.tetraeder4.nullspaceunexplored.NullspaceUnexplored;
import net.tetraeder4.nullspaceunexplored.block.ModBlocks;
import net.tetraeder4.nullspaceunexplored.block.custom.CeilingSupport;
import net.tetraeder4.nullspaceunexplored.worldgen.levels.LevelLayout;

import java.util.EnumSet;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.stream.Stream;

public final class NullspaceGenerator extends ChunkGenerator {
    private static final Identifier ID = NullspaceUnexplored.id("nullspace");
    private static final MapCodec<NullspaceGenerator> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Biome.CODEC.fieldOf("biome").forGetter(g -> g.biome),
            Codec.intRange(64, 2032).fieldOf("height").forGetter(g -> g.height),
            LevelSpec.CODEC.listOf().fieldOf("levels").forGetter(g -> g.levels)
    ).apply(i, NullspaceGenerator::new));

    private record SectorKey(PositionalRandomFactory seeds, int x, int z) {}
    private final Cache<SectorKey, SectorPlan> plans = CacheBuilder.newBuilder().maximumSize(128).build();
    private final Holder<Biome> biome;
    private final int height;
    private final List<LevelSpec> levels;
    private final List<LevelSpec> activeLevels;
    private final int entryFloor;

    private NullspaceGenerator(Holder<Biome> biome, int height, List<LevelSpec> levels) {
        super(new FixedBiomeSource(biome));
        this.biome = biome;
        this.height = height;
        this.levels = List.copyOf(levels);
        this.activeLevels = levels.stream().filter(LevelSpec::enabled).toList();
        if (height % 16 != 0) throw new IllegalArgumentException("Nullspace height must be a multiple of 16");
        int previousCenter = -1, previousTop = -8, count = 0, entry = -1;
        for (LevelSpec level : activeLevels) {
            level.validate(height);
            int bottom = level.center() + level.floors().getFirst() - level.relief();
            if (level.center() <= previousCenter || bottom - previousTop < 8) {
                throw new IllegalArgumentException("Nullspace centers must ascend and leave at least 7 blocks of brick");
            }
            if (level.layout() == LevelLayout.BACKROOMS) {
                if (entry >= 0 || !level.floors().contains(0)) {
                    throw new IllegalArgumentException("Exactly one Backrooms level must have a floor at offset 0");
                }
                entry = count + level.floors().indexOf(0);
            }
            count += level.floors().size();
            previousCenter = level.center();
            previousTop = level.center() + level.floors().getLast() + level.relief() + level.ceiling() + 1;
        }
        if (entry < 0) throw new IllegalArgumentException("Missing Backrooms starting level");
        entryFloor = entry;
    }

    public static void register() {
        Registry.register(BuiltInRegistries.CHUNK_GENERATOR, ID, CODEC);
    }

    private SectorPlan plan(RandomState state, int x, int z) {
        SectorKey key = new SectorKey(state.getOrCreateRandomFactory(ID),
                Math.floorDiv(x, FloorPlan.SIZE), Math.floorDiv(z, FloorPlan.SIZE));
        return plans.asMap().computeIfAbsent(key, k -> new SectorPlan(k.seeds(), k.x(), k.z(), activeLevels, entryFloor));
    }

    /** Pick a generated copy of the original entrance. Exhaust small borders
     * completely and bound the work for very large dimensions. */
    public BlockPos findEntrance(RandomState state, RandomSource random, int minX, int maxX, int minZ, int maxZ,
                                 Predicate<BlockPos> available) {
        int size = District.SIZE;
        int x0 = Math.floorDiv(minX, size), z0 = Math.floorDiv(minZ, size);
        int width = Math.floorDiv(maxX, size) - x0 + 1;
        int depth = Math.floorDiv(maxZ, size) - z0 + 1;
        long count = (long) width * depth;
        var seeds = state.getOrCreateRandomFactory(ID);
        int start = count <= 32 ? random.nextInt((int) count) : 0;
        for (int n = 0; n < Math.min(count, 32); n++) {
            int rx = x0 + (count <= 32 ? (start + n) % width : random.nextInt(width));
            int rz = z0 + (count <= 32 ? (start + n) / width % depth : random.nextInt(depth));
            District district = new District(seeds, rx, rz);
            int x = rx * size + district.entryX(), z = rz * size + district.entryZ();
            if (x < minX || x > maxX || z < minZ || z > maxZ) continue;
            BlockPos pos = new BlockPos(x, plan(state, x, z).landingY(), z);
            if (available.test(pos)) return pos;
        }
        return null;
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Blender blender, RandomState state,
                                                         StructureManager structures, ChunkAccess chunk) {
        if (chunk.getMinY() != 0 || chunk.getHeight() != height) {
            throw new IllegalStateException("Nullspace generator height must match dimension_type with min_y 0");
        }
        int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
        SectorPlan plan = plan(state, x0, z0);
        int localX = Math.floorMod(x0, FloorPlan.SIZE), localZ = Math.floorMod(z0, FloorPlan.SIZE);
        BlockState[] column = new BlockState[height];
        var sections = chunk.getSections();
        for (var section : sections) section.acquire();
        try {
            for (int z = 0; z < 16; z++) {
                for (int x = 0; x < 16; x++) {
                    plan.write(column, localX + x, localZ + z);
                    for (int y = 0; y < height; y++) {
                        if (!column[y].isAir()) sections[y >> 4].setBlockState(x, y & 15, z, column[y], false);
                    }
                }
            }
        } finally {
            for (var section : sections) section.release();
        }
        Heightmap.primeHeightmaps(chunk, EnumSet.of(Heightmap.Types.OCEAN_FLOOR_WG, Heightmap.Types.WORLD_SURFACE_WG));
        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    public void applyBiomeDecoration(WorldGenLevel region, ChunkAccess chunk, StructureManager structures) {
        // At the features stage the neighboring chunks have their stairs, shafts and
        // ceiling steps. Cap only exposed edges, once, so removing a panel later
        // leaves a view through the surrounding open frames.
        var neighbor = new BlockPos.MutableBlockPos();
        chunk.findBlocks(state -> state == LevelSpec.TILE || state == LevelSpec.LIGHT, (pos, state) -> {
            for (Direction side : Direction.Plane.HORIZONTAL) {
                BlockState adjacent = region.getBlockState(neighbor.setWithOffset(pos, side));
                if (adjacent.is(ModBlocks.CEILING_SUPPORT) || adjacent.isSolidRender()) continue;
                chunk.setBlockState(pos, state.setValue(CeilingSupport.ENCLOSED, true), Block.UPDATE_CLIENTS);
                break;
            }
        });
        super.applyBiomeDecoration(region, chunk, structures);
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor bounds, RandomState state) {
        BlockState[] column = new BlockState[height];
        plan(state, x, z).write(column, Math.floorMod(x, FloorPlan.SIZE), Math.floorMod(z, FloorPlan.SIZE));
        return new NoiseColumn(0, column);
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor bounds, RandomState state) {
        return height; // The dimension has a solid reinforced roof.
    }

    @Override
    public ChunkGeneratorStructureState createState(HolderLookup<StructureSet> sets, RandomState state, long seed) {
        return ChunkGeneratorStructureState.createForFlat(state, seed, biomeSource, Stream.empty());
    }

    @Override protected MapCodec<? extends ChunkGenerator> codec() { return CODEC; }
    @Override public int getMinY() { return 0; }
    @Override public int getGenDepth() { return height; }
    @Override public int getSeaLevel() { return -1; }
    @Override public void buildSurface(WorldGenRegion region, StructureManager structures, RandomState state, ChunkAccess chunk) {}
    @Override public void applyCarvers(WorldGenRegion region, long seed, RandomState state, BiomeManager biomes,
                                       StructureManager structures, ChunkAccess chunk) {}
    @Override public void spawnOriginalMobs(WorldGenRegion region) {}
    @Override public void addDebugScreenInfo(List<String> lines, RandomState state, BlockPos pos) {
        lines.add("Nullspace sector " + Math.floorDiv(pos.getX(), FloorPlan.SIZE) + ", " + Math.floorDiv(pos.getZ(), FloorPlan.SIZE));
    }
}
