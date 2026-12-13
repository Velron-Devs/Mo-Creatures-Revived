package velrondevs.mocreaturesrevived.datamap;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.item.MoCItemEgg;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Valor del data map de botín ({@code data/mocreaturesrevived/data_maps/entity_type/drops.json}).
 * Solo informa (lo usa JEI): el botín real sigue en las loot tables y en el código de cada entidad.
 */
public record MoCDropData(List<Drop> drops) {

    public static final Codec<MoCDropData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Drop.CODEC.listOf().fieldOf("drops").forGetter(MoCDropData::drops)
    ).apply(instance, MoCDropData::new));

    /**
     * @param item       objeto
     * @param min        cantidad mínima cuando se cumple la tirada
     * @param max        cantidad máxima
     * @param chance     probabilidad base de la tirada (0..1)
     * @param factors    factores de la config que multiplican la probabilidad
     * @param eggType    variante del huevo, si el objeto es {@code mocegg}
     * @param conditions claves de condición ({@code jei.mocreaturesrevived.condition.<clave>})
     */
    public record Drop(Item item, int min, int max, float chance, List<Factor> factors, Optional<Integer> eggType,
                       List<String> conditions) {

        public static final Codec<Drop> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(Drop::item),
                ExtraCodecs.NON_NEGATIVE_INT.fieldOf("min").forGetter(Drop::min),
                ExtraCodecs.NON_NEGATIVE_INT.fieldOf("max").forGetter(Drop::max),
                Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(Drop::chance),
                Factor.CODEC.listOf().optionalFieldOf("factors", List.of()).forGetter(Drop::factors),
                Codec.INT.optionalFieldOf("egg_type").forGetter(Drop::eggType),
                Codec.STRING.listOf().optionalFieldOf("conditions", List.of()).forGetter(Drop::conditions)
        ).apply(instance, Drop::new));

        public ItemStack stack() {
            return this.eggType.map(MoCItemEgg::stackOf).orElseGet(() -> new ItemStack(this.item));
        }

        /** Probabilidad con la config actual. */
        public float effectiveChance() {
            float result = this.chance;
            for (Factor factor : this.factors) {
                result *= factor.value();
            }
            return result;
        }
    }

    /** Probabilidades que salen de la config general del mod. */
    public enum Factor implements StringRepresentable {
        /** RareItemDropChance */
        RARE,
        NOT_RARE,
        /** Caballo murciélago: como mínimo 25 %. */
        BAT_RARE,
        NOT_BAT_RARE,
        /** WyvernEggDropChance */
        WYVERN_EGG,
        /** MotherWyvernEggDropChance */
        MOTHER_WYVERN_EGG,
        /** OstrichEggDropChance */
        OSTRICH_EGG;

        public static final Codec<Factor> CODEC = StringRepresentable.fromEnum(Factor::values);

        public float value() {
            float rare = MoCConfig.rareItemDropChance / 100.0F;
            return switch (this) {
                case RARE -> rare;
                case NOT_RARE -> 1.0F - rare;
                case BAT_RARE -> Math.max(rare, 0.25F);
                case NOT_BAT_RARE -> 1.0F - Math.max(rare, 0.25F);
                case WYVERN_EGG -> MoCConfig.wyvernEggDropChance / 100.0F;
                case MOTHER_WYVERN_EGG -> MoCConfig.motherWyvernEggDropChance / 100.0F;
                case OSTRICH_EGG -> MoCConfig.ostrichEggDropChance / 100.0F;
            };
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }
}
