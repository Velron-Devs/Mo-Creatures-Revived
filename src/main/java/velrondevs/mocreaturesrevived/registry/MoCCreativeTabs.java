package velrondevs.mocreaturesrevived.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.item.MoCItemEgg;

public class MoCCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MoCreaturesRevived.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_MOC = CREATIVE_TABS.register("mocreaturestab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + MoCreaturesRevived.MOD_ID))
                    .icon(() -> new ItemStack(MoCItems.amuletfairyfull.get()))
                    .displayItems((parameters, output) -> {
                        for (DeferredHolder<Item, ? extends Item> entry : MoCItems.ITEMS.getEntries()) {
                            Item item = entry.get();
                            if (item != MoCItems.mocegg.get()
                                    && MoCItems.SPAWN_EGGS.stream().noneMatch(egg -> egg.get() == item)) {
                                output.accept(item);
                            }
                        }
                        // el único huevo generador de la pestaña del mod: el del vendedor de huevos
                        output.accept(MoCItems.eggVendorSpawnEgg.get());
                        // los huevos al final
                        for (int eggType : MoCItemEgg.EGG_TYPES) {
                            output.accept(MoCItemEgg.stackOf(eggType));
                        }
                    })
                    .build());

    public static void onBuildContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            MoCItems.SPAWN_EGGS.forEach(egg -> event.accept(egg.get()));
        }
    }
}
