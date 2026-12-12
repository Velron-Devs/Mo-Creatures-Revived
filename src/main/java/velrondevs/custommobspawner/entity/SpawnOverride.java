package velrondevs.custommobspawner.entity;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import velrondevs.custommobspawner.type.EntitySpawnType;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Cambios parciales de config sobre los datos de una entidad (null = sin cambio).
 * Formato de texto: {@code mocreaturesrevived:blackbear;frequency=8;min=1;max=3;maxchunk=4;canspawn=true;
 * type=creature;biomes=#tag|bioma;minheight=0;maxheight=100;minlight=8;maxlight=15;opaque=true;blacklist=bloque|bloque}.
 */
public final class SpawnOverride {

    public Integer frequency;
    public Integer minSpawn;
    public Integer maxSpawn;
    public Integer maxChunk;
    public Boolean canSpawn;
    public EntitySpawnType type;
    public List<ExtraCodecs.TagOrElementLocation> biomes;
    public Integer minSpawnHeight;
    public Integer maxSpawnHeight;
    public Integer minLightLevel;
    public Integer maxLightLevel;
    public Boolean opaqueBlock;
    public List<ResourceLocation> spawnBlockBlacklist;

    public boolean isEmpty() {
        return this.frequency == null && this.minSpawn == null && this.maxSpawn == null && this.maxChunk == null
                && this.canSpawn == null && this.type == null && this.biomes == null && this.minSpawnHeight == null
                && this.maxSpawnHeight == null && this.minLightLevel == null && this.maxLightLevel == null
                && this.opaqueBlock == null && this.spawnBlockBlacklist == null;
    }

    /** Aplica encima los valores definidos en {@code other}. */
    public SpawnOverride apply(SpawnOverride other) {
        if (other.frequency != null) this.frequency = other.frequency;
        if (other.minSpawn != null) this.minSpawn = other.minSpawn;
        if (other.maxSpawn != null) this.maxSpawn = other.maxSpawn;
        if (other.maxChunk != null) this.maxChunk = other.maxChunk;
        if (other.canSpawn != null) this.canSpawn = other.canSpawn;
        if (other.type != null) this.type = other.type;
        if (other.biomes != null) this.biomes = other.biomes;
        if (other.minSpawnHeight != null) this.minSpawnHeight = other.minSpawnHeight;
        if (other.maxSpawnHeight != null) this.maxSpawnHeight = other.maxSpawnHeight;
        if (other.minLightLevel != null) this.minLightLevel = other.minLightLevel;
        if (other.maxLightLevel != null) this.maxLightLevel = other.maxLightLevel;
        if (other.opaqueBlock != null) this.opaqueBlock = other.opaqueBlock;
        if (other.spawnBlockBlacklist != null) this.spawnBlockBlacklist = other.spawnBlockBlacklist;
        return this;
    }

    /** Id de entidad de una línea de override, o null si la línea no es válida. */
    @Nullable
    public static ResourceLocation entityId(String line) {
        int end = line.indexOf(';');
        return ResourceLocation.tryParse((end < 0 ? line : line.substring(0, end)).trim());
    }

    /** Lee una línea; las claves o valores no válidos se ignoran. */
    public static SpawnOverride parse(String line) {
        SpawnOverride result = new SpawnOverride();
        String[] parts = line.split(";");
        for (int i = 1; i < parts.length; i++) {
            int eq = parts[i].indexOf('=');
            if (eq < 0) {
                continue;
            }
            String key = parts[i].substring(0, eq).trim().toLowerCase(Locale.ROOT);
            String value = parts[i].substring(eq + 1).trim();
            switch (key) {
                case "frequency" -> result.frequency = parseInt(value);
                case "min" -> result.minSpawn = parseInt(value);
                case "max" -> result.maxSpawn = parseInt(value);
                case "maxchunk" -> result.maxChunk = parseInt(value);
                case "canspawn" -> result.canSpawn = Boolean.parseBoolean(value);
                case "type" -> result.type = EntitySpawnType.byName(value);
                case "biomes" -> result.biomes = parseBiomes(List.of(value.split("\\|")));
                case "minheight" -> result.minSpawnHeight = parseInt(value);
                case "maxheight" -> result.maxSpawnHeight = parseInt(value);
                case "minlight" -> result.minLightLevel = parseInt(value);
                case "maxlight" -> result.maxLightLevel = parseInt(value);
                case "opaque" -> result.opaqueBlock = Boolean.parseBoolean(value);
                case "blacklist" -> result.spawnBlockBlacklist = parseIds(List.of(value.split("\\|")));
                default -> {
                }
            }
        }
        return result;
    }

    public String format(ResourceLocation id) {
        StringBuilder line = new StringBuilder(id.toString());
        append(line, "frequency", this.frequency);
        append(line, "min", this.minSpawn);
        append(line, "max", this.maxSpawn);
        append(line, "maxchunk", this.maxChunk);
        append(line, "canspawn", this.canSpawn);
        append(line, "type", this.type == null ? null : this.type.getSerializedName());
        if (this.biomes != null) {
            append(line, "biomes", String.join("|", this.biomes.stream().map(ExtraCodecs.TagOrElementLocation::toString).toList()));
        }
        append(line, "minheight", this.minSpawnHeight);
        append(line, "maxheight", this.maxSpawnHeight);
        append(line, "minlight", this.minLightLevel);
        append(line, "maxlight", this.maxLightLevel);
        append(line, "opaque", this.opaqueBlock);
        if (this.spawnBlockBlacklist != null) {
            append(line, "blacklist", String.join("|", this.spawnBlockBlacklist.stream().map(ResourceLocation::toString).toList()));
        }
        return line.toString();
    }

    private static void append(StringBuilder line, String key, @Nullable Object value) {
        if (value != null) {
            line.append(';').append(key).append('=').append(value);
        }
    }

    @Nullable
    private static Integer parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Convierte "#tag" o "bioma" en referencias; descarta lo que no sea un id válido. */
    public static List<ExtraCodecs.TagOrElementLocation> parseBiomes(List<? extends String> values) {
        List<ExtraCodecs.TagOrElementLocation> result = new ArrayList<>();
        for (String raw : values) {
            String value = raw.trim();
            boolean tag = value.startsWith("#");
            ResourceLocation id = value.isEmpty() ? null : ResourceLocation.tryParse(tag ? value.substring(1) : value);
            if (id != null) {
                result.add(new ExtraCodecs.TagOrElementLocation(id, tag));
            }
        }
        return result;
    }

    public static List<ResourceLocation> parseIds(List<? extends String> values) {
        List<ResourceLocation> result = new ArrayList<>();
        for (String raw : values) {
            ResourceLocation id = raw.isBlank() ? null : ResourceLocation.tryParse(raw.trim());
            if (id != null) {
                result.add(id);
            }
        }
        return result;
    }
}
