package velrondevs.mocreaturesrevived.network.message;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

public record MoCMessageInstaSpawn(int entityId, int numberToSpawn) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MoCMessageInstaSpawn> TYPE =
            new CustomPacketPayload.Type<>(MoCreaturesRevived.id("insta_spawn"));

    public static final StreamCodec<ByteBuf, MoCMessageInstaSpawn> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, MoCMessageInstaSpawn::entityId,
            ByteBufCodecs.VAR_INT, MoCMessageInstaSpawn::numberToSpawn,
            MoCMessageInstaSpawn::new);

    @Override
    public CustomPacketPayload.Type<MoCMessageInstaSpawn> type() {
        return TYPE;
    }
}
