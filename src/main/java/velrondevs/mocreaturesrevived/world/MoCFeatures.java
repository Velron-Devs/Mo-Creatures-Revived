package velrondevs.mocreaturesrevived.world;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.world.feature.MoCBigTreeFeature;
import velrondevs.mocreaturesrevived.world.feature.MoCPortalFeature;
import velrondevs.mocreaturesrevived.world.feature.MoCTowerFeature;
import velrondevs.mocreaturesrevived.world.feature.MoCVinesFeature;

/** Features propias de la Wyvern Lair. */
public final class MoCFeatures {

    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, MoCreaturesRevived.MOD_ID);

    public static final DeferredHolder<Feature<?>, MoCBigTreeFeature> BIG_TREE =
            FEATURES.register("wyvern_big_tree", () -> new MoCBigTreeFeature(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, MoCVinesFeature> VINES =
            FEATURES.register("wyvern_vines", () -> new MoCVinesFeature(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, MoCPortalFeature> PORTAL =
            FEATURES.register("wyvern_portal", () -> new MoCPortalFeature(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, MoCTowerFeature> TOWER =
            FEATURES.register("wyvern_tower", () -> new MoCTowerFeature(NoneFeatureConfiguration.CODEC));

    private MoCFeatures() {
    }
}
