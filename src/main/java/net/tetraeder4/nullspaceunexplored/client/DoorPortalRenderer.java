package net.tetraeder4.nullspaceunexplored.client;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import net.tetraeder4.nullspaceunexplored.portal.DoorCrossing;
import net.tetraeder4.nullspaceunexplored.portal.DoorView;

import java.util.HashMap;
import java.util.Map;

import static net.tetraeder4.nullspaceunexplored.NullspaceUnexplored.id;
import static net.tetraeder4.nullspaceunexplored.portal.DoorView.*;

public final class DoorPortalRenderer implements ClientModInitializer {
    private static final Identifier BLOCKS = id("door_blocks");
    private static final Identifier WALL_TILE = id("textures/block/backrooms_wall_block.png");
    private static final Identifier CARPET_TILE = id("textures/block/backrooms_carpet_block.png");
    private static final Identifier CEILING_TILE = id("textures/block/filled_ceiling_support.png");
    private static final Identifier LIGHT_TILE = id("textures/block/light_ceiling_support.png");
    // Register during client initialization so Minecraft precompiles the shaders on resource load.
    private static final RenderPipeline DOOR = createPipeline("door_view", false);
    private static final RenderType CROSSING = createLayer(createPipeline("door_crossing", true), BLOCKS);

    private static RenderPipeline createPipeline(String name, boolean fullscreen) {
        var builder = RenderPipeline.builder(RenderPipelines.MATRICES_PROJECTION_SNIPPET)
                    .withLocation(id("pipeline/" + name))
                    .withVertexShader(id("core/door_view"))
                    .withFragmentShader(id("core/door_view"))
                    .withShaderDefine("ROOM_HEIGHT", HEIGHT)
                    .withShaderDefine("ROOM_BEHIND", BEHIND)
                    .withShaderDefine("ROOM_DEPTH", DEPTH)
                    .withShaderDefine("CARPET_ID", CARPET)
                    .withShaderDefine("CEILING_ID", CEILING)
                    .withShaderDefine("LIGHT_ID", LIGHT)
                    .withSampler("Blocks")
                    .withSampler("WallTile")
                    .withSampler("CarpetTile")
                    .withSampler("CeilingTile")
                    .withSampler("LightTile")
                    .withSampler("Sampler2")
                    .withVertexFormat(DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS)
                    .withCull(false);
        if (fullscreen) {
            builder.withShaderDefine("DOOR_CROSSING").withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT));
        } else {
            builder.withDepthStencilState(DepthStencilState.DEFAULT);
        }
        return RenderPipelines.register(builder.build());
    }

    private static RenderType createLayer(RenderPipeline pipeline, Identifier texture) {
        return RenderType.create(texture.toString(), RenderSetup.builder(pipeline)
                .withTexture("Blocks", texture)
                .withTexture("WallTile", WALL_TILE)
                .withTexture("CarpetTile", CARPET_TILE)
                .withTexture("CeilingTile", CEILING_TILE)
                .withTexture("LightTile", LIGHT_TILE)
                .useLightmap()
                .createRenderSetup());
    }

    private final Map<Integer, DoorVisibility> views = new HashMap<>();
    private DynamicTexture blocks;
    private byte[] uploaded;
    private DoorVisibility approaching;

    @Override
    public void onInitializeClient() {
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            var textures = client.getTextureManager();
            textures.getTexture(WALL_TILE);
            textures.getTexture(CARPET_TILE);
            textures.getTexture(CEILING_TILE);
            textures.getTexture(LIGHT_TILE);
            blocks = new DynamicTexture("Nullspace entrance blocks", WIDTH, DoorLighting.TEXTURE_HEIGHT, true);
            textures.register(BLOCKS, blocks);
        });
        ClientPlayNetworking.registerGlobalReceiver(DoorView.TYPE, (payload, context) -> setView(payload));
        ClientPlayNetworking.registerGlobalReceiver(DoorCrossing.TYPE, (payload, context) -> {
            DoorVisibility entry = views.get(payload.id());
            if (entry == null) return;
            bindCrossing(entry);
            DoorTransition.expect(payload.id(), payload.landing(), entry.view.forward());
        });
        ClientTickEvents.END_CLIENT_TICK.register(DoorTransition::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            DoorTransition.reset();
            views.values().forEach(DoorVisibility::close);
            views.clear();
            approaching = null;
            uploaded = null;
            if (blocks != null) {
                client.getTextureManager().release(BLOCKS);
                blocks = null;
            }
        });
        LevelRenderEvents.END_EXTRACTION.register(context -> {
            var state = context.levelState();
            approaching = null;
            if (DoorTransition.landing() == null && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
                for (DoorVisibility entry : views.values()) {
                    if (entry.approaching(state.cameraRenderState.pos)) approaching = entry;
                }
            }
            // Clouds and the world border render in separate passes after END_MAIN.
            // Suppress both only for frames in which the full-screen room replaces
            // the source world.
            if (approaching != null || DoorTransition.landing() != null) {
                state.cloudColor = 0;
                state.worldBorderRenderState.alpha = 0;
            }
        });
        LevelRenderEvents.AFTER_SOLID_FEATURES.register(this::render);
        LevelRenderEvents.END_MAIN.register(this::renderCrossing);
    }

    private void setView(DoorView payload) {
        DoorTransition.cancelPending(payload.id());
        DoorVisibility old = views.remove(payload.id());
        if (old != null) {
            if (approaching == old) approaching = null;
            old.close();
        }
        if (blocks != null && payload.blocks().length == SIZE && payload.forward().getStepY() == 0) {
            // Each opening can show different terrain. Bake once per snapshot, even
            // when multiple players have opened doors in the same room.
            Identifier texture = id("door_blocks/" + payload.id());
            DynamicTexture preview = new DynamicTexture("Nullspace door", WIDTH, DoorLighting.TEXTURE_HEIGHT, true);
            var client = Minecraft.getInstance();
            DoorLighting.bake(preview.getPixels(), payload.blocks(), client.options.ambientOcclusion().get());
            preview.upload();
            client.getTextureManager().register(texture, preview);
            views.put(payload.id(), new DoorVisibility(payload, texture, preview, createLayer(DOOR, texture)));
        }
    }

    // The full-screen pass outlives the door's close packet during a dimension change.
    private void bindCrossing(DoorVisibility entry) {
        if (uploaded == entry.view.blocks()) return;
        blocks.getPixels().copyFrom(entry.preview.getPixels());
        blocks.upload();
        uploaded = entry.view.blocks();
    }

    private void render(LevelRenderContext context) {
        if (DoorTransition.landing() != null) return;
        var camera = context.levelState().cameraRenderState;
        for (DoorVisibility entry : views.values()) {
            DoorView view = entry.view;
            Vec3 bottom = view.bottom().subtract(camera.pos);
            Direction forward = view.forward();
            if (entry == approaching) {
                entry.crossing();
                continue;
            }
            if (approaching != null || bottom.dot(forward.getUnitVec3()) <= 0) {
                entry.hidden();
                continue;
            }

            // Draw behind the entire door. Its opaque pixels have already written
            // depth, so the same continuous view shows through the cutouts.
            float half = APERTURE_HALF_WIDTH;
            Vec3 left = forward.getCounterClockWise().getUnitVec3().scale(half);
            Vec3 a = bottom.add(left);
            Vec3 b = bottom.subtract(left);
            VertexConsumer vertices = context.bufferSource().getBuffer(entry.layer);
            vertex(vertices, a, forward, half, 0, 255);
            vertex(vertices, b, forward, -half, 0, 255);
            vertex(vertices, b.add(0, 2, 0), forward, -half, 2, 255);
            vertex(vertices, a.add(0, 2, 0), forward, half, 2, 255);
            entry.draw(camera, () -> context.bufferSource().endBatch(entry.layer));
        }
    }

    private void renderCrossing(LevelRenderContext context) {
        if (blocks == null) return;
        Vec3 camera = context.levelState().cameraRenderState.pos;
        Vec3 offset;
        Direction forward;
        int alpha;
        if (DoorTransition.landing() != null) {
            offset = camera.subtract(DoorTransition.landing().getBottomCenter()).add(0, 0, 0.5);
            forward = Direction.SOUTH;
            alpha = DoorTransition.opacity();
        } else if (approaching != null) {
            bindCrossing(approaching);
            forward = approaching.view.forward();
            offset = camera.subtract(approaching.view.bottom());
            alpha = 255;
        } else {
            return;
        }
        if (alpha == 0) return;
        VertexConsumer vertices = context.bufferSource().getBuffer(CROSSING);
        vertex(vertices, offset, forward, -1, -1, alpha);
        vertex(vertices, offset, forward, 1, -1, alpha);
        vertex(vertices, offset, forward, 1, 1, alpha);
        vertex(vertices, offset, forward, -1, 1, alpha);
        context.bufferSource().endBatch(CROSSING);
    }

    private static void vertex(VertexConsumer vertices, Vec3 point, Direction forward, float x, float y, int alpha) {
        // UV carries either aperture coordinates or clip coordinates for the full-screen view.
        vertices.addVertex((float) point.x, (float) point.y, (float) point.z)
                .setUv(x, y)
                .setColor(127 + forward.getStepX() * 127, 127 + forward.getStepZ() * 127, 0, alpha);
    }
}
