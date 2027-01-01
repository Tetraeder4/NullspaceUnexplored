package net.tetraeder4.nullspaceunexplored.creativemodetab;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.tetraeder4.nullspaceunexplored.NullspaceUnexplored;
import net.tetraeder4.nullspaceunexplored.block.ModBlocks;
import net.tetraeder4.nullspaceunexplored.item.ModItems;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;


public class ModCreativeModeTabs {

    public static final CreativeModeTab BACKROOMS_ITEM_TAB = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
            NullspaceUnexplored.id("backrooms_items"),
            FabricCreativeModeTab.builder().icon(() -> new ItemStack(ModItems.YELLOW_WALL_DEBRIS))
                    .title(Component.translatable("creativemodetab.nullspaceunexplored.backrooms_items"))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.YELLOW_WALL_DEBRIS);
                        output.accept(ModItems.REINFORCED_BRICK);
                        output.accept(ModItems.LIGHT_PANEL);
                        output.accept(ModItems.CARDBOARD);
                        output.accept(ModItems.CEILING_PANEL);
                        output.accept(ModItems.MYSTERIOUS_FUNGUS_SPORES);
                        output.accept(ModItems.MYSTERIOUS_FUNGUS);
                    }).build());


    public static final CreativeModeTab BACKROOMS_BLOCK_TAB = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
            NullspaceUnexplored.id("backrooms_blocks"),
            FabricCreativeModeTab.builder().icon(() -> new ItemStack(ModBlocks.YELLOW_WALL_BLOCK))
                    .title(Component.translatable("creativemodetab.nullspaceunexplored.backrooms_blocks"))
                    .displayItems((parameters, output) -> {
                        output.accept(ModBlocks.YELLOW_WALL_BLOCK);
                        output.accept(ModBlocks.YELLOW_WALL_STAIRS);
                        output.accept(ModBlocks.YELLOW_WALL_SLAB);
                        output.accept(ModBlocks.YELLOW_WALL);
                        output.accept(ModBlocks.WHITE_WALL_BLOCK);
                        output.accept(ModBlocks.WHITE_WALL_STAIRS);
                        output.accept(ModBlocks.WHITE_WALL_SLAB);
                        output.accept(ModBlocks.WHITE_WALL);
                        output.accept(ModBlocks.RED_WALL_BLOCK);
                        output.accept(ModBlocks.RED_WALL_STAIRS);
                        output.accept(ModBlocks.RED_WALL_SLAB);
                        output.accept(ModBlocks.RED_WALL);
                        output.accept(ModBlocks.BLACK_WALL_BLOCK);
                        output.accept(ModBlocks.BLACK_WALL_STAIRS);
                        output.accept(ModBlocks.BLACK_WALL_SLAB);
                        output.accept(ModBlocks.BLACK_WALL);
                        output.accept(ModBlocks.GREEN_WALL_BLOCK);
                        output.accept(ModBlocks.GREEN_WALL_STAIRS);
                        output.accept(ModBlocks.GREEN_WALL_SLAB);
                        output.accept(ModBlocks.GREEN_WALL);
                        output.accept(ModBlocks.DAMAGED_WHITE_WALL_BLOCK);
                        output.accept(ModBlocks.BACKROOMS_CARPET_BLOCK);
                        output.accept(ModBlocks.SLIGHTLY_MOLDY_BACKROOMS_CARPET_BLOCK);
                        output.accept(ModBlocks.SOGGY_CARPET_STAIRS);
                        output.accept(ModBlocks.SOGGY_CARPET_SLAB);
                        output.accept(ModBlocks.CARDBOARD_BLOCK);
                        output.accept(ModBlocks.CARDBOARD_STAIRS);
                        output.accept(ModBlocks.CARDBOARD_SLAB);
                        output.accept(ModBlocks.REINFORCED_BRICK_BLOCK);
                        output.accept(ModBlocks.IRON_GRATE);
                        output.accept(ModBlocks.IRON_GRATE_STAIRS);
                        output.accept(ModBlocks.IRON_GRATE_SLAB);
                        output.accept(ModBlocks.BACKROOMS_LAMP_BLOCK);
                        output.accept(ModBlocks.CEILING_SUPPORT);
                        output.accept(ModBlocks.EXIT_SIGN);
                        output.accept(ModBlocks.BLACK_MOLD_1);
                        output.accept(ModBlocks.BLACK_MOLD_2);
                        output.accept(ModBlocks.BLACK_MOLD_3);
                        output.accept(ModBlocks.BLACK_MOLD_4);
                        output.accept(ModBlocks.BLACK_MOLD_5);
                        output.accept(ModBlocks.BLUE_BACKROOMS_CARPET_BLOCK);
                        output.accept(ModBlocks.CLEAN_TILE_BLOCK);
                        output.accept(ModBlocks.MOLDY_CARPET_BLOCK);
                    }).build());


    public static void registerModCreativeModeTabs() {
        NullspaceUnexplored.LOGGER.info("Registering Creative Mode Tabs for " + NullspaceUnexplored.MOD_ID);
    }
}