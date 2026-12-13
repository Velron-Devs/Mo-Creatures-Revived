package velrondevs.mocreaturesrevived.client.handlers;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.lwjgl.glfw.GLFW;
import velrondevs.mocreaturesrevived.client.gui.MoCGUIMenu;
import velrondevs.mocreaturesrevived.entity.IMoCEntity;
import velrondevs.mocreaturesrevived.network.message.MoCMessageEntityDive;
import velrondevs.mocreaturesrevived.network.message.MoCMessageEntityJump;

/** Teclas del mod: bucear y abrir el menú; el salto usa la tecla de salto de vanilla. */
public final class MoCKeyHandler {

    public static final KeyMapping diveBinding = new KeyMapping("key.mocreaturesrevived.dive", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_Z, KeyMapping.Category.MOVEMENT);
    public static final KeyMapping guiBinding = new KeyMapping("key.mocreaturesrevived.gui", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_F13, KeyMapping.Category.MISC);

    private MoCKeyHandler() {
    }

    public static void register(RegisterKeyMappingsEvent event) {
        event.register(diveBinding);
        event.register(guiBinding);
    }

    /** Se llama una vez por tick de cliente. */
    public static void onClientTick() {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        while (guiBinding.consumeClick()) {
            if (minecraft.gui.screen() == null && player != null) {
                minecraft.gui.setScreen(new MoCGUIMenu());
            }
        }
        if (player == null || minecraft.gui.screen() != null) {
            return;
        }
        // Mientras se monta, el salto y el buceo se aplican en el cliente y se envían al servidor
        if (minecraft.options.keyJump.isDown() && player.getVehicle() instanceof IMoCEntity mount) {
            mount.makeEntityJump();
            ClientPacketDistributor.sendToServer(new MoCMessageEntityJump());
        }
        if (diveBinding.isDown() && player.getVehicle() instanceof IMoCEntity mount) {
            mount.makeEntityDive();
            ClientPacketDistributor.sendToServer(new MoCMessageEntityDive());
        }
    }
}
