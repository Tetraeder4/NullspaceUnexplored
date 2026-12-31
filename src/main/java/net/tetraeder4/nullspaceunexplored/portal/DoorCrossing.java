package net.tetraeder4.nullspaceunexplored.portal;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.tetraeder4.nullspaceunexplored.NullspaceUnexplored;

// Sent immediately before vanilla's dimension change, only for a successful door crossing.
public record DoorCrossing(int id, BlockPos landing) implements CustomPacketPayload {
    public static final Type<DoorCrossing> TYPE = new Type<>(NullspaceUnexplored.id("door_crossing"));
    public static final StreamCodec<ByteBuf, DoorCrossing> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, DoorCrossing::id, BlockPos.STREAM_CODEC, DoorCrossing::landing, DoorCrossing::new);

    @Override
    public Type<DoorCrossing> type() {
        return TYPE;
    }
}
