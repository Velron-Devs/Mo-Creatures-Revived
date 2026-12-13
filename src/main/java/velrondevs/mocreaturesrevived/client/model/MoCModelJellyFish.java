package velrondevs.mocreaturesrevived.client.model;

import net.minecraft.world.entity.Entity;
import velrondevs.mocreaturesrevived.entity.aquatic.MoCEntityJellyFish;

public class MoCModelJellyFish<T extends Entity> extends MoCModel<T> {

    public MoCModelJellyFish() {
        this.textureWidth = 64;
        this.textureHeight = 16;

        this.Top = new MoCModelPart(this, 0, 10);
        this.Top.addBox(-2.5F, 0F, -2.5F, 5, 1, 5);
        this.Top.setRotationPoint(0F, 11F, 0F);

        this.Head = new MoCModelPart(this, 0, 0);
        this.Head.addBox(-4F, 0F, -4F, 8, 2, 8);
        this.Head.setRotationPoint(0F, 12F, 0F);

        this.HeadSmall = new MoCModelPart(this, 24, 0);
        this.HeadSmall.addBox(-2F, 0F, -2F, 4, 3, 4);
        this.HeadSmall.setRotationPoint(0F, 12.5F, 0F);

        this.Body = new MoCModelPart(this, 36, 0);
        this.Body.addBox(-3.5F, 0F, -3.5F, 7, 7, 7);
        this.Body.setRotationPoint(0F, 13.8F, 0F);

        this.BodyCenter = new MoCModelPart(this, 0, 0);
        this.BodyCenter.addBox(-1F, 0F, -1F, 2, 3, 2);
        this.BodyCenter.setRotationPoint(0F, 15.5F, 0F);

        this.BodyBottom = new MoCModelPart(this, 20, 10);
        this.BodyBottom.addBox(-2F, 0F, -2F, 4, 2, 4);
        this.BodyBottom.setRotationPoint(0F, 18.3F, 0F);

        this.Side1 = new MoCModelPart(this, 20, 10);
        this.Side1.addBox(-2F, 5F, 0F, 4, 2, 4);
        this.Side1.setRotationPoint(0F, 12.5F, 0F);
        setRotation(this.Side1, -0.7679449F, 0F, 0F);

        this.Side2 = new MoCModelPart(this, 20, 10);
        this.Side2.addBox(-4F, 5F, -2F, 4, 2, 4);
        this.Side2.setRotationPoint(0F, 12.5F, 0F);
        setRotation(this.Side2, 0F, 0F, -0.7679449F);

        this.Side3 = new MoCModelPart(this, 20, 10);
        this.Side3.addBox(0F, 5F, -2F, 4, 2, 4);
        this.Side3.setRotationPoint(0F, 12.5F, 0F);
        setRotation(this.Side3, 0F, 0F, 0.7679449F);

        this.Side4 = new MoCModelPart(this, 20, 10);
        this.Side4.addBox(-2F, 5F, -4F, 4, 2, 4);
        this.Side4.setRotationPoint(0F, 12.5F, 0F);
        setRotation(this.Side4, 0.7679449F, 0F, 0F);

        this.LegSmall1 = new MoCModelPart(this, 60, 2);
        this.LegSmall1.addBox(-1F, 0F, -1F, 1, 3, 1);
        this.LegSmall1.setRotationPoint(0F, 18.5F, 0F);

        this.LegC1 = new MoCModelPart(this, 15, 10);
        this.LegC1.addBox(-1F, 0F, -1F, 1, 4, 1);
        this.LegC1.setRotationPoint(-0.5F, 15.5F, -0.5F);
        setRotation(this.LegC1, -0.2602503F, 0F, 0.1487144F);

        this.LegC2 = new MoCModelPart(this, 15, 10);
        this.LegC2.addBox(-1F, 0F, 0F, 1, 4, 1);
        this.LegC2.setRotationPoint(0.5F, 15.5F, -0.5F);
        setRotation(this.LegC2, 0.1487144F, 1.747395F, 0F);

        this.LegC3 = new MoCModelPart(this, 15, 10);
        this.LegC3.addBox(-1F, 0F, 0F, 1, 4, 1);
        this.LegC3.setRotationPoint(-0.5F, 15.5F, 0.5F);
        setRotation(this.LegC3, 0.1115358F, 0.3717861F, 0.2230717F);

        this.Leg1 = new MoCModelPart(this, 0, 10);
        this.Leg1.addBox(-0.5F, 0F, -0.5F, 1, 4, 1);
        this.Leg1.setRotationPoint(0F, 20F, 2.5F);

        this.Leg2 = new MoCModelPart(this, 0, 10);
        this.Leg2.addBox(-0.5F, 0F, -0.5F, 1, 4, 1);
        this.Leg2.setRotationPoint(0F, 20F, -2.5F);

        this.Leg3 = new MoCModelPart(this, 0, 10);
        this.Leg3.addBox(-0.5F, 0F, -0.5F, 1, 4, 1);
        this.Leg3.setRotationPoint(2.5F, 20F, 0F);

        this.Leg4 = new MoCModelPart(this, 0, 10);
        this.Leg4.addBox(-0.5F, 0F, -0.5F, 1, 4, 1);
        this.Leg4.setRotationPoint(-2.5F, 20F, 0F);

        this.Leg5 = new MoCModelPart(this, 0, 10);
        this.Leg5.addBox(-0.5F, 0F, -0.5F, 1, 4, 1);
        this.Leg5.setRotationPoint(2F, 20F, 2F);
        setRotation(this.Leg5, 0F, 0.7853982F, 0F);

        this.Leg6 = new MoCModelPart(this, 0, 10);
        this.Leg6.addBox(-0.5F, 0F, -0.5F, 1, 4, 1);
        this.Leg6.setRotationPoint(2F, 20F, -2F);
        setRotation(this.Leg6, 0F, 0.7853982F, 0F);

        this.Leg7 = new MoCModelPart(this, 0, 10);
        this.Leg7.addBox(-0.5F, 0F, -0.5F, 1, 4, 1);
        this.Leg7.setRotationPoint(-2F, 20F, -2F);
        setRotation(this.Leg7, 0F, 0.7853982F, 0F);

        this.Leg8 = new MoCModelPart(this, 60, 0);
        this.Leg8.addBox(0F, 0F, 0F, 1, 5, 1);
        this.Leg8.setRotationPoint(0F, 18.5F, 0F);

        this.Leg9 = new MoCModelPart(this, 0, 10);
        this.Leg9.addBox(-0.5F, 0F, -0.5F, 1, 4, 1);
        this.Leg9.setRotationPoint(-2F, 20F, 2F);
        setRotation(this.Leg9, 0F, 0.7853982F, 0F);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        setRotationAngles(f, f1, f2, f3, f4, f5);
        /* Disable until transparency issues with players are fixed
        MoCEntityJellyFish jellyfish = (MoCEntityJellyFish) entity;
        boolean glowing = jellyfish.isGlowing();
        boolean outOfWater = !jellyfish.isInWater();
        glPushMatrix();

        if (outOfWater) {
            glTranslatef(0F, 0.6F, -0.3F);
        } else {
            glTranslatef(0F, 0.2F, 0F);

            //glRotatef((float) (f1 * -60D), -1F, 0.0F, 0.0F);

        }*/
        //GL11.glEnable(3042 /* GL_BLEND */);
        /*if (!glowing || outOfWater) {
            float transparency = 0.7F;
            glColor4f(0.8F, 0.8F, 0.8F, transparency);
        } else {
        }*/
        this.Top.render(f5);
        this.Head.render(f5);
        this.HeadSmall.render(f5);
        this.Body.render(f5);
        this.BodyCenter.render(f5);
        this.BodyBottom.render(f5);
        this.Side1.render(f5);
        this.Side2.render(f5);
        this.Side3.render(f5);
        this.Side4.render(f5);
        this.LegSmall1.render(f5);
        this.LegC1.render(f5);
        this.LegC2.render(f5);
        this.LegC3.render(f5);
        this.Leg1.render(f5);
        this.Leg2.render(f5);
        this.Leg3.render(f5);
        this.Leg4.render(f5);
        this.Leg5.render(f5);
        this.Leg6.render(f5);
        this.Leg7.render(f5);
        this.Leg8.render(f5);
        this.Leg9.render(f5);

        //glResetColor();
        //glPopMatrix();
    }

    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5) {
        float f6 = f1 * 2.0F;
        if (f6 > 1.0F) {
            f6 = 1.0F;
        }

        this.LegSmall1.rotateAngleX = f6;
        this.LegC1.rotateAngleX = f6;
        this.LegC2.rotateAngleX = f6;
        this.LegC3.rotateAngleX = f6;
        this.Leg1.rotateAngleX = f6;
        this.Leg2.rotateAngleX = f6;
        this.Leg3.rotateAngleX = f6;
        this.Leg4.rotateAngleX = f6;
        this.Leg5.rotateAngleX = f6;
        this.Leg6.rotateAngleX = f6;
        this.Leg7.rotateAngleX = f6;
        this.Leg8.rotateAngleX = f6;
        this.Leg9.rotateAngleX = f6;
    }

    private void setRotation(MoCModelPart model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    MoCModelPart Top;
    MoCModelPart Head;
    MoCModelPart HeadSmall;
    MoCModelPart Body;
    MoCModelPart BodyCenter;
    MoCModelPart BodyBottom;
    MoCModelPart Side1;
    MoCModelPart Side2;
    MoCModelPart Side3;
    MoCModelPart Side4;
    MoCModelPart LegSmall1;
    MoCModelPart LegC1;
    MoCModelPart LegC2;
    MoCModelPart LegC3;
    MoCModelPart Leg1;
    MoCModelPart Leg2;
    MoCModelPart Leg3;
    MoCModelPart Leg4;
    MoCModelPart Leg5;
    MoCModelPart Leg6;
    MoCModelPart Leg7;
    MoCModelPart Leg8;
    MoCModelPart Leg9;
}
