package velrondevs.custommobspawner;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.util.random.Weighted;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import velrondevs.custommobspawner.configuration.CMSConfiguration;
import velrondevs.custommobspawner.entity.EntityData;
import velrondevs.custommobspawner.entity.SpawnOverride;
import velrondevs.custommobspawner.environment.EnvironmentSettings;
import velrondevs.custommobspawner.type.EntitySpawnType;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.datamap.MoCSpawnData;
import velrondevs.mocreaturesrevived.registry.MoCDataMaps;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Resuelve los datos efectivos de aparición: data map, config general del mod, sección de la entidad, lista global y
 * overrides del entorno, en ese orden. Seguro entre hilos (la generación de chunks lo consulta).
 */
public final class MoCSpawnSettings {

    private record Key(String environment, EntityType<?> type, ModValues mod) {
    }

    /** Ajustes por criatura de la config general del mod; -1 conserva el valor del data map. */
    private record ModValues(boolean canSpawn, int frequency, int minSpawn, int maxSpawn, int maxChunk) {
    }

    private static final ModValues NO_MOD_VALUES = new ModValues(true, -1, -1, -1, -1);

    private record SpawnerKey(EntityType<?> type, int weight, int min, int max) {
    }

    private static final Map<Key, Optional<EntityData>> CACHE = new ConcurrentHashMap<>();
    // Vanilla compara las entradas por identidad, por eso se reutilizan las mismas instancias.
    private static final Map<SpawnerKey, Weighted<MobSpawnSettings.SpawnerData>> SPAWNERS = new ConcurrentHashMap<>();

    private MoCSpawnSettings() {
    }

    /** Vacía la caché (cambio de config o de data maps). */
    public static void invalidate() {
        CACHE.clear();
    }

