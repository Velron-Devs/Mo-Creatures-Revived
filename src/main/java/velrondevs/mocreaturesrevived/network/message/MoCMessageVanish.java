package velrondevs.mocreaturesrevived.network.message;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

public record MoCMessageVanish(int entityId) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MoCMessageVanish> TYPE =
            new CustomPacketPayload.Type<>(MoCreaturesRevived.id("vanish"));

    public static final StreamCodec<ByteBuf, MoCMessageVanish> STREAM_CODEC = 
            StreamCodec.composite(ByteBufCodecs.VAR_INT, MoCMessageVanish::entityId, MoCMessageVanish::new);

    @Override
    public CustomPacketPayload.Type<MoCMessageVanish> type() {
        return TYPE;
    }
}
