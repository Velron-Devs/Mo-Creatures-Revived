package velrondevs.mocreaturesrevived.datagen.providers;

import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.data.MoCEggVendorTrade;
import velrondevs.mocreaturesrevived.data.MoCTradeCost;
import velrondevs.mocreaturesrevived.registry.MoCItems;

import java.util.Optional;

/**
 * Tratos por defecto del vendedor de huevos: uno por cada huevo generador del mod (menos el suyo),
 * con precio en esmeraldas según la rareza de la criatura.
 */
public final class MoCEggVendorTrades {

    private static final String SUFFIX = "_spawn_egg";
    private static final float PRICE_MULTIPLIER = 0.05F;
    /** Precio de una criatura que no esté en ninguna de las listas de {@link #price}. */
    private static final int DEFAULT_PRICE = 16;
    /** A partir de este precio solo hay una unidad por vendedor. */
    private static final int RARE_PRICE = 32;

    private MoCEggVendorTrades() {
    }

    public static void bootstrap(BootstrapContext<MoCEggVendorTrade> context) {
        for (DeferredItem<SpawnEggItem> egg : MoCItems.SPAWN_EGGS) {
            if (egg.getId().equals(MoCItems.eggVendorSpawnEgg.getId())) {
                continue;
            }
            String name = egg.getId().getPath();
            String entity = name.substring(0, name.length() - SUFFIX.length());
            int price = price(entity);
            int diamonds = diamonds(entity);
            Optional<MoCTradeCost> extra = diamonds > 0 ? Optional.of(new MoCTradeCost(Items.DIAMOND, diamonds)) : Optional.empty();
            context.register(
                    ResourceKey.create(MoCEggVendorTrade.REGISTRY, MoCreaturesRevived.id("sell_" + name)),
                    new MoCEggVendorTrade(new MoCTradeCost(Items.EMERALD, price), extra, new ItemStackTemplate(egg.get()),
                            price >= RARE_PRICE ? 1 : 3, 1, PRICE_MULTIPLIER));
        }
    }

    private static int price(String entity) {
        return switch (entity) {
            case "ant", "butterfly", "cricket", "fly", "maggot", "snail", "roach" -> 3;
            case "bee", "dragonfly", "firefly", "anchovy", "fishy", "mouse" -> 4;
            case "crab", "angelfish", "clownfish", "cod", "goldfish", "hippotang", "manderin", "salmon" -> 5;
            case "angler", "bass", "bunny", "duck", "mole" -> 6;
            case "jellyfish" -> 7;
            case "bird", "boar", "piranha", "turkey", "rat" -> 8;
            case "deer", "goat", "stingray" -> 10;
            case "fox", "raccoon", "turtle" -> 12;
            case "kitty", "mantaray", "snake" -> 14;
            case "blackbear", "dolphin" -> 18;
            case "crocodile", "grizzlybear", "shark", "hellrat", "wwolf" -> 20;
            case "leopard", "ostrich", "panther", "wildpolarbear" -> 22;
            case "lion", "tiger", "pandabear", "wildhorse", "wraith", "silverskeleton", "scorpion", "minigolem" -> 24;
            case "horsemob" -> 28;
            case "komododragon", "flamewraith", "werewolf" -> 32;
            case "ent" -> 36;
            case "elephant", "greenogre" -> 40;
            case "liger", "leoger", "liard", "lither", "panthard", "panthger", "caveogre", "fireogre", "manticore" -> 48;
            case "wyvern", "biggolem" -> 64;
            default -> DEFAULT_PRICE;
        };
    }

    private static int diamonds(String entity) {
        return switch (entity) {
            case "manticore", "biggolem" -> 4;
            case "wyvern" -> 6;
            default -> 0;
        };
    }
}
