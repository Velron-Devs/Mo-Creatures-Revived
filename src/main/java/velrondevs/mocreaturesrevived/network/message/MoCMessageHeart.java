package velrondevs.mocreaturesrevived.network.message;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

public record MoCMessageHeart(int entityId) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MoCMessageHeart> TYPE =
            new CustomPacketPayload.Type<>(MoCreaturesRevived.id("heart"));

    public static final StreamCodec<ByteBuf, MoCMessageHeart> STREAM_CODEC = 
            StreamCodec.composite(ByteBufCodecs.VAR_INT, MoCMessageHeart::entityId, MoCMessageHeart::new);

    @Override
    public CustomPacketPayload.Type<MoCMessageHeart> type() {
        return TYPE;
    }
}