    public static boolean isMoC(EntityType<?> type) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(type).getNamespace().equals(MoCreaturesRevived.MOD_ID);
    }

    /** Datos efectivos en un entorno, o null si el spawner no tiene nada que decir sobre la entidad. */
    @Nullable
    public static EntityData get(String environment, EntityType<?> type) {
        if (!CMSConfiguration.isLoaded()) {
            return null;
        }
        return CACHE.computeIfAbsent(new Key(environment, type, modValues(type)),
                        key -> Optional.ofNullable(resolve(key.environment(), key.type(), key.mod())))
                .orElse(null);
    }

    /** Datos sin overrides de entorno (los que usan {@link MoCEntityData} y los comandos /moc). */
    @Nullable
    public static EntityData getGlobal(EntityType<?> type) {
        return get("", type);
    }

    @Nullable
    private static EntityData resolve(String environment, EntityType<?> type, ModValues mod) {
        Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
        MoCSpawnData base = BuiltInRegistries.ENTITY_TYPE.getResourceKey(type)
                .map(key -> BuiltInRegistries.ENTITY_TYPE.getData(MoCDataMaps.SPAWN, key))
                .orElse(null);

        SpawnOverride override = new SpawnOverride();
        applyModValues(override, mod);
        CMSConfiguration.EntityValues values = CMSConfiguration.entity(id);
        if (values != null) {
            override.apply(values.toOverride());
        }
        applyLines(override, CMSConfiguration.OTHER_ENTITIES.get(), id);
        EnvironmentSettings settings = CMSConfiguration.environment(environment);
        if (settings != null) {
            applyLines(override, settings.entityOverrides.get(), id);
        }
        if (base == null && override.isEmpty()) {
            return null;
        }

        EntitySpawnType spawnType = override.type != null ? override.type
                : base != null ? base.type() : EntitySpawnType.byMobCategory(type.getCategory());
        int frequency = base != null ? base.weight() : -1;
        int min = base != null ? base.minCount() : -1;
        int max = base != null ? base.maxCount() : -1;
        List<ExtraCodecs.TagOrElementLocation> biomes = base != null ? base.biomes() : List.of();
        boolean everywhere = false;

        if (EnvironmentSettings.WYVERN_LAIR.equals(environment) && base != null && isMoC(type)) {
            biomes = List.of();
            if (base.wyvernLair().isPresent()) {
                MoCSpawnData.Weights weights = base.wyvernLair().get();
                frequency = weights.weight();
                min = weights.minCount();
                max = weights.maxCount();
                everywhere = true;
            }
        }
        if (override.biomes != null) {
            biomes = override.biomes;
            everywhere = false;
        }

        return new EntityData(spawnType,
                override.frequency != null ? override.frequency : frequency,
                override.minSpawn != null ? override.minSpawn : min,
                override.maxSpawn != null ? override.maxSpawn : max,
                override.maxChunk != null ? override.maxChunk : base != null ? base.maxChunk() : -1,
                override.canSpawn != null ? override.canSpawn : base == null || base.canSpawn(),
                biomes,
                everywhere,
                override.minSpawnHeight != null ? override.minSpawnHeight : EntityData.NO_HEIGHT,
                override.maxSpawnHeight != null ? override.maxSpawnHeight : EntityData.NO_HEIGHT,
                override.minLightLevel != null ? override.minLightLevel : base != null ? base.minLight() : -1,
                override.maxLightLevel != null ? override.maxLightLevel : base != null ? base.maxLight() : -1,
                override.opaqueBlock,
                override.spawnBlockBlacklist != null ? override.spawnBlockBlacklist : List.of());
    }

    /** Se consultan en cada llamada porque los comandos /moc las cambian sin lanzar evento de config. */
    private static ModValues modValues(EntityType<?> type) {
        if (!MoCConfig.SPEC.isLoaded() || !isMoC(type)) {
            return NO_MOD_VALUES;
        }
        MoCConfig.EntitySettings settings = MoCConfig.getEntitySettings(BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath());
        if (settings == null) {
            return NO_MOD_VALUES;
        }
        return new ModValues(settings.canSpawn().get(), settings.frequency().get(), settings.minSpawn().get(),
                settings.maxSpawn().get(), settings.maxInChunk().get());
    }

    private static void applyModValues(SpawnOverride target, ModValues mod) {
        if (!mod.canSpawn()) {
            target.canSpawn = false;
        }
        if (mod.frequency() >= 0) {
            target.frequency = mod.frequency();
        }
        if (mod.minSpawn() >= 0) {
            target.minSpawn = mod.minSpawn();
        }
        if (mod.maxSpawn() >= 0) {
            target.maxSpawn = mod.maxSpawn();
        }
        if (mod.maxChunk() >= 0) {
            target.maxChunk = mod.maxChunk();
        }
    }

    private static void applyLines(SpawnOverride target, List<? extends String> lines, Identifier id) {
        for (String line : lines) {
            if (id.equals(SpawnOverride.entityId(line))) {
                target.apply(SpawnOverride.parse(line));
            }
        }
    }

    /** Activada y con límite de tipo mayor que 0 en el entorno. */
    public static boolean isEnabled(String environment, EntityData data) {
        EnvironmentSettings settings = CMSConfiguration.environment(environment);
        return data.isEnabled() && (settings == null || settings.getSpawnCap(data.type()) > 0);
    }

    public static Weighted<MobSpawnSettings.SpawnerData> spawner(EntityType<?> type, int weight, int min, int max) {
        int safeMin = Math.max(1, min);
        return SPAWNERS.computeIfAbsent(new SpawnerKey(type, Math.max(0, weight), safeMin, Math.max(safeMin, max)),
                key -> new Weighted<>(new MobSpawnSettings.SpawnerData(key.type(), count(key.min(), key.max())), key.weight()));
    }

    private static IntProvider count(int min, int max) {
        return min == max ? new ConstantInt(min) : new UniformInt(min, max);
    }

    /** Entrada propia a partir de los datos. */
    public static Weighted<MobSpawnSettings.SpawnerData> spawner(EntityType<?> type, EntityData data) {
        return spawner(type, data.frequency() < 0 ? 8 : data.frequency(), data.minSpawn(), data.maxSpawn());
    }

    /** Ajusta una entrada existente de una lista de bioma; devuelve la misma si no cambia nada. */
    public static Weighted<MobSpawnSettings.SpawnerData> adjust(Weighted<MobSpawnSettings.SpawnerData> entry, EntityData data) {
        int weight = data.frequency() < 0 ? entry.weight() : data.frequency();
        IntProvider current = entry.value().count();
        int min = data.minSpawn() < 0 ? current.minInclusive() : data.minSpawn();
        int max = data.maxSpawn() < 0 ? current.maxInclusive() : data.maxSpawn();
        if (weight == entry.weight() && min == current.minInclusive() && max == current.maxInclusive()) {
            return entry;
        }
        return spawner(entry.value().type(), weight, min, max);
    }

    /** Entorno aproximado de un bioma (para el BiomeModifier, que no conoce la dimensión). */
    public static String environmentOfBiome(Holder<Biome> biome) {
        if (biome.is(MoCreaturesRevived.WYVERN_LAIR_BIOME)) {
            return EnvironmentSettings.WYVERN_LAIR;
        }
        if (biome.is(BiomeTags.IS_NETHER)) {
            return EnvironmentSettings.NETHER;
        }
        if (biome.is(BiomeTags.IS_END)) {
            return EnvironmentSettings.END;
        }
        return EnvironmentSettings.OVERWORLD;
    }
}
