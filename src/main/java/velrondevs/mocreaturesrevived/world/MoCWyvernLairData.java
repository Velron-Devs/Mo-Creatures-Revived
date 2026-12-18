package velrondevs.mocreaturesrevived.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.ARGB;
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
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunctions;
import net.minecraft.world.level.levelgen.material.MaterialRules;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.LakeFeature;
import net.minecraft.world.level.levelgen.feature.SimpleBlockFeature;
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
import net.minecraft.world.level.levelgen.placement.OffsetPlacement;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.registry.MoCBlocks;
import velrondevs.mocreaturesrevived.world.feature.MoCBigTreeFeature;
import velrondevs.mocreaturesrevived.world.feature.MoCPortalFeature;
import velrondevs.mocreaturesrevived.world.feature.MoCTowerFeature;
import velrondevs.mocreaturesrevived.world.feature.MoCVinesFeature;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Definiciones de la Wyvern Lair (dimensión, ruido, bioma y decoración). Solo las usa el
 * datagen para escribir los JSON.
 */
public final class MoCWyvernLairData {

    /** Funciones de densidad del End de vanilla: el original era una copia de su generador. */
    private static final ResourceKey<DensityFunction> END_ISLANDS = endFunction("end/islands");
    private static final ResourceKey<DensityFunction> END_SLOPED_CHEESE = endFunction("end/sloped_cheese");

    private MoCWyvernLairData() {
    }

    private static ResourceKey<DensityFunction> endFunction(String path) {
        return ResourceKey.create(Registries.DENSITY_FUNCTION, Identifier.withDefaultNamespace(path));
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
                        .set(EnvironmentAttributes.AMBIENT_LIGHT_COLOR, ARGB.vector3fFromRGB24(0x0A0A0A))
                        .set(EnvironmentAttributes.CLOUD_COLOR, ARGB.vector4fFromARGB32(ARGB.white(0.8F)))
                        .set(EnvironmentAttributes.CLOUD_HEIGHT, 76.0F)
                        .set(EnvironmentAttributes.BACKGROUND_MUSIC, BackgroundMusic.OVERWORLD)
                        .set(EnvironmentAttributes.BED_RULE, BedRule.DESTROY_ON_USE)
                        .set(EnvironmentAttributes.STRAW_BED_RULE, BedRule.DESTROY_ON_USE)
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
        HolderGetter<DensityFunction> functions = context.lookup(Registries.DENSITY_FUNCTION);
        DensityFunction islands = new DensityFunctions.HolderHolder(functions.getOrThrow(END_ISLANDS));
        DensityFunction slopedCheese = new DensityFunctions.HolderHolder(functions.getOrThrow(END_SLOPED_CHEESE));
        DensityFunction blended = DensityFunctions.blendDensity(slide(slopedCheese));
        DensityFunction terrain = DensityFunctions.interpolated(
                DensityFunctions.mul(blended, DensityFunctions.constant(0.64F)), 8, 4).squeeze();
        DensityFunction finalDensity = DensityFunctions.add(terrain, DensityFunctions.beardifier());
        DensityFunction zero = DensityFunctions.zero();
        NoiseRouter router = new NoiseRouter(zero, zero, zero, islands, zero, zero, zero, finalDensity);
        MaterialRule surface = MaterialRules.sequence(
                MaterialRules.ifTrue(MaterialRules.stoneDepthCheck(0, false, CaveSurface.FLOOR),
                        state(MoCBlocks.mocGrass.get())),
                MaterialRules.ifTrue(MaterialRules.stoneDepthCheck(5, false, CaveSurface.FLOOR),
                        state(MoCBlocks.mocDirt.get())));
        context.register(MoCWorldgenKeys.NOISE_SETTINGS, new NoiseGeneratorSettings(
                NoiseSettings.create(0, 128),
                MoCBlocks.mocStone.get().defaultBlockState(),
                Blocks.AIR.defaultBlockState(),
                router, Holder.direct(surface), List.of(), 0, true, Optional.empty(), true,
                NoiseGeneratorSettings.DebugFunctions.EMPTY));
    }

    private static MaterialRule state(Block block) {
        return MaterialRules.state(block.defaultBlockState());
    }

    /** Recorte superior e inferior del End (NoiseRouterData.slideEndLike). */
    private static DensityFunction slide(DensityFunction input) {
        DensityFunction top = DensityFunctions.yClampedGradient(56, 312, 1.0F, 0.0F);
        DensityFunction upper = DensityFunctions.lerp(top, -23.4375F, input);
        DensityFunction bottom = DensityFunctions.yClampedGradient(4, 32, 0.0F, 1.0F);
        return DensityFunctions.lerp(bottom, -0.234375F, upper);
    }

