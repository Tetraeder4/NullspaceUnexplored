package net.tetraeder4.nullspaceunexplored.portal;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.Direction;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.Vec3;
import net.tetraeder4.nullspaceunexplored.NullspaceUnexplored;
import net.tetraeder4.nullspaceunexplored.worldgen.EntranceTemplate;

// The id identifies a single opening across all viewers. An empty snapshot removes it.
public record DoorView(int id, Vec3 bottom, Direction forward, boolean hingeLeft, byte[] blocks) implements CustomPacketPayload {
    public static final Type<DoorView> TYPE = new Type<>(NullspaceUnexplored.id("door_view"));
    public DoorView closed() {
        return new DoorView(id, bottom, forward, hingeLeft, new byte[0]);
    }

    public static final int WIDTH = EntranceTemplate.WIDTH, HEIGHT = EntranceTemplate.HEIGHT;
    public static final int BEHIND = EntranceTemplate.BEHIND, DEPTH = EntranceTemplate.DEPTH;
    public static final int SIZE = WIDTH * HEIGHT * DEPTH;
    public static final byte AIR = 0, WALL = 1, CARPET = 2, CEILING = 3, LIGHT = 4;
    public static final StreamCodec<ByteBuf, DoorView> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, DoorView::id,
            Vec3.STREAM_CODEC, DoorView::bottom,
            Direction.STREAM_CODEC, DoorView::forward,
            ByteBufCodecs.BOOL, DoorView::hingeLeft,
            ByteBufCodecs.byteArray(SIZE), DoorView::blocks, DoorView::new);

    public static final float APERTURE_HALF_WIDTH = 0.5f;

    // Only physical crossings and their first-person prediction exclude the door leaf.
    public boolean insideWidth(Vec3 offset) {
        double x = offset.dot(forward.getCounterClockWise().getUnitVec3());
        double towardHinge = hingeLeft ? x : -x;
        return towardHinge >= -APERTURE_HALF_WIDTH && towardHinge <= APERTURE_HALF_WIDTH - 3f / 16;
    }

    public static int index(int x, int y, int z) {
        return (z * HEIGHT + y) * WIDTH + x;
    }

    // Keep material and block light in the same byte per voxel.
    public static byte pack(byte material, int light) {
        return (byte) (material | light << 4);
    }

    public static int materialId(byte voxel) {
        return voxel & 15;
    }

    public static int lightLevel(byte voxel) {
        return (voxel & 255) >>> 4;
    }

    @Override
    public Type<DoorView> type() {
        return TYPE;
    }
}
