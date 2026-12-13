package velrondevs.mocreaturesrevived.client.model;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import velrondevs.mocreaturesrevived.entity.aquatic.MoCEntityRay;

public class MoCModelRay<T extends Entity> extends MoCModel<T> {

    public MoCModelRay() {
        this.textureWidth = 64;
        this.textureHeight = 32;

        this.Body = new MoCModelPart(this, 26, 0);
        this.Body.addBox(-4F, -1F, 0F, 8, 2, 11);
        this.Body.setRotationPoint(0F, 22F, -5F);

        this.Right = new MoCModelPart(this, 10, 26);
        this.Right.addBox(-0.5F, -1F, -4F, 1, 2, 4);
        this.Right.setRotationPoint(-3F, 22F, -4.8F);

        this.Left = new MoCModelPart(this, 0, 26);
        this.Left.addBox(-0.5F, -1F, -4F, 1, 2, 4);
        this.Left.setRotationPoint(3F, 22F, -4.8F);

        this.BodyU = new MoCModelPart(this, 0, 11);
        this.BodyU.addBox(-3F, -1F, 0F, 6, 1, 8);
        this.BodyU.setRotationPoint(0F, 21F, -4F);

        this.Tail = new MoCModelPart(this, 30, 15);
        this.Tail.addBox(-0.5F, -0.5F, 1F, 1, 1, 16);
        this.Tail.setRotationPoint(0F, 22F, 8F);

        this.BodyTail = new MoCModelPart(this, 0, 20);
        this.BodyTail.addBox(-1.8F, -0.5F, -3.2F, 5, 1, 5);
        this.BodyTail.setRotationPoint(0F, 22F, 7F);
        setRotation(this.BodyTail, 0F, 1F, 0F);

        this.RWingA = new MoCModelPart(this, 0, 0);
        this.RWingA.addBox(-3F, -0.5F, -5F, 3, 1, 10);
        this.RWingA.setRotationPoint(-4F, 22F, 1F);

        this.RWingB = new MoCModelPart(this, 2, 2);
        this.RWingB.addBox(-6F, -0.5F, -4F, 3, 1, 8);
        this.RWingB.setRotationPoint(-4F, 22F, 1F);

        this.RWingC = new MoCModelPart(this, 5, 4);
        this.RWingC.addBox(-8F, -0.5F, -3F, 2, 1, 6);
        this.RWingC.setRotationPoint(-4F, 22F, 1F);

        this.RWingD = new MoCModelPart(this, 6, 5);
        this.RWingD.addBox(-10F, -0.5F, -2.5F, 2, 1, 5);
        this.RWingD.setRotationPoint(-4F, 22F, 1F);

        this.RWingE = new MoCModelPart(this, 7, 6);
        this.RWingE.addBox(-12F, -0.5F, -2F, 2, 1, 4);
        this.RWingE.setRotationPoint(-4F, 22F, 1F);

        this.RWingF = new MoCModelPart(this, 8, 7);
        this.RWingF.addBox(-14F, -0.5F, -1.5F, 2, 1, 3);
        this.RWingF.setRotationPoint(-4F, 22F, 1F);

        this.RWingG = new MoCModelPart(this, 9, 8);
        this.RWingG.addBox(-16F, -0.5F, -1F, 2, 1, 2);
        this.RWingG.setRotationPoint(-4F, 22F, 1F);

        this.LWingA = new MoCModelPart(this, 0, 0);
        this.LWingA.addBox(0F, -0.5F, -5F, 3, 1, 10);
        this.LWingA.setRotationPoint(4F, 22F, 1F);
        this.LWingA.mirror = true;

        this.LWingB = new MoCModelPart(this, 2, 2);
        this.LWingB.addBox(3F, -0.5F, -4F, 3, 1, 8);
        this.LWingB.setRotationPoint(4F, 22F, 1F);
        this.LWingB.mirror = true;

        this.LWingC = new MoCModelPart(this, 5, 4);
        this.LWingC.addBox(6F, -0.5F, -3F, 2, 1, 6);
        this.LWingC.setRotationPoint(4F, 22F, 1F);
        this.LWingC.mirror = true;

        this.LWingD = new MoCModelPart(this, 6, 5);
        this.LWingD.addBox(8F, -0.5F, -2.5F, 2, 1, 5);
        this.LWingD.setRotationPoint(4F, 22F, 1F);
        this.LWingD.mirror = true;

        this.LWingE = new MoCModelPart(this, 7, 6);
        this.LWingE.addBox(10F, -0.5F, -2F, 2, 1, 4);
        this.LWingE.setRotationPoint(4F, 22F, 1F);
        this.LWingE.mirror = true;

        this.LWingF = new MoCModelPart(this, 8, 7);
        this.LWingF.addBox(12F, -0.5F, -1.5F, 2, 1, 3);
        this.LWingF.setRotationPoint(4F, 22F, 1F);
        this.LWingF.mirror = true;

        this.LWingG = new MoCModelPart(this, 9, 8);
        this.LWingG.addBox(14F, -0.5F, -1F, 2, 1, 2);
        this.LWingG.setRotationPoint(4F, 22F, 1F);
        this.LWingG.mirror = true;

        this.LEye = new MoCModelPart(this, 0, 0);
        this.LEye.addBox(-3F, -2F, 1F, 1, 1, 2);
        this.LEye.setRotationPoint(0F, 21F, -4F);

        this.REye = new MoCModelPart(this, 0, 3);
        this.REye.addBox(2F, -2F, 1F, 1, 1, 2);
        this.REye.setRotationPoint(0F, 21F, -4F);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        MoCEntityRay ray = (MoCEntityRay) entity;
        this.attacking = ray.isPoisoning();
        this.isMantaRay = ray.isMantaRay();

        setRotationAngles(f, f1, f2, f3, f4, f5);
        this.Tail.render(f5);
        this.Body.render(f5);
        this.BodyU.render(f5);
        this.BodyTail.render(f5);

        this.RWingA.render(f5);
        this.RWingB.render(f5);

        this.LWingA.render(f5);
        this.LWingB.render(f5);

        if (this.isMantaRay) {
            this.Right.render(f5);
            this.Left.render(f5);
            this.RWingC.render(f5);
            this.LWingC.render(f5);

            this.RWingD.render(f5);
            this.RWingE.render(f5);
            this.RWingF.render(f5);
            this.RWingG.render(f5);
            this.LWingD.render(f5);
            this.LWingE.render(f5);
            this.LWingF.render(f5);
            this.LWingG.render(f5);
        } else {
            this.REye.render(f5);
            this.LEye.render(f5);
        }
    }

