package velrondevs.custommobspawner.type;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.MobCategory;

import javax.annotation.Nullable;
import java.util.Locale;

/**
 * Tipo de aparición del CustomSpawner. Cada tipo tiene su propio ritmo, límite y alturas
 * (configurables por entorno en la config del spawner).
 */
public enum EntitySpawnType implements StringRepresentable {
    UNDEFINED(null, 400, 0, -64, 320, 0.0F, false),
    CREATURE(MobCategory.CREATURE, 400, 40, -64, 320, 0.1F, false),
    AMBIENT(MobCategory.AMBIENT, 100, 20, -64, 320, 0.0F, false),
    WATER_CREATURE(MobCategory.WATER_CREATURE, 100, 25, -64, 320, 0.0F, true),
    MONSTER(MobCategory.MONSTER, 1, 70, -64, 320, 0.0F, false),
    UNDERGROUND(MobCategory.MONSTER, 400, 15, -64, 63, 0.0F, false);

    public static final StringRepresentable.EnumCodec<EntitySpawnType> CODEC = StringRepresentable.fromEnum(EntitySpawnType::values);

    @Nullable
    private final MobCategory mobCategory;
    private final int defaultSpawnTickRate;
    private final int defaultSpawnCap;
    private final int defaultMinSpawnHeight;
    private final int defaultMaxSpawnHeight;
    private final float defaultChunkSpawnChance;
    private final boolean water;

    EntitySpawnType(@Nullable MobCategory mobCategory, int tickRate, int cap, int minY, int maxY, float chunkChance, boolean water) {
        this.mobCategory = mobCategory;
        this.defaultSpawnTickRate = tickRate;
        this.defaultSpawnCap = cap;
        this.defaultMinSpawnHeight = minY;
        this.defaultMaxSpawnHeight = maxY;
        this.defaultChunkSpawnChance = chunkChance;
        this.water = water;
    }

    /** Categoría vanilla equivalente (null para UNDEFINED). */
    @Nullable
    public MobCategory getMobCategory() {
        return this.mobCategory;
    }

    public int getDefaultSpawnTickRate() {
        return this.defaultSpawnTickRate;
    }

    public int getDefaultSpawnCap() {
        return this.defaultSpawnCap;
    }

    public int getDefaultMinSpawnHeight() {
        return this.defaultMinSpawnHeight;
    }

    public int getDefaultMaxSpawnHeight() {
        return this.defaultMaxSpawnHeight;
    }

    public float getDefaultChunkSpawnChance() {
        return this.defaultChunkSpawnChance;
    }

    public boolean isWater() {
        return this.water;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** Tipo que corresponde a una categoría vanilla; las categorías no gestionadas dan UNDEFINED. */
    public static EntitySpawnType byMobCategory(MobCategory category) {
        return switch (category) {
            case CREATURE -> CREATURE;
            case AMBIENT -> AMBIENT;
            case WATER_CREATURE -> WATER_CREATURE;
            case MONSTER -> MONSTER;
            default -> UNDEFINED;
        };
    }

    @Nullable
    public static EntitySpawnType byName(String name) {
        for (EntitySpawnType type : values()) {
            if (type.name().equalsIgnoreCase(name)) {
                return type;
            }
        }
        return null;
    }
}
