package velrondevs.mocreaturesrevived.entity.villager;

import net.minecraft.core.Registry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.data.MoCEggVendorTrade;
import velrondevs.mocreaturesrevived.registry.MoCSounds;

import java.util.Comparator;

/**
 * Vendedor de huevos: se comporta como el vendedor ambulante (IA, pantalla de comercio y desaparición)
 * pero sus tratos salen del registro de datapack {@link MoCEggVendorTrade}.
 */
public class MoCEntityEggVendor extends WanderingTrader {

    public MoCEntityEggVendor(EntityType<? extends MoCEntityEggVendor> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes();
    }

    /** La voz dura unos 13 segundos: se deja este margen antes de que vuelva a sonar. */
    private static final int VOICE_PAUSE = 600;

    @Override
    protected SoundEvent getAmbientSound() {
        return MoCSounds.ENTITY_EGG_VENDOR_AMBIENT.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return VOICE_PAUSE;
    }

    /** Como en Ultimate Mod Additions: categoría de voz y sin variar el tono. */
    @Override
    public void playAmbientSound() {
        this.level().playSound(null, this, this.getAmbientSound(), SoundSource.VOICE, this.getSoundVolume(), 1.0F);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        InteractionResult result = super.mobInteract(player, hand);
        // Saluda al abrir el comercio, salvo que la voz haya sonado hace poco.
        if (!this.level().isClientSide() && result.consumesAction() && this.ambientSoundTime >= -VOICE_PAUSE / 2) {
            this.playAmbientSound();
            this.ambientSoundTime = -VOICE_PAUSE;
        }
        return result;
    }

    @Override
    protected void updateTrades(ServerLevel level) {
        Registry<MoCEggVendorTrade> registry = level.registryAccess().lookupOrThrow(MoCEggVendorTrade.REGISTRY);
        MerchantOffers offers = this.getOffers();
        // todos los tratos, de más barato a más caro
        registry.stream()
                .sorted(Comparator.comparingInt((MoCEggVendorTrade trade) -> trade.cost().count()))
                .forEach(trade -> offers.add(trade.toOffer()));
    }
}
