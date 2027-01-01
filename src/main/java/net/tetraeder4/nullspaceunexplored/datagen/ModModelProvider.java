package net.tetraeder4.nullspaceunexplored.datagen;

import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.model.*;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.tetraeder4.nullspaceunexplored.block.ModBlocks;
import net.tetraeder4.nullspaceunexplored.block.custom.BackroomsLampBlock;
import net.tetraeder4.nullspaceunexplored.block.custom.MysteriousFungusCropBlock;
import net.tetraeder4.nullspaceunexplored.item.ModItems;
import static net.tetraeder4.nullspaceunexplored.NullspaceUnexplored.id;


public class ModModelProvider extends FabricModelProvider {
    public ModModelProvider(FabricPackOutput output) {
        super(output);
    }

    private static void createCustomCube(
            BlockModelGenerators generators,
            Block block,
            Identifier top,
            Identifier bottom,
            Identifier north,
            Identifier south,
            Identifier east,
            Identifier west
    ) {
        TextureMapping mapping = new TextureMapping()
                .put(TextureSlot.UP, new Material(top, false))
                .put(TextureSlot.DOWN, new Material(bottom, false))
                .put(TextureSlot.NORTH, new Material(north, false))
                .put(TextureSlot.SOUTH, new Material(south, false))
                .put(TextureSlot.EAST, new Material(east, false))
                .put(TextureSlot.WEST, new Material(west, false))
                .put(TextureSlot.PARTICLE, new Material(top, false));

        Identifier model = ModelTemplates.CUBE.create(
                block,
                mapping,
                generators.modelOutput
        );

        generators.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(block, BlockModelGenerators.plainVariant(model))
        );
    }

    private static void createCustomStairs(BlockModelGenerators generators, Block stairsBlock, Identifier front, Identifier top) {
        TextureMapping mapping = new TextureMapping()
                .put(TextureSlot.TOP, new Material(top, false))
                .put(TextureSlot.BOTTOM, new Material(top, false))
                .put(TextureSlot.SIDE, new Material(front, false));

        Identifier stairs = ModelTemplates.STAIRS_STRAIGHT.create(stairsBlock, mapping, generators.modelOutput);
        Identifier stairsInner = ModelTemplates.STAIRS_INNER.create(stairsBlock, mapping, generators.modelOutput);
        Identifier stairsOuter = ModelTemplates.STAIRS_OUTER.create(stairsBlock, mapping, generators.modelOutput);

        generators.blockStateOutput.accept(
                BlockModelGenerators.createStairs(
                        stairsBlock,
                        BlockModelGenerators.plainVariant(stairsInner),
                        BlockModelGenerators.plainVariant(stairs),
                        BlockModelGenerators.plainVariant(stairsOuter)
                )
        );
    }

    private static void createCustomSlab(BlockModelGenerators generators, Block slabBlock, Identifier front, Identifier top) {
        TextureMapping mapping = new TextureMapping()
                .put(TextureSlot.TOP, new Material(top, false))
                .put(TextureSlot.BOTTOM, new Material(top, false))
                .put(TextureSlot.UP, new Material(top, false))
                .put(TextureSlot.DOWN, new Material(top, false))
                .put(TextureSlot.SIDE, new Material(front, false))
                .put(TextureSlot.PARTICLE, new Material(top, false));

        Identifier slabTop = ModelTemplates.SLAB_TOP.create(slabBlock, mapping, generators.modelOutput);
        Identifier slabBottom = ModelTemplates.SLAB_BOTTOM.create(slabBlock, mapping, generators.modelOutput);
        Identifier slabFull = ModelTemplates.CUBE.create(ModelLocationUtils.getModelLocation(slabBlock, "_full"), mapping, generators.modelOutput);

        generators.blockStateOutput.accept(
                BlockModelGenerators.createSlab(
                        slabBlock,
                        BlockModelGenerators.plainVariant(slabBottom),
                        BlockModelGenerators.plainVariant(slabTop),
                        BlockModelGenerators.plainVariant(slabFull)
                )
        );
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators blockModelGenerators) {
        blockModelGenerators.createTrivialCube(ModBlocks.REINFORCED_BRICK_BLOCK);
        blockModelGenerators.createTrivialCube(ModBlocks.BLUE_BACKROOMS_CARPET_BLOCK);
        blockModelGenerators.createTrivialCube(ModBlocks.MOLDY_CARPET_BLOCK);
        blockModelGenerators.createTrivialCube(ModBlocks.DAMAGED_WHITE_WALL_BLOCK);
        blockModelGenerators.createTrivialCube(ModBlocks.SLIGHTLY_MOLDY_BACKROOMS_CARPET_BLOCK);
        blockModelGenerators.createTrivialCube(ModBlocks.CLEAN_TILE_BLOCK);

        blockModelGenerators.createCrossBlock(ModBlocks.MYSTERIOUS_FUNGUS_CROP, BlockModelGenerators.PlantType.NOT_TINTED, MysteriousFungusCropBlock.AGE, 0, 1, 2, 3);

        Identifier cardboardTop = id("block/cardboard_block_top");
        Identifier cardboardFront = id("block/cardboard_block_front");
        Identifier cardboardSide = id("block/cardboard_block_side");

        createCustomCube(
                blockModelGenerators,
                ModBlocks.CARDBOARD_BLOCK,
                cardboardTop,
                cardboardTop,
                cardboardFront,
                cardboardFront,
                cardboardSide,
                cardboardSide
        );

        createCustomStairs(
                blockModelGenerators,
                ModBlocks.CARDBOARD_STAIRS,
                cardboardFront,
                cardboardTop
        );

        createCustomSlab(
                blockModelGenerators,
                ModBlocks.CARDBOARD_SLAB,
                cardboardFront,
                cardboardTop
        );

        blockModelGenerators.family(ModBlocks.YELLOW_WALL_BLOCK)
                .stairs(ModBlocks.YELLOW_WALL_STAIRS)
                .slab(ModBlocks.YELLOW_WALL_SLAB)
                .wall(ModBlocks.YELLOW_WALL);

        blockModelGenerators.family(ModBlocks.WHITE_WALL_BLOCK)
                .stairs(ModBlocks.WHITE_WALL_STAIRS)
                .slab(ModBlocks.WHITE_WALL_SLAB)
                .wall(ModBlocks.WHITE_WALL);
        blockModelGenerators.family(ModBlocks.RED_WALL_BLOCK)
                .stairs(ModBlocks.RED_WALL_STAIRS)
                .slab(ModBlocks.RED_WALL_SLAB)
                .wall(ModBlocks.RED_WALL);
        blockModelGenerators.family(ModBlocks.BLACK_WALL_BLOCK)
                .stairs(ModBlocks.BLACK_WALL_STAIRS)
                .slab(ModBlocks.BLACK_WALL_SLAB)
                .wall(ModBlocks.BLACK_WALL);
        blockModelGenerators.family(ModBlocks.GREEN_WALL_BLOCK)
                .stairs(ModBlocks.GREEN_WALL_STAIRS)
                .slab(ModBlocks.GREEN_WALL_SLAB)
                .wall(ModBlocks.GREEN_WALL);

        blockModelGenerators.family(ModBlocks.BACKROOMS_CARPET_BLOCK)
                .stairs(ModBlocks.SOGGY_CARPET_STAIRS)
                .slab(ModBlocks.SOGGY_CARPET_SLAB);

        blockModelGenerators.family(ModBlocks.IRON_GRATE)
                .stairs(ModBlocks.IRON_GRATE_STAIRS)
                .slab(ModBlocks.IRON_GRATE_SLAB);

        Identifier lampOffIdentifier = TexturedModel.CUBE.create(ModBlocks.BACKROOMS_LAMP_BLOCK, blockModelGenerators.modelOutput);
        Identifier lampOnIdentifier = blockModelGenerators.createSuffixedVariant(ModBlocks.BACKROOMS_LAMP_BLOCK, "_on", ModelTemplates.CUBE_ALL, TextureMapping::cube);

        blockModelGenerators.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.BACKROOMS_LAMP_BLOCK)
                .with(BlockModelGenerators.createBooleanModelDispatch(BackroomsLampBlock.CLICKED,
                        BlockModelGenerators.plainVariant(lampOnIdentifier),
                        BlockModelGenerators.plainVariant(lampOffIdentifier))));
    }

    @Override
    public void generateItemModels(ItemModelGenerators itemModelGenerators) {
        itemModelGenerators.generateFlatItem(ModItems.YELLOW_WALL_DEBRIS, ModelTemplates.FLAT_ITEM);
        itemModelGenerators.generateFlatItem(ModItems.REINFORCED_BRICK, ModelTemplates.FLAT_ITEM);
        itemModelGenerators.generateFlatItem(ModItems.LIGHT_PANEL, ModelTemplates.FLAT_ITEM);
        itemModelGenerators.generateFlatItem(ModItems.CARDBOARD, ModelTemplates.FLAT_ITEM);
        itemModelGenerators.generateFlatItem(ModItems.CEILING_PANEL, ModelTemplates.FLAT_ITEM);
        itemModelGenerators.generateFlatItem(ModItems.MYSTERIOUS_FUNGUS, ModelTemplates.FLAT_ITEM );
    }
}
