package velrondevs.mocreaturesrevived.datamap;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.ExtraCodecs;
import velrondevs.custommobspawner.type.EntitySpawnType;

import java.util.List;
import java.util.Optional;

/**
 * Valor del data map de aparición ({@code data/mocreaturesrevived/data_maps/entity_type/spawn.json}).
 *
 * @param type       tipo de aparición (categoría)
 * @param weight     frecuencia (peso)
 * @param minCount   grupo mínimo
 * @param maxCount   grupo máximo
 * @param maxChunk   máximo por grupo de chunk (tamaño máximo de manada)
 * @param canSpawn   si aparece de forma natural
 * @param biomes     biomas: {@code #tag} o id de bioma
 * @param minLight   luz de bloque mínima (-1 sin límite; solo criaturas)
 * @param maxLight   luz de bloque máxima (-1 sin límite; solo criaturas)
 * @param wyvernLair valores propios en la guarida de wyverns (si falta, no aparece allí)
 */
public record MoCSpawnData(EntitySpawnType type, int weight, int minCount, int maxCount, int maxChunk, boolean canSpawn,
                           List<ExtraCodecs.TagOrElementLocation> biomes, int minLight, int maxLight, Optional<Weights> wyvernLair) {

    public static final Codec<MoCSpawnData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            EntitySpawnType.CODEC.fieldOf("category").forGetter(MoCSpawnData::type),
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("weight").forGetter(MoCSpawnData::weight),
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("min_count").forGetter(MoCSpawnData::minCount),
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("max_count").forGetter(MoCSpawnData::maxCount),
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("max_per_chunk").forGetter(MoCSpawnData::maxChunk),
            Codec.BOOL.optionalFieldOf("enabled", true).forGetter(MoCSpawnData::canSpawn),
            ExtraCodecs.TAG_OR_ELEMENT_ID.listOf().optionalFieldOf("biomes", List.of()).forGetter(MoCSpawnData::biomes),
            Codec.INT.optionalFieldOf("min_light", -1).forGetter(MoCSpawnData::minLight),
            Codec.INT.optionalFieldOf("max_light", -1).forGetter(MoCSpawnData::maxLight),
            Weights.CODEC.optionalFieldOf("wyvern_lair").forGetter(MoCSpawnData::wyvernLair)
    ).apply(instance, MoCSpawnData::new));

    /** Peso y grupo alternativos. */
    public record Weights(int weight, int minCount, int maxCount) {
        public static final Codec<Weights> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ExtraCodecs.NON_NEGATIVE_INT.fieldOf("weight").forGetter(Weights::weight),
                ExtraCodecs.NON_NEGATIVE_INT.fieldOf("min_count").forGetter(Weights::minCount),
                ExtraCodecs.NON_NEGATIVE_INT.fieldOf("max_count").forGetter(Weights::maxCount)
        ).apply(instance, Weights::new));
    }
}
