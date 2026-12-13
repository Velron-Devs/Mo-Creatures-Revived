package velrondevs.mocreaturesrevived.client;

import net.neoforged.neoforge.client.event.ClientTickEvent;
import velrondevs.mocreaturesrevived.client.handlers.MoCKeyHandler;

/** Tick de cliente (el original solo llevaba la cuenta de estar en un menú; aquí atiende las teclas). */
public final class MoCClientTickHandler {

    private MoCClientTickHandler() {
    }

    public static void onClientTick(ClientTickEvent.Post event) {
        MoCKeyHandler.onClientTick();
    }
}
