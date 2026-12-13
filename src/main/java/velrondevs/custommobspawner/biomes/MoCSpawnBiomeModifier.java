package velrondevs.custommobspawner.biomes;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import velrondevs.custommobspawner.MoCSpawnSettings;
import velrondevs.custommobspawner.configuration.CMSConfiguration;
import velrondevs.custommobspawner.entity.EntityData;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

/**
 * Solo cuando {@code useCustomSpawner = false}: añade a las listas de los biomas las entidades que
 * definen sus propios biomas en el data map o la config, para que las genere el spawner vanilla.
 */
public record MoCSpawnBiomeModifier() implements BiomeModifier {

    public static final DeferredRegister<MapCodec<? extends BiomeModifier>> SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, MoCreaturesRevived.MOD_ID);

    public static final DeferredHolder<MapCodec<? extends BiomeModifier>, MapCodec<MoCSpawnBiomeModifier>> SERIALIZER =
            SERIALIZERS.register("moc_spawns", () -> MapCodec.unit(MoCSpawnBiomeModifier::new));

    /** Clave del JSON {@code data/mocreaturesrevived/neoforge/biome_modifier/moc_spawns.json}. */
    public static final ResourceKey<BiomeModifier> KEY = ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS,
            Identifier.fromNamespaceAndPath(MoCreaturesRevived.MOD_ID, "moc_spawns"));

    /** Para el datagen: {@code new RegistrySetBuilder().add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, MoCSpawnBiomeModifier::bootstrap)}. */
    public static void bootstrap(BootstrapContext<BiomeModifier> context) {
        context.register(KEY, new MoCSpawnBiomeModifier());
    }

    @Override
    public void modify(RegistryAccess registries, Holder<Biome> biome, Phase phase,
                       ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase != Phase.ADD || !CMSConfiguration.isLoaded() || CMSConfiguration.USE_CUSTOM_SPAWNER.get()) {
            return;
        }
        String environment = MoCSpawnSettings.environmentOfBiome(biome);
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            EntityData data = MoCSpawnSettings.get(environment, type);
            if (data == null || !data.hasOwnBiomes() || !data.matchesBiome(biome) || !MoCSpawnSettings.isEnabled(environment, data)) {
                continue;
            }
            MobCategory category = data.type().getMobCategory();
            if (category != null) {
                Weighted<MobSpawnSettings.SpawnerData> spawner = MoCSpawnSettings.spawner(type, data);
                builder.getMobSpawnSettings().addAllSpawns(category, WeightedList.<MobSpawnSettings.SpawnerData>of(spawner));
            }
        }
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return SERIALIZER.get();
    }
}
