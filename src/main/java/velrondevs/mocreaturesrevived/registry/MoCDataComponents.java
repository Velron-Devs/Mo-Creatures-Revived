package velrondevs.mocreaturesrevived.registry;

import com.mojang.serialization.Codec;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

public class MoCDataComponents {

    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, MoCreaturesRevived.MOD_ID);

    /** Tipo de huevo del ítem mocegg (era el metadata del ítem). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> EGG_TYPE =
            DATA_COMPONENTS.registerComponentType("egg_type",
                    builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** Lugar desde el que se usó el bastón portal para entrar en la Wyvern Lair. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<GlobalPos>> PORTAL_ORIGIN =
            DATA_COMPONENTS.registerComponentType("portal_origin",
                    builder -> builder.persistent(GlobalPos.CODEC).networkSynchronized(GlobalPos.STREAM_CODEC));
}
