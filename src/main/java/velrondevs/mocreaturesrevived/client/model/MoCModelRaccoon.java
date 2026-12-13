package velrondevs.mocreaturesrevived.client.model;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

public class MoCModelRaccoon<T extends Entity> extends MoCModel<T> {

    MoCModelPart Head;
    MoCModelPart Snout;
    MoCModelPart RightEar;
    MoCModelPart LeftEar;
    MoCModelPart LeftSideburn;
    MoCModelPart RightSideburn;
    MoCModelPart RightRearFoot;
    MoCModelPart Neck;
    MoCModelPart Body;
    MoCModelPart TailA;
    MoCModelPart TailB;
    MoCModelPart RightFrontLegA;
    MoCModelPart RightFrontLegB;
    MoCModelPart RightFrontFoot;
    MoCModelPart LeftFrontLegA;
    MoCModelPart LeftFrontLegB;
    MoCModelPart LeftFrontFoot;
    MoCModelPart RightRearLegA;
    MoCModelPart RightRearLegB;
    MoCModelPart LeftRearLegB;
    MoCModelPart LeftRearLegA;
    MoCModelPart LeftRearFoot;

    private float radianF = 57.29578F;

    public MoCModelRaccoon() {
        this.textureWidth = 64;
        this.textureHeight = 64;

        this.Head = new MoCModelPart(this, 38, 21);
        this.Head.addBox(-4F, -3.5F, -6.5F, 8, 6, 5);
        this.Head.setRotationPoint(0F, 17F, -4F);

        /*
         * RightSideburn = new MoCModelPart(this, 0, 32);
         * RightSideburn.addBox(-6.7F, -1.5F, -3.6F, 3, 4, 4);
         * RightSideburn.setRotationPoint(0F, 17F, -4F);
         * setRotation(RightSideburn, 0F, -0.5235988F, 0F); LeftSideburn = new
         * MoCModelPart(this, 0, 40); LeftSideburn.addBox(3.7F, -1.5F, -3.6F,
         * 3, 4, 4); LeftSideburn.setRotationPoint(0F, 17F, -4F);
         * setRotation(LeftSideburn, 0F, 0.5235988F, 0F);
         */

        this.RightSideburn = new MoCModelPart(this, 0, 32);
        this.RightSideburn.addBox(-3F, -2F, -2F, 3, 4, 4);
        this.RightSideburn.setRotationPoint(-2.5F, 0.5F, -3.2F);
        setRotation(this.RightSideburn, 0F, -0.5235988F, 0F);
        this.Head.addChild(this.RightSideburn);

        this.LeftSideburn = new MoCModelPart(this, 0, 40);
        this.LeftSideburn.addBox(0F, -2F, -2F, 3, 4, 4);
        this.LeftSideburn.setRotationPoint(2.5F, 0.5F, -3.2F);
        setRotation(this.LeftSideburn, 0F, 0.5235988F, 0F);
        this.Head.addChild(this.LeftSideburn);

        this.Snout = new MoCModelPart(this, 24, 25);
        this.Snout.addBox(-1.5F, -0.5F, -10.5F, 3, 3, 4);
        this.Snout.setRotationPoint(0F, 17F, -4F);

        this.RightEar = new MoCModelPart(this, 24, 22);
        this.RightEar.addBox(-4F, -5.5F, -3.5F, 3, 2, 1);
        this.RightEar.setRotationPoint(0F, 17F, -4F);

        this.LeftEar = new MoCModelPart(this, 24, 18);
        this.LeftEar.addBox(1F, -5.5F, -3.5F, 3, 2, 1);
        this.LeftEar.setRotationPoint(0F, 17F, -4F);

        this.RightRearFoot = new MoCModelPart(this, 46, 0);
        this.RightRearFoot.addBox(-5F, 5F, -2F, 3, 1, 3);
        this.RightRearFoot.setRotationPoint(0F, 18F, 4F);

        this.Neck = new MoCModelPart(this, 46, 4);
        this.Neck.addBox(-2.5F, -2F, -3F, 5, 4, 3);
        this.Neck.setRotationPoint(0F, 17F, -4F);
        setRotation(this.Neck, -0.4461433F, 0F, 0F);

        this.Body = new MoCModelPart(this, 0, 0);
        this.Body.addBox(-3F, 0F, -3F, 6, 6, 12);
        this.Body.setRotationPoint(0F, 15F, -2F);

        this.TailA = new MoCModelPart(this, 0, 3);
        this.TailA.addBox(-1.5F, -6F, -1.5F, 3, 6, 3);
        this.TailA.setRotationPoint(0F, 16.5F, 6.5F);
        setRotation(this.TailA, -2.024582F, 0F, 0F);

        this.TailB = new MoCModelPart(this, 24, 3);
        this.TailB.addBox(-1.5F, -11F, 0.3F, 3, 6, 3);
        this.TailB.setRotationPoint(0F, 16.5F, 6.5F);
        setRotation(this.TailB, -1.689974F, 0F, 0F);

        this.RightFrontLegA = new MoCModelPart(this, 36, 0);
        this.RightFrontLegA.addBox(-4F, -1F, -1F, 2, 5, 3);
        this.RightFrontLegA.setRotationPoint(0F, 18F, -4F);
        setRotation(this.RightFrontLegA, 0.5205006F, 0F, 0F);

        this.RightFrontLegB = new MoCModelPart(this, 46, 11);
        this.RightFrontLegB.addBox(-3.5F, 1F, 2F, 2, 4, 2);
        this.RightFrontLegB.setRotationPoint(0F, 18F, -4F);
        setRotation(this.RightFrontLegB, -0.3717861F, 0F, 0F);

        this.RightFrontFoot = new MoCModelPart(this, 46, 0);
        this.RightFrontFoot.addBox(-4F, 5F, -1F, 3, 1, 3);
        this.RightFrontFoot.setRotationPoint(0F, 18F, -4F);

        this.LeftFrontLegA = new MoCModelPart(this, 36, 8);
        this.LeftFrontLegA.addBox(2F, -1F, -1F, 2, 5, 3);
        this.LeftFrontLegA.setRotationPoint(0F, 18F, -4F);
        setRotation(this.LeftFrontLegA, 0.5205006F, 0F, 0F);

        this.LeftFrontLegB = new MoCModelPart(this, 54, 11);
        this.LeftFrontLegB.addBox(1.5F, 1F, 2F, 2, 4, 2);
        this.LeftFrontLegB.setRotationPoint(0F, 18F, -4F);
        setRotation(this.LeftFrontLegB, -0.3717861F, 0F, 0F);

        this.LeftFrontFoot = new MoCModelPart(this, 46, 0);
        this.LeftFrontFoot.addBox(1F, 5F, -1F, 3, 1, 3);
        this.LeftFrontFoot.setRotationPoint(0F, 18F, -4F);

        this.RightRearLegA = new MoCModelPart(this, 12, 18);
        this.RightRearLegA.addBox(-5F, -2F, -3F, 2, 5, 4);
        this.RightRearLegA.setRotationPoint(0F, 18F, 4F);
        setRotation(this.RightRearLegA, 0.9294653F, 0F, 0F);

        this.RightRearLegB = new MoCModelPart(this, 0, 27);
        this.RightRearLegB.addBox(-4.5F, 2F, -5F, 2, 2, 3);
        this.RightRearLegB.setRotationPoint(0F, 18F, 4F);
        setRotation(this.RightRearLegB, 0.9294653F, 0F, 0F);

        this.LeftRearLegB = new MoCModelPart(this, 10, 27);
        this.LeftRearLegB.addBox(2.5F, 2F, -5F, 2, 2, 3);
        this.LeftRearLegB.setRotationPoint(0F, 18F, 4F);
        setRotation(this.LeftRearLegB, 0.9294653F, 0F, 0F);

        this.LeftRearLegA = new MoCModelPart(this, 0, 18);
        this.LeftRearLegA.addBox(3F, -2F, -3F, 2, 5, 4);
        this.LeftRearLegA.setRotationPoint(0F, 18F, 4F);
        setRotation(this.LeftRearLegA, 0.9294653F, 0F, 0F);

        this.LeftRearFoot = new MoCModelPart(this, 46, 0);
        this.LeftRearFoot.addBox(2F, 5F, -2F, 3, 1, 3);
        this.LeftRearFoot.setRotationPoint(0F, 18F, 4F);

    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        setRotationAngles(f, f1, f2, f3, f4, f5);
        this.Head.render(f5);
        this.Snout.render(f5);
        this.RightEar.render(f5);
        this.LeftEar.render(f5);
        //LeftSideburn.render(f5);
        //RightSideburn.renderWithRotation(f5);
        this.RightRearFoot.render(f5);
        this.Neck.render(f5);
        this.Body.render(f5);
        this.TailA.render(f5);
        this.TailB.render(f5);
        this.RightFrontLegA.render(f5);
        this.RightFrontLegB.render(f5);
        this.RightFrontFoot.render(f5);
        this.LeftFrontLegA.render(f5);
        this.LeftFrontLegB.render(f5);
        this.LeftFrontFoot.render(f5);
        this.RightRearLegA.render(f5);
        this.RightRearLegB.render(f5);
        this.LeftRearLegB.render(f5);
        this.LeftRearLegA.render(f5);
        this.LeftRearFoot.render(f5);
    }

