package net.tetraeder4.nullspaceunexplored.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.tetraeder4.nullspaceunexplored.portal.DoorSight;
import net.tetraeder4.nullspaceunexplored.portal.DoorView;

import static org.lwjgl.opengl.GL15C.*;
import static org.lwjgl.opengl.GL33C.GL_ANY_SAMPLES_PASSED;

final class DoorVisibility {
    final DoorView view;
    final DynamicTexture preview;
    final RenderType layer;
    private final Identifier texture;
    private final long opened = Util.getMillis();
    private int query;
    private boolean pending;
    private boolean reported;
    private boolean visible;
    private long lastReport;
    private double previousDepth = Double.NaN;
    private boolean crossing;

    DoorVisibility(DoorView view, Identifier texture, DynamicTexture preview, RenderType layer) {
        this.view = view;
        this.texture = texture;
        this.preview = preview;
        this.layer = layer;
    }

    void close() {
        release();
        Minecraft.getInstance().getTextureManager().release(texture);
    }

    // Predict the near-plane crossing only after approaching from the entry side.
    // Walking out of the doorway from behind must never start the full-screen effect.
    boolean approaching(Vec3 camera) {
        Vec3 offset = camera.subtract(view.bottom());
        Vec3 normal = view.forward().getUnitVec3();
        double depth = offset.dot(normal);
        if (depth < -0.10 || depth > 1.5 || offset.y < 0 || offset.y > 2 || !view.insideWidth(offset)
                || Minecraft.getInstance().player.getLookAngle().dot(normal) <= 0) {
            crossing = false;
        } else if (previousDepth < 0 && depth > previousDepth) {
            crossing = true;
        }
        previousDepth = depth;
        return crossing;
    }

    void hidden() {
        if (pending) release();
        report(false);
    }

    void crossing() {
        if (pending) release();
        report(true);
    }

    // Measure only this door's draw. The depth test includes terrain and solid entities,
    // and even one surviving sample at the edge of the viewport keeps the portal alive.
    void draw(CameraRenderState camera, Runnable flush) {
        if (!"OpenGL".equals(RenderSystem.getDevice().getBackendName())
                || glGetQueryi(GL_ANY_SAMPLES_PASSED, GL_CURRENT_QUERY) != 0) {
            flush.run();
            report(visibleByRay(camera));
            return;
        }
        if (pending) {
            if (glGetQueryObjecti(query, GL_QUERY_RESULT_AVAILABLE) == 0) {
                flush.run(); // Never stall the render thread waiting for the GPU.
                return;
            }
            report(glGetQueryObjecti(query, GL_QUERY_RESULT) != 0);
        }
        if (query == 0) query = glGenQueries();
        glBeginQuery(GL_ANY_SAMPLES_PASSED, query);
        try {
            flush.run();
        } finally {
            glEndQuery(GL_ANY_SAMPLES_PASSED);
            pending = true;
        }
    }

    private void release() {
        if (query != 0) glDeleteQueries(query);
        query = 0;
        pending = false;
    }

    private void report(boolean nowVisible) {
        long now = Util.getMillis();
        // On opening, the old chunk mesh can still contain the closed door.
        if (!reported && !nowVisible && now - opened < 250) return;
        if (reported && nowVisible == visible && (!visible || now - lastReport < 1000)) return;
        if (!ClientPlayNetworking.canSend(DoorSight.TYPE)) return;
        ClientPlayNetworking.send(new DoorSight(view.id(), nowVisible));
        visible = nowVisible;
        reported = true;
        lastReport = now;
    }

    // Fallback for non-GL backends or another mod already using the occlusion query target.
    private boolean visibleByRay(CameraRenderState camera) {
        Minecraft client = Minecraft.getInstance();
        Vec3 left = view.forward().getCounterClockWise().getUnitVec3();
        double half = DoorView.APERTURE_HALF_WIDTH - 0.001;
        for (int u = 0; u <= 6; u++) {
            double x = -half + 2 * half * u / 6;
            for (int v = 0; v <= 12; v++) {
                Vec3 point = view.bottom().add(left.scale(x)).add(0, 0.001 + 1.998 * v / 12, 0);
                if (!camera.cullFrustum.isVisible(AABB.ofSize(point, 0.15, 0.18, 0.15))) continue;
                ClipContext ray = new ClipContext(camera.pos, point, ClipContext.Block.VISUAL,
                        ClipContext.Fluid.NONE, client.player);
                if (client.level.clip(ray).getType() == HitResult.Type.MISS) return true;
            }
        }
        return false;
    }
}
