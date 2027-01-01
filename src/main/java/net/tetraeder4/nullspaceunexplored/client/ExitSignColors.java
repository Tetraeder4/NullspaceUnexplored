package net.tetraeder4.nullspaceunexplored.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.tetraeder4.nullspaceunexplored.block.ModBlocks;

import java.util.List;

public final class ExitSignColors implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Tint the entire unlit panel while leaving the mounting bracket unchanged.
        BlockColorRegistry.register(List.of(state -> 0xFF737373), ModBlocks.EXIT_SIGN);
    }
}
