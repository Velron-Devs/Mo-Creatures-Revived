package velrondevs.mocreaturesrevived.client.renderer.texture;

import net.minecraft.resources.Identifier;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

/** Rutas de las texturas del mod que usa el cliente. */
public final class MoCTextures {

    private MoCTextures() {
    }

    public static Identifier model(String name) {
        return MoCreaturesRevived.id("textures/models/" + name);
    }

    public static Identifier gui(String name) {
        return MoCreaturesRevived.id("textures/gui/" + name);
    }

    public static Identifier misc(String name) {
        return MoCreaturesRevived.id("textures/misc/" + name);
    }
}
