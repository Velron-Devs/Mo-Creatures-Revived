package velrondevs.mocreaturesrevived.network.message;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

public record MoCMessageAppear(int entityId) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MoCMessageAppear> TYPE =
            new CustomPacketPayload.Type<>(MoCreaturesRevived.id("appear"));

    public static final StreamCodec<ByteBuf, MoCMessageAppear> STREAM_CODEC = 
            StreamCodec.composite(ByteBufCodecs.VAR_INT, MoCMessageAppear::entityId, MoCMessageAppear::new);

    @Override
    public CustomPacketPayload.Type<MoCMessageAppear> type() {
        return TYPE;
    }
}