    private void setRotation(MoCModelPart model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5) {
        this.Head.rotateAngleY = f3 / 57.29578F;
        this.Head.rotateAngleX = f4 / 57.29578F;
        this.Snout.rotateAngleY = this.Head.rotateAngleY;
        this.Snout.rotateAngleX = this.Head.rotateAngleX;
        this.RightEar.rotateAngleX = this.Head.rotateAngleX;
        this.RightEar.rotateAngleY = this.Head.rotateAngleY;
        this.LeftEar.rotateAngleX = this.Head.rotateAngleX;
        this.LeftEar.rotateAngleY = this.Head.rotateAngleY;
        //RightSideburn.rotateAngleX = Head.rotateAngleX;
        //RightSideburn.rotateAngleY = (-30F/radianF) + Head.rotateAngleY;
        //LeftSideburn.rotateAngleX = Head.rotateAngleX;
        //LeftSideburn.rotateAngleY = (30F/radianF) + Head.rotateAngleY;

        float RLegXRot = Mth.cos((f * 1.0F) + 3.141593F) * 0.8F * f1;
        float LLegXRot = Mth.cos(f * 1.0F) * 0.8F * f1;

        this.RightFrontLegA.rotateAngleX = (30F / this.radianF) + RLegXRot;
        this.LeftFrontLegA.rotateAngleX = (30F / this.radianF) + LLegXRot;
        this.RightRearLegA.rotateAngleX = (53F / this.radianF) + LLegXRot;
        this.LeftRearLegA.rotateAngleX = (53F / this.radianF) + RLegXRot;

        this.RightFrontLegB.rotateAngleX = (-21F / this.radianF) + RLegXRot;
        this.RightFrontFoot.rotateAngleX = RLegXRot;
        this.LeftFrontLegB.rotateAngleX = (-21F / this.radianF) + LLegXRot;
        this.LeftFrontFoot.rotateAngleX = LLegXRot;

        this.RightRearLegB.rotateAngleX = (53F / this.radianF) + LLegXRot;
        this.RightRearFoot.rotateAngleX = LLegXRot;
        this.LeftRearLegB.rotateAngleX = (53F / this.radianF) + RLegXRot;
        this.LeftRearFoot.rotateAngleX = RLegXRot;

        this.TailA.rotateAngleY = Mth.cos(f * 0.6662F) * 0.7F * f1;
        this.TailB.rotateAngleY = this.TailA.rotateAngleY;
    }
}
