package velrondevs.mocreaturesrevived.client.model;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

public class MoCModelDeer<T extends Entity> extends MoCModel<T> {

    public MoCModelDeer() {
        this.Head = new MoCModelPart(this, 0, 0);
        this.Head.addBox(-1.5F, -6F, -9.5F, 3, 3, 6, 0.0F);
        this.Head.setRotationPoint(1.0F, 11.5F, -4.5F);
        this.Neck = new MoCModelPart(this, 0, 9);
        this.Neck.addBox(-2F, -2F, -6F, 4, 4, 6, 0.0F);
        this.Neck.setRotationPoint(1.0F, 11.5F, -4.5F);
        this.Neck.rotateAngleX = -0.7853981F;
        this.LEar = new MoCModelPart(this, 0, 0);
        this.LEar.addBox(-4F, -7.5F, -5F, 2, 3, 1, 0.0F);
        this.LEar.setRotationPoint(1.0F, 11.5F, -4.5F);
        this.LEar.rotateAngleZ = 0.7853981F;
        this.REar = new MoCModelPart(this, 0, 0);
        this.REar.addBox(2.0F, -7.5F, -5F, 2, 3, 1, 0.0F);
        this.REar.setRotationPoint(1.0F, 11.5F, -4.5F);
        this.REar.rotateAngleZ = -0.7853981F;
        this.LeftAntler = new MoCModelPart(this, 54, 0);
        this.LeftAntler.addBox(0.0F, -14F, -7F, 1, 8, 4, 0.0F);
        this.LeftAntler.setRotationPoint(1.0F, 11.5F, -4.5F);
        this.LeftAntler.rotateAngleZ = 0.2094395F;
        this.RightAntler = new MoCModelPart(this, 54, 0);
        this.RightAntler.addBox(0.0F, -14F, -7F, 1, 8, 4, 0.0F);
        this.RightAntler.setRotationPoint(1.0F, 11.5F, -4.5F);
        this.RightAntler.rotateAngleZ = -0.2094395F;
        this.Body = new MoCModelPart(this, 24, 12);
        this.Body.addBox(-2F, -3F, -6F, 6, 6, 14, 0.0F);
        this.Body.setRotationPoint(0.0F, 13F, 0.0F);
        this.Leg1 = new MoCModelPart(this, 9, 20);
        this.Leg1.addBox(-1F, 0.0F, -1F, 2, 8, 2, 0.0F);
        this.Leg1.setRotationPoint(3F, 16F, -4F);
        this.Leg2 = new MoCModelPart(this, 0, 20);
        this.Leg2.addBox(-1F, 0.0F, -1F, 2, 8, 2, 0.0F);
        this.Leg2.setRotationPoint(-1F, 16F, -4F);
        this.Leg3 = new MoCModelPart(this, 9, 20);
        this.Leg3.addBox(-1F, 0.0F, -1F, 2, 8, 2, 0.0F);
        this.Leg3.setRotationPoint(3F, 16F, 6F);
        this.Leg4 = new MoCModelPart(this, 0, 20);
        this.Leg4.addBox(-1F, 0.0F, -1F, 2, 8, 2, 0.0F);
        this.Leg4.setRotationPoint(-1F, 16F, 6F);
        this.Tail = new MoCModelPart(this, 50, 20);
        this.Tail.addBox(-1.5F, -1F, 0.0F, 3, 2, 4, 0.0F);
        this.Tail.setRotationPoint(1.0F, 11F, 7F);
        this.Tail.rotateAngleX = 0.7854F;
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        setRotationAngles(f, f1, f2, f3, f4, f5);
        this.Body.render(f5);
        this.Neck.render(f5);
        this.Head.render(f5);
        this.Leg1.render(f5);
        this.Leg2.render(f5);
        this.Leg3.render(f5);
        this.Leg4.render(f5);
        this.Tail.render(f5);
        this.LEar.render(f5);
        this.REar.render(f5);
        this.LeftAntler.render(f5);
        this.RightAntler.render(f5);
    }

    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5) {
        this.Leg1.rotateAngleX = Mth.cos(f * 0.6662F) * 1.4F * f1;
        this.Leg2.rotateAngleX = Mth.cos((f * 0.6662F) + 3.141593F) * 1.4F * f1;
        this.Leg3.rotateAngleX = Mth.cos((f * 0.6662F) + 3.141593F) * 1.4F * f1;
        this.Leg4.rotateAngleX = Mth.cos(f * 0.6662F) * 1.4F * f1;
    }

    public MoCModelPart Body;
    public MoCModelPart Neck;
    public MoCModelPart Head;
    public MoCModelPart Leg1;
    public MoCModelPart Leg2;
    public MoCModelPart Leg3;
    public MoCModelPart Leg4;
    public MoCModelPart Tail;
    public MoCModelPart LEar;
    public MoCModelPart REar;
    public MoCModelPart LeftAntler;
    public MoCModelPart RightAntler;

}
