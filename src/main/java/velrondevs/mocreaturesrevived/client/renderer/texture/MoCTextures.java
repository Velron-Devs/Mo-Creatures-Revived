package velrondevs.mocreaturesrevived.client.renderer.texture;

import net.minecraft.resources.ResourceLocation;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

/** Rutas de las texturas del mod que usa el cliente. */
public final class MoCTextures {

    private MoCTextures() {
    }

    public static ResourceLocation model(String name) {
        return MoCreaturesRevived.id("textures/models/" + name);
    }

    public static ResourceLocation gui(String name) {
        return MoCreaturesRevived.id("textures/gui/" + name);
    }

    public static ResourceLocation misc(String name) {
        return MoCreaturesRevived.id("textures/misc/" + name);
    }
}
