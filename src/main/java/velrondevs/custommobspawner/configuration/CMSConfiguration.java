package velrondevs.custommobspawner.configuration;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.ModConfigSpec;
import velrondevs.mocreaturesrevived.compat.MoCDimensionIntegration;
import velrondevs.custommobspawner.MoCSpawnDefaults;
import velrondevs.custommobspawner.entity.EntityData;
import velrondevs.custommobspawner.entity.SpawnOverride;
import velrondevs.custommobspawner.environment.EnvironmentSettings;
import velrondevs.custommobspawner.type.EntitySpawnType;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Config propia del CustomSpawner ({@code config/mocreaturesrevived-spawner.toml}).
 * En los valores por entidad, -1 / DEFAULT / lista vacía significan "usar el data map".
 */
public final class CMSConfiguration {

    public static final String FILE_NAME = "mocreaturesrevived-spawner.toml";

    /** Tri-estado con opción "usar data map". */
    public enum Toggle {
        DEFAULT, TRUE, FALSE
    }

    /** Sección de config de una entidad del mod. */
    public static final class EntityValues {
        public final ModConfigSpec.IntValue frequency;
        public final ModConfigSpec.IntValue minSpawn;
        public final ModConfigSpec.IntValue maxSpawn;
        public final ModConfigSpec.IntValue maxChunk;
        public final ModConfigSpec.EnumValue<Toggle> canSpawn;
        public final ModConfigSpec.EnumValue<EntitySpawnType> type;
        public final ModConfigSpec.ConfigValue<List<? extends String>> biomes;
        public final ModConfigSpec.IntValue minSpawnHeight;
        public final ModConfigSpec.IntValue maxSpawnHeight;
        public final ModConfigSpec.IntValue minLightLevel;
        public final ModConfigSpec.IntValue maxLightLevel;
        public final ModConfigSpec.EnumValue<Toggle> opaqueBlock;
        public final ModConfigSpec.ConfigValue<List<? extends String>> spawnBlockBlacklist;

        private EntityValues(ModConfigSpec.Builder builder, String name) {
            builder.push(name);
            this.frequency = builder.defineInRange("frequency", -1, -1, 10000);
            this.minSpawn = builder.defineInRange("minSpawn", -1, -1, 100);
            this.maxSpawn = builder.defineInRange("maxSpawn", -1, -1, 100);
            this.maxChunk = builder.defineInRange("maxChunk", -1, -1, 1000);
            this.canSpawn = builder.defineEnum("canSpawn", Toggle.DEFAULT);
            this.type = builder.comment("UNDEFINED = usar el data map.").defineEnum("type", EntitySpawnType.UNDEFINED);
            this.biomes = builder.defineListAllowEmpty("biomes", List.of(), () -> "", value -> value instanceof String);
            this.minSpawnHeight = builder.defineInRange("minSpawnHeight", EntityData.NO_HEIGHT, EntityData.NO_HEIGHT, 9999);
            this.maxSpawnHeight = builder.defineInRange("maxSpawnHeight", EntityData.NO_HEIGHT, EntityData.NO_HEIGHT, 9999);
            this.minLightLevel = builder.comment("-2 = usar el data map, -1 = sin límite.").defineInRange("minLightLevel", -2, -2, 15);
            this.maxLightLevel = builder.comment("-2 = usar el data map, -1 = sin límite.").defineInRange("maxLightLevel", -2, -2, 15);
            this.opaqueBlock = builder.comment("Exigir (TRUE) o prohibir (FALSE) bloque opaco debajo.").defineEnum("opaqueBlock", Toggle.DEFAULT);
            this.spawnBlockBlacklist = builder.comment("Bloques sobre los que no puede aparecer.")
                    .defineListAllowEmpty("spawnBlockBlacklist", List.of(), () -> "", value -> value instanceof String);
            builder.pop();
        }

