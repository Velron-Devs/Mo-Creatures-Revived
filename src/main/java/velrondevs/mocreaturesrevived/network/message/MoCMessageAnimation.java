package velrondevs.mocreaturesrevived.network.message;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

public record MoCMessageAnimation(int entityId, int animationType) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MoCMessageAnimation> TYPE =
            new CustomPacketPayload.Type<>(MoCreaturesRevived.id("animation"));

    public static final StreamCodec<ByteBuf, MoCMessageAnimation> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, MoCMessageAnimation::entityId,
            ByteBufCodecs.VAR_INT, MoCMessageAnimation::animationType,
            MoCMessageAnimation::new);

    @Override
    public CustomPacketPayload.Type<MoCMessageAnimation> type() {
        return TYPE;
    }
}
