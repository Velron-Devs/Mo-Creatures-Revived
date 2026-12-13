package velrondevs.mocreaturesrevived.world;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.world.feature.MoCBigTreeFeature;
import velrondevs.mocreaturesrevived.world.feature.MoCPortalFeature;
import velrondevs.mocreaturesrevived.world.feature.MoCTowerFeature;
import velrondevs.mocreaturesrevived.world.feature.MoCVinesFeature;

/** Tipos de feature propios de la Wyvern Lair. */
public final class MoCFeatures {

    public static final DeferredRegister<MapCodec<? extends Feature>> FEATURES =
            DeferredRegister.create(Registries.FEATURE_TYPE, MoCreaturesRevived.MOD_ID);

    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<MoCBigTreeFeature>> BIG_TREE =
            FEATURES.register("wyvern_big_tree", () -> MoCBigTreeFeature.CODEC);
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<MoCVinesFeature>> VINES =
            FEATURES.register("wyvern_vines", () -> MoCVinesFeature.CODEC);
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<MoCPortalFeature>> PORTAL =
            FEATURES.register("wyvern_portal", () -> MoCPortalFeature.CODEC);
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<MoCTowerFeature>> TOWER =
            FEATURES.register("wyvern_tower", () -> MoCTowerFeature.CODEC);

    private MoCFeatures() {
    }
}