        /** Valores definidos por el usuario en esta sección. */
        public SpawnOverride toOverride() {
            SpawnOverride result = new SpawnOverride();
            if (this.frequency.get() >= 0) result.frequency = this.frequency.get();
            if (this.minSpawn.get() >= 0) result.minSpawn = this.minSpawn.get();
            if (this.maxSpawn.get() >= 0) result.maxSpawn = this.maxSpawn.get();
            if (this.maxChunk.get() >= 0) result.maxChunk = this.maxChunk.get();
            if (this.canSpawn.get() != Toggle.DEFAULT) result.canSpawn = this.canSpawn.get() == Toggle.TRUE;
            if (this.type.get() != EntitySpawnType.UNDEFINED) result.type = this.type.get();
            if (!this.biomes.get().isEmpty()) result.biomes = SpawnOverride.parseBiomes(this.biomes.get());
            if (this.minSpawnHeight.get() != EntityData.NO_HEIGHT) result.minSpawnHeight = this.minSpawnHeight.get();
            if (this.maxSpawnHeight.get() != EntityData.NO_HEIGHT) result.maxSpawnHeight = this.maxSpawnHeight.get();
            if (this.minLightLevel.get() >= -1) result.minLightLevel = this.minLightLevel.get();
            if (this.maxLightLevel.get() >= -1) result.maxLightLevel = this.maxLightLevel.get();
            if (this.opaqueBlock.get() != Toggle.DEFAULT) result.opaqueBlock = this.opaqueBlock.get() == Toggle.TRUE;
            if (!this.spawnBlockBlacklist.get().isEmpty()) {
                result.spawnBlockBlacklist = SpawnOverride.parseIds(this.spawnBlockBlacklist.get());
            }
            return result;
        }
    }

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue DEBUG;
    public static final ModConfigSpec.BooleanValue USE_CUSTOM_SPAWNER;
    public static final ModConfigSpec.BooleanValue REPLACE_VANILLA_SPAWNER;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> OTHER_ENTITIES;

    private static final Map<String, EnvironmentSettings> ENVIRONMENTS = new LinkedHashMap<>();
    private static final Map<ResourceLocation, EntityValues> ENTITIES = new LinkedHashMap<>();

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("global-settings");
        DEBUG = builder.comment("Registro de depuración global.").define("debug", false);
        USE_CUSTOM_SPAWNER = builder.comment("true: las criaturas del mod las genera el CustomSpawner con sus propios límites.",
                        "false: se añaden a las listas de los biomas y las genera el spawner vanilla (requiere reiniciar el servidor).")
                .define("useCustomSpawner", true);
        REPLACE_VANILLA_SPAWNER = builder.comment("Con useCustomSpawner, el CustomSpawner genera también las criaturas vanilla y de otros mods",
                        "(categorías creature, ambient, water_creature y monster) y bloquea el spawner vanilla para ellas.")
                .define("replaceVanillaSpawner", false);
        builder.pop();

        for (String name : List.of(EnvironmentSettings.OVERWORLD, EnvironmentSettings.NETHER, EnvironmentSettings.END,
                EnvironmentSettings.WYVERN_LAIR, EnvironmentSettings.OTHER)) {
            ENVIRONMENTS.put(name, new EnvironmentSettings(builder, name));
        }

        MoCDimensionIntegration.define(builder);

        OTHER_ENTITIES = builder.comment("Cambios para entidades vanilla o de otros mods (en todos los entornos).",
                        "Formato: modid:entidad;frequency=8;min=1;max=3;maxchunk=4;canspawn=true;type=creature;biomes=#tag|bioma")
                .defineListAllowEmpty("otherEntities", List.of(), () -> "", value -> value instanceof String);

        builder.push("entities");
        for (MoCSpawnDefaults.Entry entry : MoCSpawnDefaults.entries()) {
            ENTITIES.put(entry.id(), new EntityValues(builder, entry.id().getPath()));
        }
        builder.pop();
        SPEC = builder.build();
    }

    private CMSConfiguration() {
    }

    public static EnvironmentSettings environment(String name) {
        return ENVIRONMENTS.get(name);
    }

    public static EnvironmentSettings environment(Level level) {
        return ENVIRONMENTS.get(EnvironmentSettings.nameOf(level.dimension()));
    }

    @Nullable
    public static EntityValues entity(ResourceLocation id) {
        return ENTITIES.get(id);
    }

    /** Guarda un cambio en la lista de overrides de un entorno (usado por los comandos). */
    public static void setEnvironmentOverride(EnvironmentSettings environment, ResourceLocation id, SpawnOverride change) {
        List<String> lines = new ArrayList<>();
        SpawnOverride merged = new SpawnOverride();
        for (String line : environment.entityOverrides.get()) {
            if (id.equals(SpawnOverride.entityId(line))) {
                merged.apply(SpawnOverride.parse(line));
            } else {
                lines.add(line);
            }
        }
        lines.add(merged.apply(change).format(id));
        environment.entityOverrides.set(lines);
        SPEC.save();
    }

    public static boolean isLoaded() {
        return SPEC.isLoaded();
    }
}
