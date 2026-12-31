package net.tetraeder4.nullspaceunexplored.portal;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.tetraeder4.nullspaceunexplored.NullspaceUnexplored;

// Each connection can report only its own visibility of a particular opening.
public record DoorSight(int id, boolean visible) implements CustomPacketPayload {
    public static final Type<DoorSight> TYPE = new Type<>(NullspaceUnexplored.id("door_sight"));
    public static final StreamCodec<ByteBuf, DoorSight> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, DoorSight::id, ByteBufCodecs.BOOL, DoorSight::visible, DoorSight::new);

    @Override
    public Type<DoorSight> type() {
        return TYPE;
    }
}
