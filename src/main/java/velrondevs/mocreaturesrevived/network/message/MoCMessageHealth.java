package velrondevs.mocreaturesrevived.network.message;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

public record MoCMessageHealth(int entityId, float health) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MoCMessageHealth> TYPE =
            new CustomPacketPayload.Type<>(MoCreaturesRevived.id("health"));

    public static final StreamCodec<ByteBuf, MoCMessageHealth> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, MoCMessageHealth::entityId,
            ByteBufCodecs.FLOAT, MoCMessageHealth::health,
            MoCMessageHealth::new);

    @Override
    public CustomPacketPayload.Type<MoCMessageHealth> type() {
        return TYPE;
    }
}
