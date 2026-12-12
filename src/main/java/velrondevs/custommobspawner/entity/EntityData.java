package velrondevs.custommobspawner.entity;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.biome.Biome;
import velrondevs.custommobspawner.type.EntitySpawnType;

import java.util.List;

/**
 * Datos efectivos de aparición de una entidad en un entorno (data map + config).
 * En peso y grupos, -1 significa "conservar el valor de la lista del bioma" (entidades ajenas al mod).
 *
 * @param everywhere     aparece en todos los biomas del entorno (guarida de wyverns)
 * @param minSpawnHeight altura mínima propia ({@link #NO_HEIGHT} sin límite)
 */
public record EntityData(EntitySpawnType type, int frequency, int minSpawn, int maxSpawn, int maxInChunk, boolean canSpawn,
                         List<ExtraCodecs.TagOrElementLocation> biomes, boolean everywhere, int minSpawnHeight, int maxSpawnHeight,
                         int minLightLevel, int maxLightLevel, Boolean opaqueBlock, List<ResourceLocation> spawnBlockBlacklist) {

    public static final int NO_HEIGHT = -9999;

    /** Puede aparecer según sus propios datos (falta comprobar el límite del tipo en el entorno). */
    public boolean isEnabled() {
        return this.canSpawn && this.frequency != 0 && this.maxSpawn != 0 && this.maxInChunk != 0 && this.type != EntitySpawnType.UNDEFINED;
    }

    /** Define en qué biomas aparece (si no, se usan las listas vanilla de cada bioma). */
    public boolean hasOwnBiomes() {
        return this.everywhere || !this.biomes.isEmpty();
    }

    public boolean matchesBiome(Holder<Biome> biome) {
        if (this.everywhere) {
            return true;
        }
        for (ExtraCodecs.TagOrElementLocation ref : this.biomes) {
            if (ref.tag() ? biome.is(TagKey.create(Registries.BIOME, ref.id())) : biome.is(ResourceKey.create(Registries.BIOME, ref.id()))) {
                return true;
            }
        }
        return false;
    }
}
