package velrondevs.mocreaturesrevived.client.model;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityMiniGolem;

public class MoCModelMiniGolem<T extends Entity> extends MoCModel<T> {

    MoCModelPart Head;
    MoCModelPart HeadRed;
    MoCModelPart Body;
    MoCModelPart BodyRed;
    MoCModelPart LeftShoulder;
    MoCModelPart LeftArm;
    MoCModelPart LeftArmRingA;
    MoCModelPart LeftArmRingB;
    MoCModelPart RightShoulder;
    MoCModelPart RightArm;
    MoCModelPart RightArmRingA;
    MoCModelPart RightArmRingB;
    MoCModelPart RightLeg;
    MoCModelPart RightFoot;
    MoCModelPart LeftLeg;
    MoCModelPart LeftFoot;

    private float radianF = 57.29578F;

    public MoCModelMiniGolem() {
        this.textureWidth = 64;
        this.textureHeight = 64;

        this.Head = new MoCModelPart(this, 30, 0);
        this.Head.addBox(-3F, -3F, -3F, 6, 3, 6);
        this.Head.setRotationPoint(0F, 8F, 0F);
        setRotation(this.Head, 0F, -0.7853982F, 0F);

        this.HeadRed = new MoCModelPart(this, 30, 29);
        this.HeadRed.addBox(-3F, -3F, -3F, 6, 3, 6);
        this.HeadRed.setRotationPoint(0F, 8F, 0F);
        setRotation(this.HeadRed, 0F, -0.7853982F, 0F);

        this.Body = new MoCModelPart(this, 0, 0);
        this.Body.addBox(-5F, -10F, -5F, 10, 10, 10);
        this.Body.setRotationPoint(0F, 18F, 0F);

        this.BodyRed = new MoCModelPart(this, 0, 28);
        this.BodyRed.addBox(-5F, -10F, -5F, 10, 10, 10);
        this.BodyRed.setRotationPoint(0F, 18F, 0F);

        this.LeftShoulder = new MoCModelPart(this, 0, 4);
        this.LeftShoulder.addBox(0F, -1F, -1F, 1, 2, 2);
        this.LeftShoulder.setRotationPoint(5F, 11F, 0F);

        this.LeftArm = new MoCModelPart(this, 0, 48);
        this.LeftArm.addBox(1F, -2F, -2F, 4, 12, 4);
        this.LeftArm.setRotationPoint(5F, 11F, 0F);

        this.LeftArmRingA = new MoCModelPart(this, 20, 20);
        this.LeftArmRingA.addBox(0.5F, 1F, -2.5F, 5, 3, 5);
        this.LeftArmRingA.setRotationPoint(5F, 11F, 0F);

        this.LeftArmRingB = new MoCModelPart(this, 20, 20);
        this.LeftArmRingB.addBox(0.5F, 5F, -2.5F, 5, 3, 5);
        this.LeftArmRingB.setRotationPoint(5F, 11F, 0F);

        this.RightShoulder = new MoCModelPart(this, 0, 0);
        this.RightShoulder.addBox(-1F, -1F, -1F, 1, 2, 2);
        this.RightShoulder.setRotationPoint(-5F, 11F, 0F);

        this.RightArm = new MoCModelPart(this, 16, 48);
        this.RightArm.addBox(-5F, -2F, -2F, 4, 12, 4);
        this.RightArm.setRotationPoint(-5F, 11F, 0F);

        this.RightArmRingA = new MoCModelPart(this, 0, 20);
        this.RightArmRingA.addBox(-5.5F, 1F, -2.5F, 5, 3, 5);
        this.RightArmRingA.setRotationPoint(-5F, 11F, 0F);

        this.RightArmRingB = new MoCModelPart(this, 0, 20);
        this.RightArmRingB.addBox(-5.5F, 5F, -2.5F, 5, 3, 5);
        this.RightArmRingB.setRotationPoint(-5F, 11F, 0F);

        this.RightLeg = new MoCModelPart(this, 40, 9);
        this.RightLeg.addBox(-2.5F, 0F, -2F, 4, 6, 4);
        this.RightLeg.setRotationPoint(-2F, 18F, 0F);

        this.RightFoot = new MoCModelPart(this, 15, 22);
        this.RightFoot.addBox(-2.5F, 5F, -3F, 4, 1, 1);
        this.RightFoot.setRotationPoint(-2F, 18F, 0F);

        this.LeftLeg = new MoCModelPart(this, 40, 19);
        this.LeftLeg.addBox(-1.5F, 0F, -2F, 4, 6, 4);
        this.LeftLeg.setRotationPoint(2F, 18F, 0F);

        this.LeftFoot = new MoCModelPart(this, 15, 20);
        this.LeftFoot.addBox(-1.5F, 5F, -3F, 4, 1, 1);
        this.LeftFoot.setRotationPoint(2F, 18F, 0F);

    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);

