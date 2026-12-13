package velrondevs.mocreaturesrevived.datagen.providers;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.data.MoCPetKeeperTrade;
import velrondevs.mocreaturesrevived.data.MoCTradeCost;
import velrondevs.mocreaturesrevived.registry.MoCItems;

import java.util.Optional;

/** Tratos por defecto del aldeano cuidador de mascotas, por nivel (precios en esmeraldas). */
public final class MoCPetKeeperTradeBootstrap {

    private static final float PRICE_MULTIPLIER = 0.05F;
    /** Experiencia que da al aldeano cada trato de compra y de venta, por nivel (como vanilla). */
    private static final int[] BUY_XP = {2, 10, 20, 30, 30};
    private static final int[] SELL_XP = {1, 5, 10, 15, 30};

    private MoCPetKeeperTradeBootstrap() {
    }

    public static void bootstrap(BootstrapContext<MoCPetKeeperTrade> context) {
        // aprendiz
        buy(context, 1, Items.FEATHER, 24, 1);
        buy(context, 1, Items.LEATHER, 8, 1);
        buy(context, 1, Items.SLIME_BALL, 6, 1);
        buy(context, 1, MoCItems.ratRaw.get(), 12, 1);
        buy(context, 1, MoCItems.rawTurkey.get(), 10, 1);
        buy(context, 1, MoCItems.crabraw.get(), 10, 1);
        sell(context, 1, MoCItems.petfood.get(), 4, 2, 12);
        sell(context, 1, MoCItems.haystack.get(), 2, 3, 12);
        sell(context, 1, MoCItems.sugarlump.get(), 6, 2, 12);
        sell(context, 1, MoCItems.woolball.get(), 1, 1, 12);

        // principiante
        buy(context, 2, MoCItems.fur.get(), 6, 1);
        buy(context, 2, MoCItems.animalHide.get(), 6, 1);
        buy(context, 2, MoCItems.ostrichraw.get(), 8, 1);
        buy(context, 2, MoCItems.turtleraw.get(), 6, 1);
        sell(context, 2, MoCItems.omelet.get(), 4, 2, 12);
        sell(context, 2, MoCItems.cookedTurkey.get(), 3, 3, 12);
        sell(context, 2, MoCItems.crabcooked.get(), 3, 3, 12);
        sell(context, 2, MoCItems.ratBurger.get(), 2, 3, 12);
        sell(context, 2, MoCItems.litterbox.get(), 1, 4, 6);
        sell(context, 2, MoCItems.kittybed[0].get(), 1, 5, 6);
        sell(context, 2, MoCItems.medallion.get(), 1, 6, 6);

        // oficial
        buy(context, 3, MoCItems.hideCroc.get(), 5, 1);
        buy(context, 3, MoCItems.sharkteeth.get(), 8, 1);
        buy(context, 3, MoCItems.bigcatclaw.get(), 4, 1);
        buy(context, 3, MoCItems.chitin.get(), 8, 1);
        sell(context, 3, MoCItems.horsesaddle.get(), 1, 8, 6);
        sell(context, 3, Items.SADDLE, 1, 10, 4);
        sell(context, 3, MoCItems.whip.get(), 1, 10, 4);
        sell(context, 3, MoCItems.fishnet.get(), 1, 8, 6);
        sell(context, 3, MoCItems.ostrichcooked.get(), 3, 3, 12);
        sell(context, 3, MoCItems.turtlesoup.get(), 1, 6, 4);

        // experto
        buy(context, 4, MoCItems.chitinCave.get(), 6, 1);
        buy(context, 4, MoCItems.chitinFrost.get(), 6, 1);
        buy(context, 4, MoCItems.chitinNether.get(), 6, 1);
        sell(context, 4, MoCItems.petamulet.get(), 1, 14, 3);
        sell(context, 4, MoCItems.amuletbone.get(), 1, 16, 3);
        sell(context, 4, MoCItems.elephantHarness.get(), 1, 12, 3);
        sell(context, 4, MoCItems.elephantChest.get(), 1, 10, 3);
        sell(context, 4, MoCItems.elephantGarment.get(), 1, 16, 3);

        // maestro
        buy(context, 5, MoCItems.unicornhorn.get(), 1, 8);
        buy(context, 5, MoCItems.heartfire.get(), 1, 6);
        buy(context, 5, MoCItems.heartdarkness.get(), 1, 6);
        buy(context, 5, MoCItems.heartundead.get(), 1, 5);
        sell(context, 5, MoCItems.amuletghost.get(), 1, 20, 3);
        sell(context, 5, MoCItems.amuletfairy.get(), 1, 24, 3);
        sell(context, 5, MoCItems.amuletpegasus.get(), 1, 32, 2);
        sell(context, 5, MoCItems.elephantHowdah.get(), 1, 24, 2);
        sell(context, 5, MoCItems.mammothPlatform.get(), 1, 32, 2);
    }

    /** El aldeano cambia {@code price} esmeraldas por {@code count} unidades de {@code item}. */
    private static void sell(BootstrapContext<MoCPetKeeperTrade> context, int level, ItemLike item, int count,
            int price, int maxUses) {
        register(context, "sell_" + path(item), new MoCPetKeeperTrade(level, new MoCTradeCost(Items.EMERALD, price),
                Optional.empty(), new ItemStackTemplate(item.asItem(), count), maxUses, SELL_XP[level - 1], PRICE_MULTIPLIER, 10));
    }

    /** El aldeano compra {@code count} unidades de {@code item} por {@code emeralds} esmeraldas. */
    private static void buy(BootstrapContext<MoCPetKeeperTrade> context, int level, ItemLike item, int count,
            int emeralds) {
        register(context, "buy_" + path(item), new MoCPetKeeperTrade(level, new MoCTradeCost(item, count),
                Optional.empty(), new ItemStackTemplate(Items.EMERALD, emeralds), 12, BUY_XP[level - 1], PRICE_MULTIPLIER, 10));
    }

    private static String path(ItemLike item) {
        return BuiltInRegistries.ITEM.getKey(item.asItem()).getPath();
    }

    private static void register(BootstrapContext<MoCPetKeeperTrade> context, String name, MoCPetKeeperTrade trade) {
        context.register(ResourceKey.create(MoCPetKeeperTrade.REGISTRY, MoCreaturesRevived.id(name)), trade);
    }
}
