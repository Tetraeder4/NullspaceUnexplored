package net.tetraeder4.nullspaceunexplored.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Player.class)
public interface PlayerHandAccessor {
    @Accessor("lastItemInMainHand")
    ItemStack nullspace$getLastMainHandItem();

    @Accessor("lastItemInMainHand")
    void nullspace$setLastMainHandItem(ItemStack stack);
}
