package net.tetraeder4.nullspaceunexplored.block;

import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.tetraeder4.nullspaceunexplored.NullspaceUnexplored;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.tetraeder4.nullspaceunexplored.block.custom.BackroomsLampBlock;
import net.tetraeder4.nullspaceunexplored.block.custom.CeilingSupport;
import net.tetraeder4.nullspaceunexplored.block.custom.ExitSignBlock;
import net.tetraeder4.nullspaceunexplored.block.custom.MysteriousFungusCropBlock;

import java.util.function.Function;

public class ModBlocks {
    //List Block + creative inventory + generate model + itemmodel + texture + lang file + block tag + recipe + loottable
    public static final Block YELLOW_WALL_BLOCK = registerBlock("yellow_wall_block",
            properties -> new Block(yellowWallProperties(properties)));
    public static final Block WHITE_WALL_BLOCK = registerBlock("white_wall_block",
            properties -> new Block(dyedWallProperties(properties)));
    public static final Block RED_WALL_BLOCK = registerBlock("red_wall_block",
            properties -> new Block(dyedWallProperties(properties)));
    public static final Block BLACK_WALL_BLOCK = registerBlock("black_wall_block",
            properties -> new Block(dyedWallProperties(properties)));
    public static final Block GREEN_WALL_BLOCK = registerBlock("green_wall_block",
            properties -> new Block(dyedWallProperties(properties)));
    public static final Block DAMAGED_WHITE_WALL_BLOCK = registerBlock("damaged_white_wall_block",
            properties -> new Block(dyedWallProperties(properties)));
    public static final Block BACKROOMS_CARPET_BLOCK = registerBlock("backrooms_carpet_block",
            properties -> new Block(soggyCarpetProperties(properties)));
    public static final Block SLIGHTLY_MOLDY_BACKROOMS_CARPET_BLOCK = registerBlock("slightly_moldy_backrooms_carpet_block",
            properties -> new Block(soggyCarpetProperties(properties)));
    public static final Block BACKROOMS_LAMP_BLOCK = registerBlock("backrooms_lamp_block",
            properties -> new BackroomsLampBlock(properties.strength(3f)
                    .requiresCorrectToolForDrops().lightLevel(state -> state.getValue(BackroomsLampBlock.CLICKED) ? 15 : 0)));
    public static final Block EXIT_SIGN = registerBlock("exit_sign",
            properties -> new ExitSignBlock(properties.lightLevel(state -> state.getValue(ExitSignBlock.LIT) ? 8 : 0).strength(1f).sound(SoundType.METAL)
                    .noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final Block CEILING_SUPPORT = registerBlock("ceiling_support",
            properties -> new CeilingSupport(properties.strength(8f).requiresCorrectToolForDrops().noOcclusion()
                    .lightLevel(state -> (state.getValue(CeilingSupport.TYPE) == CeilingSupport.Type.LIGHT_PANEL) ? 15 : 0)
                            .sound(SoundType.CHAIN)));
    public static final Block REINFORCED_BRICK_BLOCK = registerBlock("reinforced_brick_block",
            properties -> new Block(properties.strength(18f).requiresCorrectToolForDrops()
                    .sound(SoundType.DEEPSLATE_BRICKS)));
    public static final Block IRON_GRATE = registerBlock("iron_grate",
            properties -> new Block(ironGrateProperties(properties)));
    public static final Block CARDBOARD_BLOCK = registerBlock("cardboard_block",
            properties -> new Block(properties.ignitedByLava()
                    .strength(0.5f).sound(SoundType.SHELF)));
    public static final Block BLUE_BACKROOMS_CARPET_BLOCK = registerBlock("blue_backrooms_carpet_block",
            properties -> new Block(soggyCarpetProperties(properties)));
    public static final Block CLEAN_TILE_BLOCK = registerBlock("clean_tile_block",
            properties -> new Block(properties.strength(5f).sound(SoundType.DEEPSLATE_TILES).requiresCorrectToolForDrops()));


    // non full blocks
    public static final Block YELLOW_WALL_STAIRS = registerBlock("yellow_wall_stairs",
            properties -> new StairBlock(ModBlocks.YELLOW_WALL_BLOCK.defaultBlockState(),
                    yellowWallProperties(properties)));
    public static final Block YELLOW_WALL_SLAB = registerBlock("yellow_wall_slab",
            properties -> new SlabBlock(yellowWallProperties(properties)));
    public static final Block YELLOW_WALL = registerBlock("yellow_wall",
            properties -> new WallBlock(yellowWallProperties(properties)));
    public static final Block WHITE_WALL_STAIRS = registerBlock("white_wall_stairs",
            properties -> new StairBlock(ModBlocks.WHITE_WALL_BLOCK.defaultBlockState(),
                    dyedWallProperties(properties)));
    public static final Block WHITE_WALL_SLAB = registerBlock("white_wall_slab",
            properties -> new SlabBlock(dyedWallProperties(properties)));
    public static final Block WHITE_WALL = registerBlock("white_wall",
            properties -> new WallBlock(dyedWallProperties(properties)));
    public static final Block RED_WALL_STAIRS = registerBlock("red_wall_stairs",
            properties -> new StairBlock(ModBlocks.RED_WALL_BLOCK.defaultBlockState(),
                    dyedWallProperties(properties)));
    public static final Block RED_WALL_SLAB = registerBlock("red_wall_slab",
            properties -> new SlabBlock(dyedWallProperties(properties)));
    public static final Block RED_WALL = registerBlock("red_wall",
            properties -> new WallBlock(dyedWallProperties(properties)));
    public static final Block BLACK_WALL_STAIRS = registerBlock("black_wall_stairs",
            properties -> new StairBlock(ModBlocks.BLACK_WALL_BLOCK.defaultBlockState(),
                    dyedWallProperties(properties)));
    public static final Block BLACK_WALL_SLAB = registerBlock("black_wall_slab",
            properties -> new SlabBlock(dyedWallProperties(properties)));
    public static final Block BLACK_WALL = registerBlock("black_wall",
            properties -> new WallBlock(dyedWallProperties(properties)));
    public static final Block GREEN_WALL_STAIRS = registerBlock("green_wall_stairs",
            properties -> new StairBlock(ModBlocks.GREEN_WALL_BLOCK.defaultBlockState(),
                    dyedWallProperties(properties)));
    public static final Block GREEN_WALL_SLAB = registerBlock("green_wall_slab",
            properties -> new SlabBlock(dyedWallProperties(properties)));
    public static final Block GREEN_WALL = registerBlock("green_wall",
            properties -> new WallBlock(dyedWallProperties(properties)));
    public static final Block SOGGY_CARPET_STAIRS = registerBlock("soggy_carpet_stairs",
            properties -> new StairBlock(ModBlocks.BACKROOMS_CARPET_BLOCK.defaultBlockState(),
                    soggyCarpetProperties(properties)));
    public static final Block SOGGY_CARPET_SLAB = registerBlock("soggy_carpet_slab",
            properties -> new SlabBlock(soggyCarpetProperties(properties)));
    public static final Block IRON_GRATE_STAIRS = registerBlock("iron_grate_stairs",
            properties -> new StairBlock(ModBlocks.IRON_GRATE.defaultBlockState(), ironGrateProperties(properties)));
    public static final Block IRON_GRATE_SLAB = registerBlock("iron_grate_slab",
            properties -> new SlabBlock(ironGrateProperties(properties)));
    public static final Block CARDBOARD_STAIRS = registerBlock("cardboard_stairs",
            properties -> new StairBlock(ModBlocks.CARDBOARD_BLOCK.defaultBlockState(),
                    cardboardProperties(properties)));
    public static final Block CARDBOARD_SLAB = registerBlock("cardboard_slab",
            properties -> new SlabBlock(cardboardProperties(properties)));

    //BLACK_MOLD
    public static final Block BLACK_MOLD_1 = registerBlackMold("black_mold_1");
    public static final Block BLACK_MOLD_2 = registerBlackMold("black_mold_2");
    public static final Block BLACK_MOLD_3 = registerBlackMold("black_mold_3");
    public static final Block BLACK_MOLD_4 = registerBlackMold("black_mold_4");
    public static final Block BLACK_MOLD_5 = registerBlackMold("black_mold_5");
    public static final Block MOLDY_CARPET_BLOCK = registerBlock("moldy_carpet_block",
            properties -> new Block(properties.strength(2f).speedFactor(0.6f)
                    .sound(SoundType.WET_SPONGE)));

    public static final Block MYSTERIOUS_FUNGUS_CROP = registerBlockWithoutBlockItem("mysterious_fungus_crop",
            properties -> new MysteriousFungusCropBlock(properties.noCollision().randomTicks().instabreak()
                    .sound(SoundType.FUNGUS).pushReaction(PushReaction.DESTROY)));



    private static Block registerBlackMold(String name) {
        return registerBlock(name, properties -> new GlowLichenBlock(
                properties.strength(0.3f).sound(SoundType.FUNGUS).noOcclusion().noCollision()));
    }

    private static BlockBehaviour.Properties yellowWallProperties(BlockBehaviour.Properties properties) {
        return properties.strength(8f)
                .requiresCorrectToolForDrops()
                .sound(SoundType.CHISELED_BOOKSHELF);
    }

    private static BlockBehaviour.Properties dyedWallProperties(BlockBehaviour.Properties properties) {
        return properties.strength(8f)
                .requiresCorrectToolForDrops()
                .sound(SoundType.CHISELED_BOOKSHELF);
    }

    private static BlockBehaviour.Properties soggyCarpetProperties(BlockBehaviour.Properties properties) {
        return properties.strength(2f).speedFactor(0.8f)
                .sound(SoundType.WET_SPONGE);
    }

    private static BlockBehaviour.Properties ironGrateProperties(BlockBehaviour.Properties properties) {
        return properties.requiresCorrectToolForDrops().noOcclusion()
                .strength(8f).sound(SoundType.COPPER_GRATE);
    }

    private static BlockBehaviour.Properties cardboardProperties(BlockBehaviour.Properties properties) {
        return properties.strength(0.5f).sound(SoundType.SHELF);
    }

    private static Block registerBlock(String name, Function<BlockBehaviour.Properties, Block> function) {
        return registerBlock(name, function, true);
    }

    private static Block registerBlockWithoutBlockItem(String name, Function<BlockBehaviour.Properties, Block> function) {
        return registerBlock(name, function, false);
    }

    private static Block registerBlock(String name, Function<BlockBehaviour.Properties, Block> function, boolean withBlockItem) {
        Identifier id = NullspaceUnexplored.id(name);
        Block toRegister = function.apply(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, id)));
        if (withBlockItem) {
            registerBlockItem(name, toRegister);
        }
        return Registry.register(BuiltInRegistries.BLOCK, id, toRegister);
    }

    private static void registerBlockItem(String name, Block block) {
        Identifier id = NullspaceUnexplored.id(name);
        Registry.register(BuiltInRegistries.ITEM, id,
                new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix()
                        .setId(ResourceKey.create(Registries.ITEM, id))));
    }

    public static void registerModBlocks() {
        NullspaceUnexplored.LOGGER.info("Registering Blocks for " + NullspaceUnexplored.MOD_ID);
    }
}
