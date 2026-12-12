package velrondevs.mocreaturesrevived.client;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

/**
 * Los huevos vanilla y los del mod usan una textura propia (estilo 26), así que se les quita el
 * teñido de dos colores. Va con prioridad baja para sustituir al que ponen vanilla y NeoForge.
 */
@EventBusSubscriber(modid = MoCreaturesRevived.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class MoCSpawnEggColors {

    private MoCSpawnEggColors() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onItemColors(RegisterColorHandlersEvent.Item event) {
        // SpawnEggItem.eggs() no incluye los de mods: se recorre el registro entero
        for (Item egg : BuiltInRegistries.ITEM) {
            if (egg instanceof SpawnEggItem && hasOwnTexture(egg)) {
                event.register((stack, tintIndex) -> -1, egg);
            }
        }
    }

    private static boolean hasOwnTexture(Item item) {
        String namespace = BuiltInRegistries.ITEM.getKey(item).getNamespace();
        return namespace.equals("minecraft") || namespace.equals(MoCreaturesRevived.MOD_ID);
    }
}
