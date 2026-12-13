package velrondevs.custommobspawner.environment;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.ModConfigSpec;
import velrondevs.custommobspawner.type.EntitySpawnType;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.config.MoCConfig;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Ajustes de un entorno (dimensión). Cada entorno tiene su sección en la config del spawner.
 */
public final class EnvironmentSettings {

    public static final String OVERWORLD = "overworld";
    public static final String NETHER = "nether";
    public static final String END = "end";
    public static final String WYVERN_LAIR = "wyvern_lair";
    public static final String OTHER = "other";

    /** Valor de luz de despawn que remite a la config general del mod. */
    private static final int MOD_VALUE = -2;

    /** Tri-estado de "debe verse el cielo". */
    public enum SeeSky {
        ANY, TRUE, FALSE
    }

    /** Ajustes de un tipo de aparición en este entorno. */
    public static final class TypeSettings {
        public final ModConfigSpec.IntValue spawnTickRate;
        public final ModConfigSpec.IntValue spawnCap;
        public final ModConfigSpec.IntValue mobSpawnRange;
        public final ModConfigSpec.IntValue minSpawnHeight;
        public final ModConfigSpec.IntValue maxSpawnHeight;
        public final ModConfigSpec.DoubleValue chunkGenSpawnChance;
        public final ModConfigSpec.EnumValue<SeeSky> shouldSeeSky;

        private TypeSettings(ModConfigSpec.Builder builder, EntitySpawnType type) {
            builder.push(type.getSerializedName());
            this.spawnTickRate = builder.comment("Cada cuántos ticks se intenta generar.")
                    .defineInRange("spawnTickRate", type.getDefaultSpawnTickRate(), 1, 72000);
            this.spawnCap = builder.comment("Límite de criaturas de este tipo (0 desactiva).")
                    .defineInRange("spawnCap", type.getDefaultSpawnCap(), 0, 10000);
            this.mobSpawnRange = builder.comment("Radio en chunks alrededor de cada jugador.")
                    .defineInRange("mobSpawnRange", 8, 1, 8);
            this.minSpawnHeight = builder.defineInRange("minSpawnHeight", type.getDefaultMinSpawnHeight(), -2032, 2031);
            this.maxSpawnHeight = builder.defineInRange("maxSpawnHeight", type.getDefaultMaxSpawnHeight(), -2032, 2031);
            this.chunkGenSpawnChance = builder.comment("Probabilidad de aparición al generar un chunk nuevo.")
                    .defineInRange("chunkGenSpawnChance", type.getDefaultChunkSpawnChance(), 0.0D, 0.95D);
            this.shouldSeeSky = builder.comment("Exigir o prohibir cielo visible (ANY = sin restricción).")
                    .defineEnum("shouldSeeSky", SeeSky.ANY);
            builder.pop();
        }
    }

    private final String name;
    public final ModConfigSpec.BooleanValue worldGenCreatureSpawning;
    public final ModConfigSpec.IntValue minDespawnLightLevel;
    public final ModConfigSpec.IntValue maxDespawnLightLevel;
    public final ModConfigSpec.BooleanValue killallUseLightLevel;
    public final ModConfigSpec.BooleanValue killallVillagers;
    public final ModConfigSpec.BooleanValue enforceMaxSpawnLimits;
    public final ModConfigSpec.BooleanValue forceDespawns;
    public final ModConfigSpec.BooleanValue debug;
    public final ModConfigSpec.ConfigValue<List<? extends String>> entityOverrides;
    public final ModConfigSpec.ConfigValue<List<? extends String>> netherFortressSpawns;
    public final ModConfigSpec.ConfigValue<List<? extends String>> witchHutSpawns;
    private final Map<EntitySpawnType, TypeSettings> types = new EnumMap<>(EntitySpawnType.class);

