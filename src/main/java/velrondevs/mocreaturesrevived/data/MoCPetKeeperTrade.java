package velrondevs.mocreaturesrevived.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

import java.util.Optional;

/**
 * Un trato del aldeano cuidador de mascotas. Registro de datapack:
 * {@code data/<namespace>/mocreaturesrevived/pet_keeper_trade/<nombre>.json}.
 */
public record MoCPetKeeperTrade(int level, MoCTradeCost cost, Optional<MoCTradeCost> extraCost, ItemStackTemplate result, int maxUses,
        int xp, float priceMultiplier, int weight) {

    public static final ResourceKey<Registry<MoCPetKeeperTrade>> REGISTRY =
            ResourceKey.createRegistryKey(MoCreaturesRevived.id("pet_keeper_trade"));

    public static final Codec<MoCPetKeeperTrade> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(1, 5).fieldOf("level").forGetter(MoCPetKeeperTrade::level),
            MoCTradeCost.CODEC.fieldOf("cost").forGetter(MoCPetKeeperTrade::cost),
            MoCTradeCost.CODEC.optionalFieldOf("extra_cost").forGetter(MoCPetKeeperTrade::extraCost),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(MoCPetKeeperTrade::result),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("max_uses", 12).forGetter(MoCPetKeeperTrade::maxUses),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("xp", 1).forGetter(MoCPetKeeperTrade::xp),
            Codec.FLOAT.optionalFieldOf("price_multiplier", 0.05F).forGetter(MoCPetKeeperTrade::priceMultiplier),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("weight", 10).forGetter(MoCPetKeeperTrade::weight)
    ).apply(instance, MoCPetKeeperTrade::new));

    public static void register(DataPackRegistryEvent.NewRegistry event) {
        event.dataPackRegistry(REGISTRY, CODEC);
    }

    public MerchantOffer toOffer() {
        return new MerchantOffer(this.cost.toItemCost(), this.extraCost.map(MoCTradeCost::toItemCost), this.result.create(), this.maxUses, this.xp, this.priceMultiplier);
    }

    /** true si la oferta es este trato (mismo pago principal y mismo resultado). */
    public boolean matches(MerchantOffer offer) {
        return offer.getBaseCostA().is(this.cost.item().value())
                && ItemStack.isSameItemSameComponents(offer.getResult(), this.result.create());
    }
}
