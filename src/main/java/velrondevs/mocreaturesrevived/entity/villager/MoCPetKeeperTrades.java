package velrondevs.mocreaturesrevived.entity.villager;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import velrondevs.mocreaturesrevived.data.MoCPetKeeperTrade;
import velrondevs.mocreaturesrevived.registry.MoCVillagers;

import javax.annotation.Nullable;
import java.util.List;

/** Conecta el oficio de cuidador de mascotas con su registro de datapack de tratos. */
public final class MoCPetKeeperTrades {

    private static final int LEVELS = 5;
    /** Tratos nuevos por nivel, como los aldeanos vanilla. */
    private static final int TRADES_PER_LEVEL = 2;

    private MoCPetKeeperTrades() {
    }

    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() != MoCVillagers.PET_KEEPER.get()) {
            return;
        }
        for (int level = 1; level <= LEVELS; level++) {
            VillagerTrades.ItemListing listing = new Listing(level);
            for (int i = 0; i < TRADES_PER_LEVEL; i++) {
                event.getTrades().get(level).add(listing);
            }
        }
    }

    /** Un trato al azar (según el peso) de su nivel que el aldeano no tenga ya. */
    private record Listing(int level) implements VillagerTrades.ItemListing {

        @Nullable
        @Override
        public MerchantOffer getOffer(Entity trader, RandomSource random) {
            List<MoCPetKeeperTrade> pool = trader.level().registryAccess().registryOrThrow(MoCPetKeeperTrade.REGISTRY)
                    .stream()
                    .filter(trade -> trade.level() == this.level && !(trader instanceof AbstractVillager villager
                            && villager.getOffers().stream().anyMatch(trade::matches)))
                    .toList();
            if (pool.isEmpty()) {
                return null;
            }
            int roll = random.nextInt(pool.stream().mapToInt(MoCPetKeeperTrade::weight).sum());
            for (MoCPetKeeperTrade trade : pool) {
                roll -= trade.weight();
                if (roll < 0) {
                    return trade.toOffer();
                }
            }
            return null;
        }
    }
}
