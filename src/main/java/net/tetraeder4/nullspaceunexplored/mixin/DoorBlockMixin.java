package net.tetraeder4.nullspaceunexplored.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.tetraeder4.nullspaceunexplored.portal.DoorPortals;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DoorBlock.class)
abstract class DoorBlockMixin {
    // Run after vanilla actually toggles the door, including clicks on its upper half.
    @Inject(method = "useWithoutItem", at = @At("RETURN"))
    private void nullspaceAfterUse(BlockState state, Level level, BlockPos pos, Player player,
                                   BlockHitResult hit, CallbackInfoReturnable<InteractionResult> result) {
        if (player instanceof ServerPlayer opener && result.getReturnValue().consumesAction()) {
            DoorPortals.onDoorUse(opener, pos, level.getBlockState(pos));
        }
    }
}
