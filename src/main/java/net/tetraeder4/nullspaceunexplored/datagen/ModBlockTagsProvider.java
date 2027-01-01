package net.tetraeder4.nullspaceunexplored.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.BlockTags;
import net.tetraeder4.nullspaceunexplored.block.ModBlocks;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class ModBlockTagsProvider extends FabricTagsProvider.BlockTagsProvider {
    public ModBlockTagsProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
        super(output, registryLookupFuture);
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider registries) {
        valueLookupBuilder(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(ModBlocks.YELLOW_WALL_BLOCK)
                .add(ModBlocks.YELLOW_WALL_STAIRS)
                .add(ModBlocks.YELLOW_WALL_SLAB)
                .add(ModBlocks.WHITE_WALL_BLOCK)
                .add(ModBlocks.WHITE_WALL_STAIRS)
                .add(ModBlocks.WHITE_WALL_SLAB)
                .add(ModBlocks.WHITE_WALL)
                .add(ModBlocks.RED_WALL_BLOCK)
                .add(ModBlocks.RED_WALL_STAIRS)
                .add(ModBlocks.RED_WALL_SLAB)
                .add(ModBlocks.RED_WALL)
                .add(ModBlocks.BLACK_WALL_BLOCK)
                .add(ModBlocks.BLACK_WALL_STAIRS)
                .add(ModBlocks.BLACK_WALL_SLAB)
                .add(ModBlocks.BLACK_WALL)
                .add(ModBlocks.GREEN_WALL_BLOCK)
                .add(ModBlocks.GREEN_WALL_STAIRS)
                .add(ModBlocks.GREEN_WALL_SLAB)
                .add(ModBlocks.GREEN_WALL)
                .add(ModBlocks.DAMAGED_WHITE_WALL_BLOCK)
                .add(ModBlocks.CEILING_SUPPORT)
                .add(ModBlocks.EXIT_SIGN)
                .add(ModBlocks.REINFORCED_BRICK_BLOCK)
                .add(ModBlocks.IRON_GRATE)
                .add(ModBlocks.IRON_GRATE_STAIRS)
                .add(ModBlocks.IRON_GRATE_SLAB)
                .add(ModBlocks.CLEAN_TILE_BLOCK);

        valueLookupBuilder(BlockTags.MINEABLE_WITH_HOE)
                .add(ModBlocks.SLIGHTLY_MOLDY_BACKROOMS_CARPET_BLOCK)
                .add(ModBlocks.MOLDY_CARPET_BLOCK)
                .add(ModBlocks.BACKROOMS_CARPET_BLOCK)
                .add(ModBlocks.SOGGY_CARPET_STAIRS)
                .add(ModBlocks.SOGGY_CARPET_SLAB)
                .add(ModBlocks.BLUE_BACKROOMS_CARPET_BLOCK);

        valueLookupBuilder(BlockTags.MINEABLE_WITH_AXE)
                .add(ModBlocks.CARDBOARD_BLOCK)
                .add(ModBlocks.CARDBOARD_STAIRS)
                .add(ModBlocks.CARDBOARD_SLAB);

        valueLookupBuilder(BlockTags.NEEDS_IRON_TOOL)
                .add(ModBlocks.YELLOW_WALL_BLOCK)
                .add(ModBlocks.YELLOW_WALL_STAIRS)
                .add(ModBlocks.YELLOW_WALL_SLAB)
                .add(ModBlocks.YELLOW_WALL)
                .add(ModBlocks.WHITE_WALL_BLOCK)
                .add(ModBlocks.WHITE_WALL_STAIRS)
                .add(ModBlocks.WHITE_WALL_SLAB)
                .add(ModBlocks.WHITE_WALL)
                .add(ModBlocks.RED_WALL_BLOCK)
                .add(ModBlocks.RED_WALL_STAIRS)
                .add(ModBlocks.RED_WALL_SLAB)
                .add(ModBlocks.RED_WALL)
                .add(ModBlocks.BLACK_WALL_BLOCK)
                .add(ModBlocks.BLACK_WALL_STAIRS)
                .add(ModBlocks.BLACK_WALL_SLAB)
                .add(ModBlocks.BLACK_WALL)
                .add(ModBlocks.GREEN_WALL_BLOCK)
                .add(ModBlocks.GREEN_WALL_STAIRS)
                .add(ModBlocks.GREEN_WALL_SLAB)
                .add(ModBlocks.GREEN_WALL)
                .add(ModBlocks.DAMAGED_WHITE_WALL_BLOCK)
                .add(ModBlocks.REINFORCED_BRICK_BLOCK)
                .add(ModBlocks.CLEAN_TILE_BLOCK)
                .add(ModBlocks.IRON_GRATE)
                .add(ModBlocks.IRON_GRATE_STAIRS)
                .add(ModBlocks.IRON_GRATE_SLAB);

        valueLookupBuilder(BlockTags.STAIRS)
                .add(ModBlocks.YELLOW_WALL_STAIRS)
                .add(ModBlocks.WHITE_WALL_STAIRS)
                .add(ModBlocks.RED_WALL_STAIRS)
                .add(ModBlocks.BLACK_WALL_STAIRS)
                .add(ModBlocks.GREEN_WALL_STAIRS)
                .add(ModBlocks.SOGGY_CARPET_STAIRS)
                .add(ModBlocks.CARDBOARD_STAIRS)
                .add(ModBlocks.IRON_GRATE_STAIRS);

        valueLookupBuilder(BlockTags.SLABS)
                .add(ModBlocks.YELLOW_WALL_SLAB)
                .add(ModBlocks.WHITE_WALL_SLAB)
                .add(ModBlocks.RED_WALL_SLAB)
                .add(ModBlocks.BLACK_WALL_SLAB)
                .add(ModBlocks.GREEN_WALL_SLAB)
                .add(ModBlocks.SOGGY_CARPET_SLAB)
                .add(ModBlocks.CARDBOARD_SLAB)
                .add(ModBlocks.IRON_GRATE_SLAB);

        valueLookupBuilder(BlockTags.WALLS)
                .add(ModBlocks.YELLOW_WALL)
                .add(ModBlocks.WHITE_WALL)
                .add(ModBlocks.RED_WALL)
                .add(ModBlocks.BLACK_WALL)
                .add(ModBlocks.GREEN_WALL);

        valueLookupBuilder(BlockTags.CROPS)
                .add(ModBlocks.MYSTERIOUS_FUNGUS_CROP);
    }
}
