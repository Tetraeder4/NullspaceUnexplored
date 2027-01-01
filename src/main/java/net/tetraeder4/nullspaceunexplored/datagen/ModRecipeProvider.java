package net.tetraeder4.nullspaceunexplored.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;
import net.tetraeder4.nullspaceunexplored.block.ModBlocks;
import net.tetraeder4.nullspaceunexplored.item.ModItems;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends FabricRecipeProvider {
    public ModRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected @NonNull RecipeProvider createRecipeProvider(HolderLookup.@NonNull Provider registries, @NonNull RecipeOutput output) {
        return new RecipeProvider(registries, output) {
            @Override
            public void buildRecipes() {
                oreSmelting(List.of(ModBlocks.BACKROOMS_CARPET_BLOCK), RecipeCategory.BUILDING_BLOCKS, CookingBookCategory.BLOCKS, Items.YELLOW_WOOL, 0.1f, 200, "soggy carpet");
                oreSmelting(List.of(Items.BRICK), RecipeCategory.MISC, CookingBookCategory.MISC, ModItems.REINFORCED_BRICK, 0.1f, 200, "reinforced bricks");

                oreBlasting(List.of(Blocks.WHITE_CONCRETE_POWDER), RecipeCategory.BUILDING_BLOCKS, CookingBookCategory.BLOCKS, ModBlocks.CLEAN_TILE_BLOCK, 0.1f, 500, "clean tiles");

                shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.BACKROOMS_CARPET_BLOCK, 8)
                        .pattern("WWW")
                        .pattern("WBW")
                        .pattern("WWW")
                        .define('W', Items.YELLOW_WOOL)
                        .define('B', Items.WATER_BUCKET)
                        .unlockedBy(getHasName(ModBlocks.BACKROOMS_CARPET_BLOCK), has(ModBlocks.BACKROOMS_CARPET_BLOCK))
                        .group("soggy carpet").save(output);

                shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.IRON_GRATE, 4)
                        .pattern(" W ")
                        .pattern("W W")
                        .pattern(" W ")
                        .define('W', Items.IRON_BLOCK)
                        .unlockedBy(getHasName(ModBlocks.IRON_GRATE), has(ModBlocks.IRON_GRATE))
                        .group("iron grate").save(output);

                shaped(RecipeCategory.DECORATIONS, ModBlocks.EXIT_SIGN)
                        .pattern(" G ")
                        .pattern("GLG")
                        .pattern(" G ")
                        .define('G', Items.GREEN_DYE)
                        .define('L', Items.REDSTONE_LAMP)
                        .unlockedBy(getHasName(Items.REDSTONE_LAMP), has(Items.REDSTONE_LAMP))
                        .save(output);

                shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.CEILING_SUPPORT,4)
                        .pattern("N N")
                        .pattern("BBB")
                        .define('N', Items.IRON_NUGGET)
                        .define('B', Items.IRON_INGOT)
                        .unlockedBy(getHasName(ModBlocks.CEILING_SUPPORT), has(ModBlocks.CEILING_SUPPORT))
                        .save(output);

                shapeless(RecipeCategory.MISC, ModBlocks.YELLOW_WALL_BLOCK, 8)
                        .requires(Items.SAND, 4)
                        .requires(Items.PAPER, 4)
                        .requires(Items.YELLOW_DYE, 1)
                        .unlockedBy(getHasName(Items.YELLOW_DYE), has(Items.YELLOW_DYE))
                        .group("yellow wall").save(output, "yellow_wall_from_sand_paper_dye");

                shapeless(RecipeCategory.MISC, ModBlocks.WHITE_WALL_BLOCK, 8)
                        .requires(Items.SAND, 4)
                        .requires(Items.PAPER, 4)
                        .requires(Items.WHITE_DYE, 1)
                        .unlockedBy(getHasName(Items.WHITE_DYE), has(Items.WHITE_DYE))
                        .group("white wall").save(output, "white_wall_from_sand_paper_dye");
                shapeless(RecipeCategory.MISC, ModBlocks.RED_WALL_BLOCK, 8)
                        .requires(Items.SAND, 4)
                        .requires(Items.PAPER, 4)
                        .requires(Items.RED_DYE, 1)
                        .unlockedBy(getHasName(Items.RED_DYE), has(Items.RED_DYE))
                        .group("red wall").save(output, "red_wall_from_sand_paper_dye");
                shapeless(RecipeCategory.MISC, ModBlocks.BLACK_WALL_BLOCK, 8)
                        .requires(Items.SAND, 4)
                        .requires(Items.PAPER, 4)
                        .requires(Items.BLACK_DYE, 1)
                        .unlockedBy(getHasName(Items.BLACK_DYE), has(Items.BLACK_DYE))
                        .group("black wall").save(output, "black_wall_from_sand_paper_dye");
                shapeless(RecipeCategory.MISC, ModBlocks.GREEN_WALL_BLOCK, 8)
                        .requires(Items.SAND, 4)
                        .requires(Items.PAPER, 4)
                        .requires(Items.GREEN_DYE, 1)
                        .unlockedBy(getHasName(Items.GREEN_DYE), has(Items.GREEN_DYE))
                        .group("green wall").save(output, "green_wall_from_sand_paper_dye");

                shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.DAMAGED_WHITE_WALL_BLOCK, 2)
                        .requires(ModItems.REINFORCED_BRICK, 1)
                        .requires(ModBlocks.WHITE_WALL_BLOCK, 1)
                        .unlockedBy(getHasName(ModItems.REINFORCED_BRICK), has(ModItems.REINFORCED_BRICK))
                        .group("white wall").save(output, "damaged_white_wall_from_reinforced_brick");

                shapeless(RecipeCategory.MISC, ModItems.CARDBOARD, 4)
                        .requires(ModBlocks.CARDBOARD_BLOCK)
                        .unlockedBy(getHasName(ModBlocks.CARDBOARD_BLOCK), has(ModBlocks.CARDBOARD_BLOCK))
                        .group("cardboard").save(output);

                stairBuilder(ModBlocks.YELLOW_WALL_STAIRS, Ingredient.of(ModBlocks.YELLOW_WALL_STAIRS))
                        .unlockedBy(getHasName(ModBlocks.YELLOW_WALL_BLOCK), has(ModBlocks.YELLOW_WALL_BLOCK))
                        .group("yellow wall").save(output);

                stairBuilder(ModBlocks.WHITE_WALL_STAIRS, Ingredient.of(ModBlocks.WHITE_WALL_BLOCK))
                        .unlockedBy(getHasName(ModBlocks.WHITE_WALL_BLOCK), has(ModBlocks.WHITE_WALL_BLOCK))
                        .group("white wall").save(output);
                stairBuilder(ModBlocks.RED_WALL_STAIRS, Ingredient.of(ModBlocks.RED_WALL_BLOCK))
                        .unlockedBy(getHasName(ModBlocks.RED_WALL_BLOCK), has(ModBlocks.RED_WALL_BLOCK))
                        .group("red wall").save(output);
                stairBuilder(ModBlocks.BLACK_WALL_STAIRS, Ingredient.of(ModBlocks.BLACK_WALL_BLOCK))
                        .unlockedBy(getHasName(ModBlocks.BLACK_WALL_BLOCK), has(ModBlocks.BLACK_WALL_BLOCK))
                        .group("black wall").save(output);
                stairBuilder(ModBlocks.GREEN_WALL_STAIRS, Ingredient.of(ModBlocks.GREEN_WALL_BLOCK))
                        .unlockedBy(getHasName(ModBlocks.GREEN_WALL_BLOCK), has(ModBlocks.GREEN_WALL_BLOCK))
                        .group("green wall").save(output);

                stairBuilder(ModBlocks.SOGGY_CARPET_STAIRS, Ingredient.of(ModBlocks.BACKROOMS_CARPET_BLOCK))
                        .unlockedBy(getHasName(ModBlocks.BACKROOMS_CARPET_BLOCK), has(ModBlocks.BACKROOMS_CARPET_BLOCK))
                        .group("soggy carpet").save(output);

                stairBuilder(ModBlocks.IRON_GRATE_STAIRS, Ingredient.of(ModBlocks.IRON_GRATE))
                        .unlockedBy(getHasName(ModBlocks.IRON_GRATE), has(ModBlocks.IRON_GRATE))
                        .group("iron grate").save(output);

                stairBuilder(ModBlocks.CARDBOARD_STAIRS, Ingredient.of(ModBlocks.CARDBOARD_BLOCK))
                        .unlockedBy(getHasName(ModBlocks.CARDBOARD_BLOCK), has(ModBlocks.CARDBOARD_BLOCK))
                        .group("cardboard").save(output);

                bricksBuilder(RecipeCategory.BUILDING_BLOCKS, ModBlocks.REINFORCED_BRICK_BLOCK, Ingredient.of(ModItems.REINFORCED_BRICK))
                        .unlockedBy(getHasName(ModItems.YELLOW_WALL_DEBRIS), has(ModItems.YELLOW_WALL_DEBRIS))
                        .group("reinforced bricks").save(output, "reinforced_brick_block");

                shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.CARDBOARD_BLOCK,1)
                        .pattern("CC")
                        .pattern("CC")
                        .define('C', ModItems.CARDBOARD)
                        .unlockedBy(getHasName(ModItems.CARDBOARD), has(ModItems.CARDBOARD))
                        .group("cardboard").save(output);

                shaped(RecipeCategory.MISC, ModItems.CARDBOARD, 1)
                        .pattern("PP")
                        .define('P', Items.PAPER)
                        .unlockedBy(getHasName(Items.PAPER), has(Items.PAPER))
                        .group("cardboard").save(output, "cardboard_from_paper");

                shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.YELLOW_WALL_BLOCK, 1)
                        .pattern("DD")
                        .pattern("DD")
                        .define('D', ModItems.YELLOW_WALL_DEBRIS)
                        .unlockedBy(getHasName(ModItems.YELLOW_WALL_DEBRIS), has(ModItems.YELLOW_WALL_DEBRIS))
                        .group("yellow wall").save(output);

                slab(RecipeCategory.BUILDING_BLOCKS, ModBlocks.YELLOW_WALL_SLAB, ModBlocks.YELLOW_WALL_BLOCK);
                slab(RecipeCategory.BUILDING_BLOCKS, ModBlocks.WHITE_WALL_SLAB, ModBlocks.WHITE_WALL_BLOCK);
                slab(RecipeCategory.BUILDING_BLOCKS, ModBlocks.RED_WALL_SLAB, ModBlocks.RED_WALL_BLOCK);
                slab(RecipeCategory.BUILDING_BLOCKS, ModBlocks.BLACK_WALL_SLAB, ModBlocks.BLACK_WALL_BLOCK);
                slab(RecipeCategory.BUILDING_BLOCKS, ModBlocks.GREEN_WALL_SLAB, ModBlocks.GREEN_WALL_BLOCK);
                slab(RecipeCategory.BUILDING_BLOCKS, ModBlocks.SOGGY_CARPET_SLAB, ModBlocks.BACKROOMS_CARPET_BLOCK);
                slab(RecipeCategory.BUILDING_BLOCKS, ModBlocks.IRON_GRATE_SLAB, ModBlocks.IRON_GRATE_SLAB);
                slab(RecipeCategory.BUILDING_BLOCKS, ModBlocks.CARDBOARD_SLAB, ModBlocks.CARDBOARD_BLOCK);

                wall(RecipeCategory.BUILDING_BLOCKS, ModBlocks.YELLOW_WALL, ModBlocks.YELLOW_WALL_BLOCK);
                wall(RecipeCategory.BUILDING_BLOCKS, ModBlocks.WHITE_WALL, ModBlocks.WHITE_WALL_BLOCK);
                wall(RecipeCategory.BUILDING_BLOCKS, ModBlocks.RED_WALL, ModBlocks.RED_WALL_BLOCK);
                wall(RecipeCategory.BUILDING_BLOCKS, ModBlocks.BLACK_WALL, ModBlocks.BLACK_WALL_BLOCK);
                wall(RecipeCategory.BUILDING_BLOCKS, ModBlocks.GREEN_WALL, ModBlocks.GREEN_WALL_BLOCK);
            }
        };
    }

    @Override
    public @NonNull String getName() {
        return "Nullspace Unexplored Recipes";
    }
}