    /** Define la sección de este entorno en la config. */
    public EnvironmentSettings(ModConfigSpec.Builder builder, String name) {
        this.name = name;
        builder.push(name);
        this.worldGenCreatureSpawning = builder.comment("Permite apariciones al generar chunks nuevos.")
                .define("worldGenCreatureSpawning", true);
        this.minDespawnLightLevel = builder.comment("Luz de bloque mínima para permitir el despawn de animales de granja (-2 usa la config general del mod).")
                .defineInRange("minDespawnLightLevel", MOD_VALUE, MOD_VALUE, 15);
        this.maxDespawnLightLevel = builder.comment("Luz de bloque máxima para permitir el despawn de animales de granja (-1 sin control, -2 usa la config general del mod).")
                .defineInRange("maxDespawnLightLevel", MOD_VALUE, MOD_VALUE, 15);
        this.killallUseLightLevel = builder.comment("killall respeta a las criaturas pasivas en zonas fuera del rango de luz de despawn.")
                .define("killallUseLightLevel", false);
        this.killallVillagers = builder.comment("killall también mata aldeanos.").define("killAllVillagers", false);
        this.enforceMaxSpawnLimits = builder.comment("Bloquea toda aparición natural o de generador al alcanzar el límite del tipo.")
                .define("enforceMaxSpawnLimits", false);
        this.forceDespawns = builder.comment("Intenta hacer desaparecer todas las criaturas (incluidas las vanilla) para un mundo más dinámico.",
                        "No afecta a monstruos, aldeanos, criaturas domesticadas ni animales de granja en zonas iluminadas.")
                .define("forceDespawns", false);
        this.debug = builder.comment("Registro de depuración en logs/CustomSpawner.").define("debug", false);
        this.entityOverrides = builder.comment("Cambios por entidad solo en este entorno.",
                        "Formato: modid:entidad;frequency=8;min=1;max=3;maxchunk=4;canspawn=true;type=creature;biomes=#tag|bioma")
                .defineListAllowEmpty("entityOverrides", List.of(), () -> "", value -> value instanceof String);
        this.netherFortressSpawns = builder.comment("Apariciones extra en fortalezas del Nether: modid:entidad,peso,min,max")
                .defineListAllowEmpty("netherFortressSpawns", List.of(), () -> "", value -> value instanceof String);
        this.witchHutSpawns = builder.comment("Apariciones extra en cabañas de bruja: modid:entidad,peso,min,max")
                .defineListAllowEmpty("witchHutSpawns", List.of(), () -> "", value -> value instanceof String);
        for (EntitySpawnType type : EntitySpawnType.values()) {
            if (type != EntitySpawnType.UNDEFINED) {
                this.types.put(type, new TypeSettings(builder, type));
            }
        }
        builder.pop();
    }

    /** Luz mínima efectiva para el despawn. */
    public int minDespawnLight() {
        int value = this.minDespawnLightLevel.get();
        return value == MOD_VALUE ? MoCConfig.minDespawnLightLevel : value;
    }

    /** Luz máxima efectiva para el despawn. */
    public int maxDespawnLight() {
        int value = this.maxDespawnLightLevel.get();
        return value == MOD_VALUE ? MoCConfig.maxDespawnLightLevel : value;
    }

    /** Despawn forzado, activado aquí o en la config general del mod. */
    public boolean isForceDespawns() {
        return this.forceDespawns.get() || MoCConfig.forceDespawns;
    }

    /** killall también mata aldeanos, activado aquí o en la config general del mod. */
    public boolean isKillallVillagers() {
        return this.killallVillagers.get() || MoCConfig.killallVillagers;
    }

    public String name() {
        return this.name;
    }

    /** Ajustes del tipo; null para UNDEFINED. */
    public TypeSettings type(EntitySpawnType type) {
        return this.types.get(type);
    }

    public int getSpawnCap(EntitySpawnType type) {
        TypeSettings settings = this.types.get(type);
        return settings == null ? 0 : settings.spawnCap.get();
    }

    /** Nombre del entorno que corresponde a una dimensión. */
    public static String nameOf(ResourceKey<Level> dimension) {
        if (dimension == Level.OVERWORLD) {
            return OVERWORLD;
        }
        if (dimension == Level.NETHER) {
            return NETHER;
        }
        if (dimension == Level.END) {
            return END;
        }
        if (dimension.identifier().getNamespace().equals(MoCreaturesRevived.MOD_ID) && dimension.identifier().getPath().contains("wyvern")) {
            return WYVERN_LAIR;
        }
        return OTHER;
    }
}
