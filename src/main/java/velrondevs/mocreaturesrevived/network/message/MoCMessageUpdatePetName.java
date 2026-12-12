package velrondevs.mocreaturesrevived.network.message;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

public record MoCMessageUpdatePetName(int entityId, String name) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MoCMessageUpdatePetName> TYPE =
            new CustomPacketPayload.Type<>(MoCreaturesRevived.id("update_pet_name"));

    public static final StreamCodec<ByteBuf, MoCMessageUpdatePetName> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, MoCMessageUpdatePetName::entityId,
            ByteBufCodecs.STRING_UTF8, MoCMessageUpdatePetName::name,
            MoCMessageUpdatePetName::new);

    @Override
    public CustomPacketPayload.Type<MoCMessageUpdatePetName> type() {
        return TYPE;
    }
}
