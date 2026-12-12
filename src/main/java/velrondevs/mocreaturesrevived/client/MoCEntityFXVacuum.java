package velrondevs.mocreaturesrevived.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.resources.ResourceLocation;

/** Partículas que el gólem aspira. Usa la textura de hechizo de vanilla (índice 146 de 1.12.2). */
public class MoCEntityFXVacuum extends TextureSheetParticle {

    private static final ResourceLocation SPRITE = ResourceLocation.withDefaultNamespace("spell_2");

    private final float portalParticleScale;
    private final double portalPosX;
    private final double portalPosY;
    private final double portalPosZ;

    public MoCEntityFXVacuum(ClientLevel level, double x, double y, double z, double speedX, double speedY, double speedZ,
            float red, float green, float blue) {
        super(level, x, y, z, speedX, speedY, speedZ);
        this.rCol = red;
        this.gCol = green;
        this.bCol = blue;
        this.xd = speedX;
        this.yd = speedY;
        this.zd = speedZ;
        this.portalPosX = x;
        this.portalPosY = y;
        this.portalPosZ = z;
        this.quadSize = 0.1F * (this.random.nextFloat() * 0.2F + 0.5F);
        this.portalParticleScale = this.quadSize;
        this.lifetime = (int) (Math.random() * 10.0D) + 30;
        setSprite(MoCParticleSprites.get(SPRITE));
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
        float var8 = (this.age + partialTicks) / this.lifetime;
        var8 = 1.0F - var8;
        var8 *= var8;
        var8 = 1.0F - var8;
        this.quadSize = this.portalParticleScale * var8;
        super.render(buffer, camera, partialTicks);
    }

    @Override
    protected int getLightColor(float partialTick) {
        int var2 = super.getLightColor(partialTick);
        float var3 = (float) this.age / (float) this.lifetime;
        var3 *= var3;
        var3 *= var3;
        int var4 = var2 & 255;
        int var5 = var2 >> 16 & 255;
        var5 += (int) (var3 * 15.0F * 16.0F);
        if (var5 > 240) {
            var5 = 240;
        }
        return var4 | var5 << 16;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        float var1 = (float) this.age / (float) this.lifetime;
        float var2 = var1;
        var1 = -var1 + var1 * var1 * 2.0F;
        var1 = 1.0F - var1;
        setPos(this.portalPosX + this.xd * var1, this.portalPosY + this.yd * var1 + (1.0F - var2), this.portalPosZ + this.zd * var1);

        if (this.age++ >= this.lifetime) {
            remove();
        }
    }
}
