package velrondevs.mocreaturesrevived.event;

import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.data.MoCPetMapData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import velrondevs.mocreaturesrevived.entity.IMoCTameable;

/**
 * Eventos de juego del mod. Los datos de mascotas los carga MoCPetMapData (SavedData) y el
 * despawn forzado lo hace custommobspawner, así que aquí solo queda la muerte de mascotas.
 */
@EventBusSubscriber(modid = MoCreaturesRevived.MOD_ID)
public class MoCEventHooks {

    @SubscribeEvent
    public static void onLivingDeathEvent(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide() || !(event.getEntity() instanceof IMoCTameable creature)) {
            return;
        }
        if (creature.getIsTamed() && creature.getPetHealth() > 0 && !creature.isRiderDisconnecting()) {
            return;
        }
        MoCPetMapData mapData = MoCTools.getPetMapData();
        if (mapData != null && creature.getOwnerPetId() != -1) {
            mapData.removeOwnerPet(creature, creature.getOwnerPetId());
        }
    }
}
