package velrondevs.mocreaturesrevived.network.message;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

public record MoCMessageEntityJump() implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MoCMessageEntityJump> TYPE =
            new CustomPacketPayload.Type<>(MoCreaturesRevived.id("entity_jump"));

    public static final StreamCodec<ByteBuf, MoCMessageEntityJump> STREAM_CODEC = StreamCodec.unit(new MoCMessageEntityJump());

    @Override
    public CustomPacketPayload.Type<MoCMessageEntityJump> type() {
        return TYPE;
    }
}