        MoCEntityMiniGolem minigolem = (MoCEntityMiniGolem) entity;
        boolean angry = minigolem.getIsAngry();
        boolean hasRock = minigolem.getHasRock();

        setRotationAngles(f, f1, f2, f3, f4, f5, hasRock);

        if (angry) {
            this.HeadRed.render(f5);
            this.BodyRed.render(f5);
        } else {
            this.Head.render(f5);
            this.Body.render(f5);
        }

        this.LeftShoulder.render(f5);
        this.LeftArm.render(f5);
        this.LeftArmRingA.render(f5);
        this.LeftArmRingB.render(f5);
        this.RightShoulder.render(f5);
        this.RightArm.render(f5);
        this.RightArmRingA.render(f5);
        this.RightArmRingB.render(f5);
        this.RightLeg.render(f5);
        this.RightFoot.render(f5);
        this.LeftLeg.render(f5);
        this.LeftFoot.render(f5);
    }

    private void setRotation(MoCModelPart model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, boolean hasRock) {
        float hRotY = f3 / 57.29578F;
        float RLegXRot = Mth.cos((f * 0.6662F) + 3.141593F) * 0.8F * f1;
        float LLegXRot = Mth.cos(f * 0.6662F) * 0.8F * f1;

        this.RightLeg.rotateAngleX = RLegXRot;
        this.RightFoot.rotateAngleX = RLegXRot;
        this.LeftLeg.rotateAngleX = LLegXRot;
        this.LeftFoot.rotateAngleX = LLegXRot;

        this.Head.rotateAngleY = -0.7853982F + hRotY;
        this.HeadRed.rotateAngleY = -0.7853982F + hRotY;

        if (hasRock) {
            this.LeftShoulder.rotateAngleZ = 0F;
            this.LeftShoulder.rotateAngleX = -180F / this.radianF;
            this.RightShoulder.rotateAngleZ = 0F;
            this.RightShoulder.rotateAngleX = -180F / this.radianF;
        } else {
            this.LeftShoulder.rotateAngleZ = (Mth.cos(f2 * 0.09F) * 0.05F) - 0.05F;
            this.LeftShoulder.rotateAngleX = RLegXRot;
            this.RightShoulder.rotateAngleZ = -(Mth.cos(f2 * 0.09F) * 0.05F) + 0.05F;
            this.RightShoulder.rotateAngleX = LLegXRot;
        }

        this.RightArm.rotateAngleX = this.RightArmRingA.rotateAngleX = this.RightArmRingB.rotateAngleX = this.RightShoulder.rotateAngleX;
        this.RightArm.rotateAngleZ = this.RightArmRingA.rotateAngleZ = this.RightArmRingB.rotateAngleZ = this.RightShoulder.rotateAngleZ;

        this.LeftArm.rotateAngleX = this.LeftArmRingA.rotateAngleX = this.LeftArmRingB.rotateAngleX = this.LeftShoulder.rotateAngleX;
        this.LeftArm.rotateAngleZ = this.LeftArmRingA.rotateAngleZ = this.LeftArmRingB.rotateAngleZ = this.LeftShoulder.rotateAngleZ;

        //super.setRotationAngles(f, f1, f2, f3, f4, f5);
    }

}
