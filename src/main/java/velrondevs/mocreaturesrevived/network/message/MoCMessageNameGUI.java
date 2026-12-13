package velrondevs.mocreaturesrevived.network.message;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

public record MoCMessageNameGUI(int entityId) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MoCMessageNameGUI> TYPE =
            new CustomPacketPayload.Type<>(MoCreaturesRevived.id("name_gui"));

    public static final StreamCodec<ByteBuf, MoCMessageNameGUI> STREAM_CODEC = 
            StreamCodec.composite(ByteBufCodecs.VAR_INT, MoCMessageNameGUI::entityId, MoCMessageNameGUI::new);

    @Override
    public CustomPacketPayload.Type<MoCMessageNameGUI> type() {
        return TYPE;
    }
}
