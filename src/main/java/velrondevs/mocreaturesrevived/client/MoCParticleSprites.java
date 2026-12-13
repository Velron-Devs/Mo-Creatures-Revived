package velrondevs.mocreaturesrevived.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;

/** Sprites del atlas de partículas (textures/particle/ entra sola en el atlas, sin JSON de partícula). */
final class MoCParticleSprites {

    private MoCParticleSprites() {
    }

    static TextureAtlasSprite get(Identifier name) {
        return Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.PARTICLES).getSprite(name);
    }
}
