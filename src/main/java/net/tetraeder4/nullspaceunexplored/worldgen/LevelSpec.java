package net.tetraeder4.nullspaceunexplored.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.tetraeder4.nullspaceunexplored.block.ModBlocks;
import net.tetraeder4.nullspaceunexplored.block.custom.CeilingSupport;
import net.tetraeder4.nullspaceunexplored.worldgen.levels.LevelLayout;

import java.util.List;
import java.util.Optional;

/** A major level contains one or more walkable floors. Heights refer to the floor block. */
record LevelSpec(LevelLayout layout, int center, List<Integer> floors, int relief, int ceiling,
                 Optional<Block> block, boolean enabled) {
    static final Codec<LevelSpec> CODEC = RecordCodecBuilder.create(i -> i.group(
            StringRepresentable.fromEnum(LevelLayout::values).fieldOf("layout").forGetter(LevelSpec::layout),
            Codec.INT.fieldOf("center").forGetter(LevelSpec::center),
            Codec.intRange(-24, 24).listOf().fieldOf("floors").forGetter(LevelSpec::floors),
            Codec.intRange(0, 2).fieldOf("relief").forGetter(LevelSpec::relief),
            Codec.intRange(3, 8).fieldOf("ceiling").forGetter(LevelSpec::ceiling),
            BuiltInRegistries.BLOCK.byNameCodec().optionalFieldOf("block").forGetter(LevelSpec::block),
            Codec.BOOL.optionalFieldOf("enabled", true).forGetter(LevelSpec::enabled)
    ).apply(i, LevelSpec::new));

    static final BlockState BRICK = ModBlocks.REINFORCED_BRICK_BLOCK.defaultBlockState();
    static final BlockState LIGHT = panel(CeilingSupport.Type.LIGHT_PANEL);
    static final BlockState TILE = panel(CeilingSupport.Type.CEILING_PANEL);

    private static BlockState panel(CeilingSupport.Type type) {
        return ModBlocks.CEILING_SUPPORT.defaultBlockState().setValue(CeilingSupport.TYPE, type);
    }

    BlockState wall() {
        return block.orElse(ModBlocks.BACKROOMS_WALL_BLOCK).defaultBlockState();
    }

    BlockState ground() {
        return block.orElse(ModBlocks.BACKROOMS_CARPET_BLOCK).defaultBlockState();
    }

    BlockState roof(int x, int z) {
        if (x % 4 == 1 && z % 4 == 1) {
            return layout == LevelLayout.BACKROOMS ? LIGHT : Blocks.SEA_LANTERN.defaultBlockState();
        }
        return block.isEmpty() ? TILE : wall();
    }

    void validate(int height) {
        if (layout == LevelLayout.BACKROOMS && block.isPresent()) {
            throw new IllegalArgumentException("The Backrooms entrance uses the mod's own palette. Omit block.");
        }
        if (center < 25 || center > height - 26 || floors.isEmpty()) {
            throw new IllegalArgumentException("Invalid Nullspace level at " + center + " for height " + height);
        }
        int previous = -100;
        for (int offset : floors) {
            if (offset - relief < -24 || offset + relief + ceiling + 1 > 24) {
                throw new IllegalArgumentException("Floor exceeds the +/-24 envelope at " + center + " offset " + offset);
            }
            if (offset - previous < ceiling + 2 + 2 * relief) {
                throw new IllegalArgumentException("Overlapping or unsorted floors at " + center + " offset " + offset);
            }
            previous = offset;
        }
    }
}
