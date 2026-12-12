package velrondevs.mocreaturesrevived.network.message;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

public record MoCMessageTwoBytes(int entityId, byte slot, byte value) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MoCMessageTwoBytes> TYPE =
            new CustomPacketPayload.Type<>(MoCreaturesRevived.id("two_bytes"));

    public static final StreamCodec<ByteBuf, MoCMessageTwoBytes> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, MoCMessageTwoBytes::entityId,
            ByteBufCodecs.BYTE, MoCMessageTwoBytes::slot,
            ByteBufCodecs.BYTE, MoCMessageTwoBytes::value,
            MoCMessageTwoBytes::new);

    @Override
    public CustomPacketPayload.Type<MoCMessageTwoBytes> type() {
        return TYPE;
    }
}
