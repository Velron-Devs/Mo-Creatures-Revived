package velrondevs.mocreaturesrevived.network.message;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

public record MoCMessageEntityDive() implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MoCMessageEntityDive> TYPE =
            new CustomPacketPayload.Type<>(MoCreaturesRevived.id("entity_dive"));

    public static final StreamCodec<ByteBuf, MoCMessageEntityDive> STREAM_CODEC = StreamCodec.unit(new MoCMessageEntityDive());

    @Override
    public CustomPacketPayload.Type<MoCMessageEntityDive> type() {
        return TYPE;
    }
}
