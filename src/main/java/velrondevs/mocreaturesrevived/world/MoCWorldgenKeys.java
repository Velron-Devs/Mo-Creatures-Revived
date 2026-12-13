package velrondevs.mocreaturesrevived.world;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

/** Claves de los registros de worldgen de la Wyvern Lair. */
public final class MoCWorldgenKeys {

    public static final ResourceKey<LevelStem> LEVEL_STEM =
            ResourceKey.create(Registries.LEVEL_STEM, MoCreaturesRevived.id("wyvern_lair"));
    public static final ResourceKey<DimensionType> DIMENSION_TYPE =
            ResourceKey.create(Registries.DIMENSION_TYPE, MoCreaturesRevived.id("wyvern_lair"));
    public static final ResourceKey<NoiseGeneratorSettings> NOISE_SETTINGS =
            ResourceKey.create(Registries.NOISE_SETTINGS, MoCreaturesRevived.id("wyvern_lair"));

    public static final ResourceKey<ConfiguredFeature<?, ?>> BIG_TREE = configured("wyvern_big_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> VINES = configured("wyvern_vines");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PORTAL = configured("wyvern_portal");
    public static final ResourceKey<ConfiguredFeature<?, ?>> TOWER = configured("wyvern_tower");
    public static final ResourceKey<ConfiguredFeature<?, ?>> TALL_GRASS = configured("wyvern_tall_grass");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BROWN_MUSHROOM = configured("wyvern_brown_mushroom");
    public static final ResourceKey<ConfiguredFeature<?, ?>> RED_MUSHROOM = configured("wyvern_red_mushroom");
    public static final ResourceKey<ConfiguredFeature<?, ?>> WATER_LAKE = configured("wyvern_water_lake");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LAVA_LAKE = configured("wyvern_lava_lake");

    public static final ResourceKey<PlacedFeature> BIG_TREE_PLACED = placed("wyvern_big_tree");
    public static final ResourceKey<PlacedFeature> VINES_PLACED = placed("wyvern_vines");
    public static final ResourceKey<PlacedFeature> PORTAL_PLACED = placed("wyvern_portal");
    public static final ResourceKey<PlacedFeature> TALL_GRASS_PLACED = placed("wyvern_tall_grass");
    public static final ResourceKey<PlacedFeature> BROWN_MUSHROOM_PLACED = placed("wyvern_brown_mushroom");
    public static final ResourceKey<PlacedFeature> RED_MUSHROOM_PLACED = placed("wyvern_red_mushroom");
    public static final ResourceKey<PlacedFeature> WATER_LAKE_PLACED = placed("wyvern_water_lake");
    public static final ResourceKey<PlacedFeature> LAVA_LAKE_PLACED = placed("wyvern_lava_lake");
    public static final ResourceKey<PlacedFeature> LAVA_LAKE_HIGH_PLACED = placed("wyvern_lava_lake_high");

    private MoCWorldgenKeys() {
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> configured(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, MoCreaturesRevived.id(name));
    }

    private static ResourceKey<PlacedFeature> placed(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, MoCreaturesRevived.id(name));
    }
}
