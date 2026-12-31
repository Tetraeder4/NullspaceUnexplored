package net.tetraeder4.nullspaceunexplored.item;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.tetraeder4.nullspaceunexplored.NullspaceUnexplored;
import net.tetraeder4.nullspaceunexplored.block.ModBlocks;

import java.util.function.Function;

public class ModItems {
    public static final Item YELLOW_WALL_DEBRIS = registerItem("yellow_wall_debris", Item::new);
    public static final Item REINFORCED_BRICK = registerItem("reinforced_brick", Item::new);
    public static final Item LIGHT_PANEL =registerItem("light_panel", Item::new);
    public static final Item CARDBOARD =registerItem("cardboard", Item::new);
    public static final Item CEILING_PANEL = registerItem("ceiling_panel", Item::new);

    public static final Item MYSTERIOUS_FUNGUS_SPORES = registerItem("mysterious_fungus_spores",
            properties -> new BlockItem(ModBlocks.MYSTERIOUS_FUNGUS_CROP, properties.useItemDescriptionPrefix()));

    public static final Item MYSTERIOUS_FUNGUS = registerItem("mysterious_fungus", Item::new);
    private static Item registerItem(String name, Function<Item.Properties, Item> function) {
        var id = NullspaceUnexplored.id(name);
        return Registry.register(BuiltInRegistries.ITEM, id,
                function.apply(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))));
    }

    public static void registerModItems() {
        NullspaceUnexplored.LOGGER.info("Registering Mod Items for " + NullspaceUnexplored.MOD_ID);
    }
}

