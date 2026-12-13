package velrondevs.mocreaturesrevived.network.message;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

public record MoCMessageAttachedEntity(int sourceEntityId, int targetEntityId) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MoCMessageAttachedEntity> TYPE =
            new CustomPacketPayload.Type<>(MoCreaturesRevived.id("attached_entity"));

    public static final StreamCodec<ByteBuf, MoCMessageAttachedEntity> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, MoCMessageAttachedEntity::sourceEntityId,
            ByteBufCodecs.VAR_INT, MoCMessageAttachedEntity::targetEntityId,
            MoCMessageAttachedEntity::new);

    @Override
    public CustomPacketPayload.Type<MoCMessageAttachedEntity> type() {
        return TYPE;
    }
}
