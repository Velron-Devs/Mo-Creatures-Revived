package velrondevs.mocreaturesrevived.event;

import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import velrondevs.mocreaturesrevived.entity.IMoCTameable;

/** Marca la montura al desconectarse su jinete, para que no se duplique. */
@EventBusSubscriber(modid = MoCreaturesRevived.MOD_ID)
public class MoCPlayerTracker {

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity().getVehicle() instanceof IMoCTameable mocEntity) {
            mocEntity.setRiderDisconnecting(true);
        }
    }
}
