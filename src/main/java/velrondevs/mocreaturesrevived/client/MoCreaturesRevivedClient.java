package velrondevs.mocreaturesrevived.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.client.handlers.MoCKeyHandler;

/** Punto de entrada de cliente: renderers, partículas, teclas, cielo y pantalla de configuración. */
@Mod(value = MoCreaturesRevived.MOD_ID, dist = Dist.CLIENT)
public class MoCreaturesRevivedClient {

    public MoCreaturesRevivedClient(IEventBus modBus, ModContainer container) {
        modBus.addListener(MoCRenderers::register);
        modBus.addListener(MoCParticleProviders::register);
        modBus.addListener(MoCKeyHandler::register);
        modBus.addListener(MoCreaturesRevivedClient::registerDimensionEffects);
        NeoForge.EVENT_BUS.addListener(MoCClientTickHandler::onClientTick);
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    private static void registerDimensionEffects(RegisterDimensionSpecialEffectsEvent event) {
        event.register(MoCreaturesRevived.id("wyvern_lair"), new MoCSkyRenderer());
    }
}
