package velrondevs.mocreaturesrevived.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

/** Restos que sueltan las criaturas no muertas; cambian de textura al tocar el suelo. */
public class MoCEntityFXUndead extends TextureSheetParticle {

    public MoCEntityFXUndead(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z, 0.0D, 0.0D, 0.0D);
        this.xd *= 0.8D;
        this.yd = this.random.nextFloat() * 0.4F + 0.05F;
        this.zd *= 0.8D;
        setSize(0.01F, 0.01F);
        this.lifetime = (int) (32.0D / (Math.random() * 0.8D + 0.2D));
        this.quadSize *= 0.8F;
        updateSprite();
    }

    private void updateSprite() {
        setSprite(MoCParticleSprites.get(MoCreaturesRevived.id(this.onGround ? "fxundead1" : "fxundead2")));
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

        this.yd -= 0.03D;
        move(this.xd, this.yd, this.zd);

        this.xd *= 0.8D;
        this.yd *= 0.5D;
        this.zd *= 0.8D;

        if (this.onGround) {
            this.xd *= 0.7D;
            this.zd *= 0.7D;
        }
        updateSprite();

        if (this.lifetime-- <= 0) {
            remove();
        }
    }
}
