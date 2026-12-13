package velrondevs.mocreaturesrevived.client.model;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityWraith;

/**
 * Port del modelo que extendía ModelBiped: mismas piezas y mismo orden de dibujo que el bípedo de 1.12.2.
 * La transparencia que aplicaba el renderer original se aplica aquí.
 */
public class MoCModelWraith<T extends Entity> extends MoCModel<T> {

    private int attackCounter;

    MoCModelPart bipedHead;
    MoCModelPart bipedHeadwear;
    MoCModelPart bipedBody;
    MoCModelPart bipedRightArm;
    MoCModelPart bipedLeftArm;
    MoCModelPart bipedRightLeg;
    MoCModelPart bipedLeftLeg;

    public MoCModelWraith() {
        super(RenderTypes::entityTranslucent);
        this.bipedHead = new MoCModelPart(this, 0, 40);
        this.bipedHead.addBox(-4F, -8F, -4F, 1, 1, 1, 0.0F);
        this.bipedHead.setRotationPoint(0.0F, 0.0F, 0.0F);
        this.bipedHeadwear = new MoCModelPart(this, 0, 0);
        this.bipedHeadwear.addBox(-5F, -8F, -4F, 8, 8, 8, 0.0F);
        this.bipedHeadwear.setRotationPoint(0.0F, 0.0F, 0.0F);
        this.bipedBody = new MoCModelPart(this, 36, 0);
        this.bipedBody.addBox(-6F, 0.0F, -2F, 10, 20, 4, 0.0F);
        this.bipedBody.setRotationPoint(0.0F, 0.0F, 0.0F);
        this.bipedRightArm = new MoCModelPart(this, 16, 16);
        this.bipedRightArm.addBox(-5F, -2F, -2F, 4, 12, 4, 0.0F);
        this.bipedRightArm.setRotationPoint(-5F, 2.0F, 0.0F);
        this.bipedLeftArm = new MoCModelPart(this, 16, 16);
        this.bipedLeftArm.mirror = true;
        this.bipedLeftArm.addBox(-1F, -2F, -2F, 4, 12, 4, 0.0F);
        this.bipedLeftArm.setRotationPoint(5F, 2.0F, 0.0F);
        this.bipedRightLeg = new MoCModelPart(this, 0, 16);
        this.bipedRightLeg.addBox(-2F, 0.0F, -2F, 2, 2, 2, 0.0F);
        this.bipedRightLeg.setRotationPoint(-2F, 12F, 0.0F);
        this.bipedLeftLeg = new MoCModelPart(this, 0, 16);
        this.bipedLeftLeg.mirror = true;
        this.bipedLeftLeg.addBox(-2F, 0.0F, -2F, 2, 2, 2, 0.0F);
        this.bipedLeftLeg.setRotationPoint(2.0F, 12F, 0.0F);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        glColor4f(0.8F, 0.8F, 0.8F, 0.6F);
        this.bipedHead.render(f5);
        this.bipedBody.render(f5);
        this.bipedRightArm.render(f5);
        this.bipedLeftArm.render(f5);
        this.bipedRightLeg.render(f5);
        this.bipedLeftLeg.render(f5);
        this.bipedHeadwear.render(f5);
        glResetColor();
    }

    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, Entity par7Entity) {

        if (par7Entity instanceof MoCEntityWraith) {
            this.attackCounter = ((MoCEntityWraith) par7Entity).attackCounter;
        }

        float f6 = Mth.sin(this.swingProgress * 3.141593F);
        float f7 = Mth.sin((1.0F - ((1.0F - this.swingProgress) * (1.0F - this.swingProgress))) * 3.141593F);
        this.bipedRightArm.rotateAngleZ = 0.0F;
        this.bipedLeftArm.rotateAngleZ = 0.0F;
        this.bipedRightArm.rotateAngleY = -(0.1F - (f6 * 0.6F));
        this.bipedLeftArm.rotateAngleY = 0.1F - (f6 * 0.6F);
        if (this.attackCounter != 0) {
            float armMov = (Mth.cos((this.attackCounter) * 0.12F) * 4F);

            this.bipedRightArm.rotateAngleX = -armMov;
            this.bipedLeftArm.rotateAngleX = -armMov;
        } else {
            this.bipedRightArm.rotateAngleX = -1.570796F;
            this.bipedLeftArm.rotateAngleX = -1.570796F;
            this.bipedRightArm.rotateAngleX -= (f6 * 1.2F) - (f7 * 0.4F);
            this.bipedLeftArm.rotateAngleX -= (f6 * 1.2F) - (f7 * 0.4F);
            this.bipedRightArm.rotateAngleX += Mth.sin(f2 * 0.067F) * 0.05F;
            this.bipedLeftArm.rotateAngleX -= Mth.sin(f2 * 0.067F) * 0.05F;
        }

        this.bipedRightArm.rotateAngleZ += (Mth.cos(f2 * 0.09F) * 0.05F) + 0.05F;
        this.bipedLeftArm.rotateAngleZ -= (Mth.cos(f2 * 0.09F) * 0.05F) + 0.05F;
    }
}
