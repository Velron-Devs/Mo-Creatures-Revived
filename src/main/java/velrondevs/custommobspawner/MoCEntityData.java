package velrondevs.custommobspawner;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.ModConfigSpec;
import velrondevs.custommobspawner.configuration.CMSConfiguration;
import velrondevs.custommobspawner.entity.EntityData;
import velrondevs.custommobspawner.type.EntitySpawnType;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Equivalente a {@code MoCreatures.mocEntityMap}: vista por nombre de los ajustes globales de cada
 * criatura del mod. Los "set" escriben en la sección de la entidad de la config del spawner.
 */
public final class MoCEntityData {

    private static final Map<String, MoCEntityData> BY_NAME = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

    static {
        for (MoCSpawnDefaults.Entry entry : MoCSpawnDefaults.entries()) {
            BY_NAME.put(entry.name(), new MoCEntityData(entry));
        }
    }

    private final MoCSpawnDefaults.Entry entry;

    private MoCEntityData(MoCSpawnDefaults.Entry entry) {
        this.entry = entry;
    }

    @Nullable
    public static MoCEntityData get(String name) {
        return BY_NAME.get(name);
    }

    @Nullable
    public static MoCEntityData get(EntityType<?> type) {
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
        for (MoCEntityData data : BY_NAME.values()) {
            if (data.entry.id().equals(id)) {
                return data;
            }
        }
        return null;
    }

    public static Map<String, MoCEntityData> map() {
        return BY_NAME;
    }

    public String getEntityName() {
        return this.entry.name();
    }

    public EntityType<?> getEntityType() {
        return BuiltInRegistries.ENTITY_TYPE.get(this.entry.id());
    }

    private EntityData effective() {
        EntityData data = MoCSpawnSettings.getGlobal(getEntityType());
        if (data != null) {
            return data;
        }
        // Sin data map cargado (por ejemplo, antes de entrar a un mundo): valores por defecto.
        var base = this.entry.data();
        return new EntityData(base.type(), base.weight(), base.minCount(), base.maxCount(), base.maxChunk(), base.canSpawn(),
                base.biomes(), false, EntityData.NO_HEIGHT, EntityData.NO_HEIGHT, base.minLight(), base.maxLight(), null, List.of());
    }

    public EntitySpawnType getType() {
        return effective().type();
    }

    public List<ExtraCodecs.TagOrElementLocation> getBiomes() {
        return effective().biomes();
    }

    public int getFrequency() {
        return effective().frequency();
    }

    public int getMinSpawn() {
        return effective().minSpawn();
    }

    public int getMaxSpawn() {
        return effective().maxSpawn();
    }

    public int getMaxInChunk() {
        return effective().maxInChunk();
    }

    public boolean getCanSpawn() {
        return effective().canSpawn();
    }

    public void setFrequency(int value) {
        set(values().frequency, Math.clamp(value, 0, 10000));
    }

    public void setMinSpawn(int value) {
        set(values().minSpawn, Math.clamp(value, 0, 100));
    }

    public void setMaxSpawn(int value) {
        set(values().maxSpawn, Math.clamp(value, 0, 100));
    }

    public void setMaxInChunk(int value) {
        set(values().maxChunk, Math.clamp(value, 0, 1000));
    }

    public void setCanSpawn(boolean value) {
        set(values().canSpawn, value ? CMSConfiguration.Toggle.TRUE : CMSConfiguration.Toggle.FALSE);
    }

    private CMSConfiguration.EntityValues values() {
        return CMSConfiguration.entity(this.entry.id());
    }

    private static <T> void set(ModConfigSpec.ConfigValue<T> config, T value) {
        config.set(value);
        CMSConfiguration.SPEC.save();
        MoCSpawnSettings.invalidate();
    }
}
