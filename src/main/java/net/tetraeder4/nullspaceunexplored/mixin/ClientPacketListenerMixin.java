package net.tetraeder4.nullspaceunexplored.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.tetraeder4.nullspaceunexplored.client.DoorTransition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientPacketListener.class)
abstract class ClientPacketListenerMixin {
    // Keep vanilla's chunk readiness tracker and player-loaded handshake intact.
    @WrapWithCondition(method = "startWaitingForNewLevel", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/Minecraft;setScreenAndShow(Lnet/minecraft/client/gui/screens/Screen;)V"))
    private boolean nullspaceShowLoadingScreen(Minecraft client, Screen screen, LocalPlayer newPlayer) {
        return !DoorTransition.begin(client, screen, newPlayer);
    }
}
