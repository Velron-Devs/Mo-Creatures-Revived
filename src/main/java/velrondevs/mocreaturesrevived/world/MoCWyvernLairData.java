package velrondevs.mocreaturesrevived.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.ARGB;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.attribute.BackgroundMusic;
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseRouter;
import net.minecraft.world.level.levelgen.NoiseSettings;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.LakeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.heightproviders.BiasedToBottomHeight;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CaveSurface;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.EnvironmentScanPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.HeightmapPlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RandomOffsetPlacement;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.world.level.levelgen.synth.BlendedNoise;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.registry.MoCBlocks;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Definiciones de la Wyvern Lair (dimensión, ruido, bioma y decoración). Solo las usa el
 * datagen para escribir los JSON.
 */
public final class MoCWyvernLairData {

    private MoCWyvernLairData() {
    }

    /**
     * Lo que en 1.21.1 hacían los efectos de dimensión del cliente (sin cielo, nubes a altura 76 y
     * niebla densa) va ahora en los atributos del propio tipo de dimensión.
     */
    public static void dimensionType(BootstrapContext<DimensionType> context) {
        context.register(MoCWorldgenKeys.DIMENSION_TYPE, new DimensionType(
                false, false, false, false, 1.0D, 0, 256, 256,
                context.lookup(Registries.BLOCK).getOrThrow(BlockTags.INFINIBURN_OVERWORLD), 0.0F,
                new DimensionType.MonsterSettings(UniformInt.of(0, 7), 0),
                DimensionType.Skybox.NONE, CardinalLighting.Type.DEFAULT,
                EnvironmentAttributeMap.builder()
                        .set(EnvironmentAttributes.FOG_START_DISTANCE, 10.0F)
                        .set(EnvironmentAttributes.FOG_END_DISTANCE, 96.0F)
                        .set(EnvironmentAttributes.AMBIENT_LIGHT_COLOR, ARGB.opaque(0x0A0A0A))
                        .set(EnvironmentAttributes.CLOUD_COLOR, ARGB.white(0.8F))
                        .set(EnvironmentAttributes.CLOUD_HEIGHT, 76.0F)
                        .set(EnvironmentAttributes.BACKGROUND_MUSIC, BackgroundMusic.OVERWORLD)
                        .set(EnvironmentAttributes.BED_RULE, BedRule.EXPLODES)
                        .set(EnvironmentAttributes.RESPAWN_ANCHOR_WORKS, false)
                        .set(EnvironmentAttributes.CAN_START_RAID, false)
                        .build(),
                HolderSet.direct(), Optional.empty()));
    }

    public static void levelStem(BootstrapContext<LevelStem> context) {
        Holder<DimensionType> type = context.lookup(Registries.DIMENSION_TYPE).getOrThrow(MoCWorldgenKeys.DIMENSION_TYPE);
        Holder<Biome> biome = context.lookup(Registries.BIOME).getOrThrow(MoCreaturesRevived.WYVERN_LAIR_BIOME);
        Holder<NoiseGeneratorSettings> noise =
                context.lookup(Registries.NOISE_SETTINGS).getOrThrow(MoCWorldgenKeys.NOISE_SETTINGS);
        context.register(MoCWorldgenKeys.LEVEL_STEM,
                new LevelStem(type, new NoiseBasedChunkGenerator(new FixedBiomeSource(biome), noise)));
    }

