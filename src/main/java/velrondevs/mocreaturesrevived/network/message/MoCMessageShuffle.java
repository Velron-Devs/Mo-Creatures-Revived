package velrondevs.mocreaturesrevived.network.message;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

public record MoCMessageShuffle(int entityId, boolean flag) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MoCMessageShuffle> TYPE =
            new CustomPacketPayload.Type<>(MoCreaturesRevived.id("shuffle"));

    public static final StreamCodec<ByteBuf, MoCMessageShuffle> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, MoCMessageShuffle::entityId,
            ByteBufCodecs.BOOL, MoCMessageShuffle::flag,
            MoCMessageShuffle::new);

    @Override
    public CustomPacketPayload.Type<MoCMessageShuffle> type() {
        return TYPE;
    }
}
