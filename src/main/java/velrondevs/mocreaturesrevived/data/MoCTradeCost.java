package velrondevs.mocreaturesrevived.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentExactPredicate;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.level.ItemLike;

/**
 * Lo que se paga en un trato de datapack. Tiene el mismo formato que {@link ItemCost}, pero sin crear
 * la pila al leerlo: los componentes de los objetos aún no existen cuando se cargan los registros.
 */
public record MoCTradeCost(Holder<Item> item, int count, DataComponentExactPredicate components) {

    public static final Codec<MoCTradeCost> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Item.CODEC.fieldOf("id").forGetter(MoCTradeCost::item),
            ExtraCodecs.POSITIVE_INT.fieldOf("count").orElse(1).forGetter(MoCTradeCost::count),
            DataComponentExactPredicate.CODEC.optionalFieldOf("components", DataComponentExactPredicate.EMPTY)
                    .forGetter(MoCTradeCost::components)
    ).apply(instance, MoCTradeCost::new));

    public MoCTradeCost(ItemLike item, int count) {
        this(item.asItem().builtInRegistryHolder(), count, DataComponentExactPredicate.EMPTY);
    }

    public ItemCost toItemCost() {
        return new ItemCost(this.item, this.count, this.components);
    }
}