    private void setRotation(MoCModelPart model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5) {
        //super.setRotationAngles(f, f1, f2, f3, f4, f5);
        float rotF = Mth.cos(f * 0.6662F) * 1.5F * f1;
        float f6 = 20F;
        this.Tail.rotateAngleY = Mth.cos(f * 0.6662F) * 0.7F * f1;
        this.RWingA.rotateAngleZ = rotF;
        this.LWingA.rotateAngleZ = -rotF;
        rotF += (rotF / f6);
        this.RWingB.rotateAngleZ = rotF;
        this.LWingB.rotateAngleZ = -rotF;
        rotF += (rotF / f6);

        this.RWingC.rotateAngleZ = rotF;
        this.LWingC.rotateAngleZ = -rotF;
        rotF += (rotF / f6);

        this.RWingD.rotateAngleZ = rotF;
        this.LWingD.rotateAngleZ = -rotF;
        rotF += (rotF / f6);

        this.RWingE.rotateAngleZ = rotF;
        this.LWingE.rotateAngleZ = -rotF;
        rotF += (rotF / f6);

        this.RWingF.rotateAngleZ = rotF;
        this.LWingF.rotateAngleZ = -rotF;
        rotF += (rotF / f6);

        this.RWingG.rotateAngleZ = rotF;
        this.LWingG.rotateAngleZ = -rotF;

        if (this.attacking) {
            this.Tail.rotateAngleX = 0.5F;
        } else {
            this.Tail.rotateAngleX = 0F;
        }

    }

    //public int typeInt;
    public boolean isMantaRay;
    public boolean attacking;
    MoCModelPart Tail;
    MoCModelPart Body;
    MoCModelPart Right;
    MoCModelPart Left;
    MoCModelPart BodyU;
    MoCModelPart RWingA;
    MoCModelPart RWingB;
    MoCModelPart RWingC;
    MoCModelPart RWingD;
    MoCModelPart RWingE;
    MoCModelPart RWingF;
    MoCModelPart BodyTail;
    MoCModelPart RWingG;
    MoCModelPart LWingA;
    MoCModelPart LWingB;
    MoCModelPart LWingC;
    MoCModelPart LWingD;
    MoCModelPart LWingE;
    MoCModelPart LWingF;
    MoCModelPart LWingG;
    MoCModelPart LEye;
    MoCModelPart REye;
}