    public static void configuredFeatures(BootstrapContext<Feature> context) {
        context.register(MoCWorldgenKeys.BIG_TREE, new MoCBigTreeFeature());
        context.register(MoCWorldgenKeys.VINES, new MoCVinesFeature());
        context.register(MoCWorldgenKeys.PORTAL, new MoCPortalFeature());
        context.register(MoCWorldgenKeys.TOWER, new MoCTowerFeature());
        context.register(MoCWorldgenKeys.TALL_GRASS, simple(MoCBlocks.mocTallGrass.get()));
        context.register(MoCWorldgenKeys.BROWN_MUSHROOM, simple(Blocks.BROWN_MUSHROOM));
        context.register(MoCWorldgenKeys.RED_MUSHROOM, simple(Blocks.RED_MUSHROOM));
        context.register(MoCWorldgenKeys.WATER_LAKE, lake(Blocks.WATER));
        context.register(MoCWorldgenKeys.LAVA_LAKE, lake(Blocks.LAVA));
    }

    private static Feature simple(Block block) {
        return new SimpleBlockFeature(BlockStateProvider.of(block));
    }

    @SuppressWarnings("deprecation")
    private static Feature lake(Block fluid) {
        return new LakeFeature(
                BlockStateProvider.holderOf(fluid), BlockStateProvider.holderOf(Blocks.AIR), BlockPredicate.alwaysTrue(),
                BlockPredicate.not(BlockPredicate.matchesTag(BlockTags.FEATURES_CANNOT_REPLACE)),
                BlockPredicate.not(BlockPredicate.matchesTag(BlockTags.LAVA_POOL_STONE_CANNOT_REPLACE)));
    }

    public static void placedFeatures(BootstrapContext<PlacedFeature> context) {
        HolderGetter<Feature> features = context.lookup(Registries.FEATURE);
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
                RarityFilter.onAverageOnceEvery(2), spread, offset(-8, 0, -8),
                HeightRangePlacement.uniform(bottom, VerticalAnchor.absolute(127)), downToSolid(), biome);
        register(context, features, MoCWorldgenKeys.LAVA_LAKE_PLACED, MoCWorldgenKeys.LAVA_LAKE,
                RarityFilter.onAverageOnceEvery(8), spread,
                HeightRangePlacement.of(BiasedToBottomHeight.of(bottom, VerticalAnchor.absolute(62), 8)), downToSolid(), biome);
        register(context, features, MoCWorldgenKeys.LAVA_LAKE_HIGH_PLACED, MoCWorldgenKeys.LAVA_LAKE,
                RarityFilter.onAverageOnceEvery(80), spread,
                HeightRangePlacement.uniform(VerticalAnchor.absolute(63), VerticalAnchor.absolute(127)), downToSolid(), biome);
    }

    /** Desplazamiento fijo ("minecraft:offset", el antiguo "random_offset" de antes de 26.x), creado desde su codec. */
    private static PlacementModifier offset(int x, int y, int z) {
        JsonObject json = new JsonObject();
        json.addProperty("type", "minecraft:offset");
        json.addProperty("x", x);
        json.addProperty("y", y);
        json.addProperty("z", z);
        return PlacementModifier.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow();
    }

    /** Las antiguas "random_patch": varios intentos alrededor del punto elegido, solo en aire. */
    private static PlacementModifier[] patch(int tries, PlacementModifier... before) {
        List<PlacementModifier> modifiers = new ArrayList<>(List.of(before));
        modifiers.add(CountPlacement.of(tries));
        modifiers.add(OffsetPlacement.ofTriangle(7, 3));
        modifiers.add(BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE));
        return modifiers.toArray(PlacementModifier[]::new);
    }

    private static PlacementModifier downToSolid() {
        return EnvironmentScanPlacement.scanningFor(Direction.DOWN,
                BlockPredicate.allOf(BlockPredicate.not(BlockPredicate.ONLY_IN_AIR_PREDICATE),
                        BlockPredicate.insideWorld(BlockPos.ZERO)), 32);
    }

    private static void register(BootstrapContext<PlacedFeature> context, HolderGetter<Feature> features,
                                 ResourceKey<PlacedFeature> key,
                                 ResourceKey<Feature> feature,
                                 PlacementModifier... modifiers) {
        context.register(key, new PlacedFeature(features.getOrThrow(feature), List.of(modifiers)));
    }

    public static void biome(BootstrapContext<Biome> context) {
        BiomeGenerationSettings.Builder generation = new BiomeGenerationSettings.Builder(
                context.lookup(Registries.PLACED_FEATURE), context.lookup(Registries.CARVER));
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
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.vector3fFromRGB24(0x000F0B))
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.vector3fFromRGB24(0))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.vector3fFromRGB24(329011))
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(4159204)
                        .build())
                .generationSettings(generation.build())
                .build());
    }
}
