package velrondevs.mocreaturesrevived.entity.villager;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.item.trading.MerchantOffers;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import velrondevs.mocreaturesrevived.data.MoCPetKeeperTrade;
import velrondevs.mocreaturesrevived.registry.MoCVillagers;

import java.util.ArrayList;
import java.util.List;

/**
 * Conecta el oficio de cuidador de mascotas con su registro de datapack de tratos. El oficio no tiene
 * conjuntos de tratos vanilla: las ofertas de cada nivel alcanzado se añaden aquí.
 */
public final class MoCPetKeeperTrades {

    private static final int LEVELS = 5;
    /** Tratos nuevos por nivel, como los aldeanos vanilla. */
    private static final int TRADES_PER_LEVEL = 2;
    private static final int CHECK_INTERVAL = 10;

    private MoCPetKeeperTrades() {
    }

    public static void onVillagerTrades(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Villager villager) || villager.level().isClientSide()
                || villager.tickCount % CHECK_INTERVAL != 0 || villager.isTrading()) {
            return;
        }
        VillagerData data = villager.getVillagerData();
        if (data.profession().value() != MoCVillagers.PET_KEEPER.get()) {
            return;
        }
        MerchantOffers offers = villager.getOffers();
        List<MoCPetKeeperTrade> trades = villager.level().registryAccess()
                .lookupOrThrow(MoCPetKeeperTrade.REGISTRY).stream().toList();
        for (int level = 1; level <= Math.min(LEVELS, data.level()); level++) {
            addLevelOffers(offers, trades, level, villager.getRandom());
        }
    }

    /** Tratos al azar (según el peso y sin repetir) de un nivel que todavía no tiene ninguno. */
    private static void addLevelOffers(MerchantOffers offers, List<MoCPetKeeperTrade> trades, int level,
            RandomSource random) {
        List<MoCPetKeeperTrade> pool = new ArrayList<>(trades.stream().filter(trade -> trade.level() == level).toList());
        if (pool.stream().anyMatch(trade -> offers.stream().anyMatch(trade::matches))) {
            return;
        }
        for (int i = 0; i < TRADES_PER_LEVEL && !pool.isEmpty(); i++) {
            int roll = random.nextInt(pool.stream().mapToInt(MoCPetKeeperTrade::weight).sum());
            for (MoCPetKeeperTrade trade : pool) {
                roll -= trade.weight();
                if (roll < 0) {
                    offers.add(trade.toOffer());
                    pool.remove(trade);
                    break;
                }
            }
        }
    }
}
