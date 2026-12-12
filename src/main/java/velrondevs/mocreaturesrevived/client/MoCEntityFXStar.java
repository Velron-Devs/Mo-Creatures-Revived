package velrondevs.mocreaturesrevived.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

/** Estrellas de color que dejan los caballos mágicos. */
public class MoCEntityFXStar extends TextureSheetParticle {

    public MoCEntityFXStar(ClientLevel level, double x, double y, double z, float red, float green, float blue) {
        super(level, x, y, z, 0.0D, 0.0D, 0.0D);
        this.xd *= 0.8D;
        this.yd = this.random.nextFloat() * 0.4F + 0.05F;
        this.zd *= 0.8D;
        this.rCol = red;
        this.gCol = green;
        this.bCol = blue;
        setSize(0.01F, 0.01F);
        this.lifetime = (int) (64.0D / (Math.random() * 0.8D + 0.2D));
        this.quadSize *= 0.6F;
        setSprite(MoCParticleSprites.get(MoCreaturesRevived.id("fxstar")));
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        this.quadSize *= 0.995F;

        this.yd -= 0.03D;
        move(this.xd, this.yd, this.zd);
        this.xd *= 0.9D;
        this.yd *= 0.2D;
        this.zd *= 0.9D;

        if (this.onGround) {
            this.xd *= 0.7D;
            this.zd *= 0.7D;
        }

        if (this.lifetime-- <= 0) {
            remove();
        }
    }

    /** El color parpadea en cada fotograma. */
    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
        float red = this.rCol;
        float green = this.gCol;
        float blue = this.bCol;
        float flicker = 1.2F - ((float) Math.random() * 0.5F);
        this.rCol = Math.min(1.0F, red * flicker);
        this.gCol = Math.min(1.0F, green * flicker);
        this.bCol = Math.min(1.0F, blue * flicker);
        super.render(buffer, camera, partialTicks);
        this.rCol = red;
        this.gCol = green;
        this.bCol = blue;
    }
}
