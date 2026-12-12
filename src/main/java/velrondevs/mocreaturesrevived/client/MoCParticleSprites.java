package velrondevs.mocreaturesrevived.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

/** Sprites del atlas de partículas (textures/particle/ entra sola en el atlas, sin JSON de partícula). */
final class MoCParticleSprites {

    private MoCParticleSprites() {
    }

    static TextureAtlasSprite get(ResourceLocation name) {
        TextureAtlas atlas = (TextureAtlas) Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_PARTICLES);
        return atlas.getSprite(name);
    }
}