    /** El mismo relieve que el End: el original era una copia de su generador. */
    public static void noiseSettings(BootstrapContext<NoiseGeneratorSettings> context) {
        DensityFunction islands = DensityFunctions.cache2d(DensityFunctions.endIslands(0L));
        DensityFunction slopedCheese = DensityFunctions.add(DensityFunctions.endIslands(0L),
                BlendedNoise.createUnseeded(0.25D, 0.25D, 80.0D, 160.0D, 4.0D));
        DensityFunction blended = DensityFunctions.blendDensity(slide(slopedCheese));
        DensityFunction finalDensity = DensityFunctions.mul(DensityFunctions.interpolated(blended),
                DensityFunctions.constant(0.64D)).squeeze();
        DensityFunction zero = DensityFunctions.zero();
        NoiseRouter router = new NoiseRouter(zero, zero, zero, zero, zero, zero, zero, islands, zero, zero,
                zero, finalDensity, zero, zero, zero);
        SurfaceRules.RuleSource surface = SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, state(MoCBlocks.mocGrass.get())),
                SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(5, false, CaveSurface.FLOOR),
                        state(MoCBlocks.mocDirt.get())));
        context.register(MoCWorldgenKeys.NOISE_SETTINGS, new NoiseGeneratorSettings(
                NoiseSettings.create(0, 128, 2, 1),
                MoCBlocks.mocStone.get().defaultBlockState(),
                Blocks.AIR.defaultBlockState(),
                router, surface, List.of(), 0, true, false, false, true));
    }

    private static SurfaceRules.RuleSource state(Block block) {
        return SurfaceRules.state(block.defaultBlockState());
    }

    /** Recorte superior e inferior del End (NoiseRouterData.slideEndLike). */
    private static DensityFunction slide(DensityFunction input) {
        DensityFunction top = DensityFunctions.yClampedGradient(56, 312, 1.0D, 0.0D);
        DensityFunction upper = DensityFunctions.lerp(top, -23.4375D, input);
        DensityFunction bottom = DensityFunctions.yClampedGradient(4, 32, 0.0D, 1.0D);
        return DensityFunctions.lerp(bottom, -0.234375D, upper);
    }

    public static void configuredFeatures(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        NoneFeatureConfiguration none = NoneFeatureConfiguration.INSTANCE;
        context.register(MoCWorldgenKeys.BIG_TREE, new ConfiguredFeature<>(MoCFeatures.BIG_TREE.get(), none));
        context.register(MoCWorldgenKeys.VINES, new ConfiguredFeature<>(MoCFeatures.VINES.get(), none));
        context.register(MoCWorldgenKeys.PORTAL, new ConfiguredFeature<>(MoCFeatures.PORTAL.get(), none));
        context.register(MoCWorldgenKeys.TOWER, new ConfiguredFeature<>(MoCFeatures.TOWER.get(), none));
        context.register(MoCWorldgenKeys.TALL_GRASS, simple(MoCBlocks.mocTallGrass.get()));
        context.register(MoCWorldgenKeys.BROWN_MUSHROOM, simple(Blocks.BROWN_MUSHROOM));
        context.register(MoCWorldgenKeys.RED_MUSHROOM, simple(Blocks.RED_MUSHROOM));
        context.register(MoCWorldgenKeys.WATER_LAKE, lake(Blocks.WATER));
        context.register(MoCWorldgenKeys.LAVA_LAKE, lake(Blocks.LAVA));
    }

    private static ConfiguredFeature<?, ?> simple(Block block) {
        return new ConfiguredFeature<>(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(block)));
    }

    @SuppressWarnings("deprecation")
    private static ConfiguredFeature<?, ?> lake(Block fluid) {
        return new ConfiguredFeature<>(Feature.LAKE, new LakeFeature.Configuration(
                BlockStateProvider.simple(fluid), BlockStateProvider.simple(Blocks.AIR), BlockPredicate.alwaysTrue(),
                BlockPredicate.not(BlockPredicate.matchesTag(BlockTags.FEATURES_CANNOT_REPLACE)),
                BlockPredicate.not(BlockPredicate.matchesTag(BlockTags.LAVA_POOL_STONE_CANNOT_REPLACE))));
    }

    public static void placedFeatures(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> features = context.lookup(Registries.CONFIGURED_FEATURE);
        PlacementModifier surface = HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG);
        PlacementModifier spread = InSquarePlacement.spread();
        PlacementModifier biome = BiomeFilter.biome();
        VerticalAnchor bottom = VerticalAnchor.bottom();

        register(context, features, MoCWorldgenKeys.BIG_TREE_PLACED, MoCWorldgenKeys.BIG_TREE,
                PlacementUtils.countExtra(4, 0.1F, 1), RarityFilter.onAverageOnceEvery(10), spread, surface, biome);
        register(context, features, MoCWorldgenKeys.VINES_PLACED, MoCWorldgenKeys.VINES,
                CountPlacement.of(50), spread, biome);
        register(context, features, MoCWorldgenKeys.PORTAL_PLACED, MoCWorldgenKeys.PORTAL, biome);
        register(context, features, MoCWorldgenKeys.TALL_GRASS_PLACED, MoCWorldgenKeys.TALL_GRASS,
                patch(128, spread, surface, biome));
        register(context, features, MoCWorldgenKeys.BROWN_MUSHROOM_PLACED, MoCWorldgenKeys.BROWN_MUSHROOM,
                patch(64, CountPlacement.of(5), spread, surface, biome));
        register(context, features, MoCWorldgenKeys.RED_MUSHROOM_PLACED, MoCWorldgenKeys.RED_MUSHROOM,
                patch(64, CountPlacement.of(2), spread, surface, biome));
        // El lago ocupa 16x16 desde el origen: sin el -8 sus consultas de bioma llegan a 2 chunks y WorldGenRegion falla.
        register(context, features, MoCWorldgenKeys.WATER_LAKE_PLACED, MoCWorldgenKeys.WATER_LAKE,
                RarityFilter.onAverageOnceEvery(2), spread, RandomOffsetPlacement.of(ConstantInt.of(-8), ConstantInt.of(0)),
                HeightRangePlacement.uniform(bottom, VerticalAnchor.absolute(127)), downToSolid(), biome);
        register(context, features, MoCWorldgenKeys.LAVA_LAKE_PLACED, MoCWorldgenKeys.LAVA_LAKE,
                RarityFilter.onAverageOnceEvery(8), spread,
                HeightRangePlacement.of(BiasedToBottomHeight.of(bottom, VerticalAnchor.absolute(62), 8)), downToSolid(), biome);
        register(context, features, MoCWorldgenKeys.LAVA_LAKE_HIGH_PLACED, MoCWorldgenKeys.LAVA_LAKE,
                RarityFilter.onAverageOnceEvery(80), spread,
                HeightRangePlacement.uniform(VerticalAnchor.absolute(63), VerticalAnchor.absolute(127)), downToSolid(), biome);
    }

    /** Las antiguas "random_patch": varios intentos alrededor del punto elegido, solo en aire. */
    private static PlacementModifier[] patch(int tries, PlacementModifier... before) {
        List<PlacementModifier> modifiers = new ArrayList<>(List.of(before));
        modifiers.add(CountPlacement.of(tries));
        modifiers.add(RandomOffsetPlacement.ofTriangle(7, 3));
        modifiers.add(BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE));
        return modifiers.toArray(PlacementModifier[]::new);
    }

    private static PlacementModifier downToSolid() {
        return EnvironmentScanPlacement.scanningFor(Direction.DOWN,
                BlockPredicate.allOf(BlockPredicate.not(BlockPredicate.ONLY_IN_AIR_PREDICATE),
                        BlockPredicate.insideWorld(BlockPos.ZERO)), 32);
    }

    private static void register(BootstrapContext<PlacedFeature> context, HolderGetter<ConfiguredFeature<?, ?>> features,
                                 ResourceKey<PlacedFeature> key,
                                 ResourceKey<ConfiguredFeature<?, ?>> feature,
                                 PlacementModifier... modifiers) {
        context.register(key, new PlacedFeature(features.getOrThrow(feature), List.of(modifiers)));
    }

    public static void biome(BootstrapContext<Biome> context) {
        BiomeGenerationSettings.Builder generation = new BiomeGenerationSettings.Builder(
                context.lookup(Registries.PLACED_FEATURE), context.lookup(Registries.CONFIGURED_CARVER));
        generation.addFeature(GenerationStep.Decoration.LAKES, MoCWorldgenKeys.WATER_LAKE_PLACED);
        generation.addFeature(GenerationStep.Decoration.LAKES, MoCWorldgenKeys.LAVA_LAKE_PLACED);
        generation.addFeature(GenerationStep.Decoration.LAKES, MoCWorldgenKeys.LAVA_LAKE_HIGH_PLACED);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, MoCWorldgenKeys.BIG_TREE_PLACED);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, MoCWorldgenKeys.TALL_GRASS_PLACED);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, MoCWorldgenKeys.BROWN_MUSHROOM_PLACED);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, MoCWorldgenKeys.RED_MUSHROOM_PLACED);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, MoCWorldgenKeys.VINES_PLACED);
        generation.addFeature(GenerationStep.Decoration.TOP_LAYER_MODIFICATION, MoCWorldgenKeys.PORTAL_PLACED);
        context.register(MoCreaturesRevived.WYVERN_LAIR_BIOME, new Biome.BiomeBuilder()
                .hasPrecipitation(false)
                .temperature(0.5F)
                .downfall(0.5F)
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(0x000F0B))
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(0))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(329011))
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(4159204)
                        .build())
                .mobSpawnSettings(new MobSpawnSettings.Builder().build())
                .generationSettings(generation.build())
                .build());
    }
}
