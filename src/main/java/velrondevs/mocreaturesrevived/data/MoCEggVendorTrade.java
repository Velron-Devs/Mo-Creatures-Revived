package velrondevs.mocreaturesrevived.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

import java.util.Optional;

/**
 * Un trato del vendedor de huevos. Registro de datapack:
 * {@code data/<namespace>/mocreaturesrevived/egg_vendor_trade/<nombre>.json}.
 * Cada vendedor ofrece todos los tratos del registro.
 */
public record MoCEggVendorTrade(MoCTradeCost cost, Optional<MoCTradeCost> extraCost, ItemStackTemplate result, int maxUses, int xp,
        float priceMultiplier) {

    public static final ResourceKey<Registry<MoCEggVendorTrade>> REGISTRY =
            ResourceKey.createRegistryKey(MoCreaturesRevived.id("egg_vendor_trade"));

    public static final Codec<MoCEggVendorTrade> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            MoCTradeCost.CODEC.fieldOf("cost").forGetter(MoCEggVendorTrade::cost),
            MoCTradeCost.CODEC.optionalFieldOf("extra_cost").forGetter(MoCEggVendorTrade::extraCost),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(MoCEggVendorTrade::result),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("max_uses", 3).forGetter(MoCEggVendorTrade::maxUses),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("xp", 1).forGetter(MoCEggVendorTrade::xp),
            Codec.FLOAT.optionalFieldOf("price_multiplier", 0.05F).forGetter(MoCEggVendorTrade::priceMultiplier)
    ).apply(instance, MoCEggVendorTrade::new));

    /** Registro sin sincronizar: las ofertas llegan al cliente por la pantalla de comercio. */
    public static void register(DataPackRegistryEvent.NewRegistry event) {
        event.dataPackRegistry(REGISTRY, CODEC);
    }

    public MerchantOffer toOffer() {
        return new MerchantOffer(this.cost.toItemCost(), this.extraCost.map(MoCTradeCost::toItemCost), this.result.create(), this.maxUses, this.xp, this.priceMultiplier);
    }
}
