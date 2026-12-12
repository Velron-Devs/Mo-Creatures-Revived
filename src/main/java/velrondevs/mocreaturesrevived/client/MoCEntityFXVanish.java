package velrondevs.mocreaturesrevived.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

/** Nube de desaparición (implode = false) o de materialización (implode = true). */
public class MoCEntityFXVanish extends TextureSheetParticle {

    private final double portalPosX;
    private final double portalPosY;
    private final double portalPosZ;
    private final boolean implode;

    public MoCEntityFXVanish(ClientLevel level, double x, double y, double z, double speedX, double speedY, double speedZ,
            float red, float green, float blue, boolean implode) {
        super(level, x, y, z, 0.0D, 0.0D, 0.0D);
        this.rCol = red;
        this.gCol = green;
        this.bCol = blue;
        this.xd = speedX;
        this.yd = speedY * 5D;
        this.zd = speedZ;
        this.portalPosX = x;
        this.portalPosY = y;
        this.portalPosZ = z;
        this.implode = implode;
        this.lifetime = (int) (Math.random() * 10.0D) + 70;
        setSprite(MoCParticleSprites.get(MoCreaturesRevived.id("fxvanish")));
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

        int speeder = 0;
        float sizeExp = 2.0F;
        if (this.implode) {
            speeder = (this.lifetime / 2);
            sizeExp = 5.0F;
        }

        float var1 = (float) (this.age + speeder) / (float) this.lifetime;
        float var2 = var1;
        var1 = -var1 + var1 * var1 * sizeExp;
        var1 = 1.0F - var1;
        setPos(this.portalPosX + this.xd * var1, this.portalPosY + this.yd * var1 + (1.0F - var2), this.portalPosZ + this.zd * var1);

        if (this.age++ >= this.lifetime) {
            remove();
        }
    }
}
