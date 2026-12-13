package velrondevs.mocreaturesrevived.client.model;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

public class MoCModelRat<T extends Entity> extends MoCModel<T> {

    public MoCModelPart Head;

    public MoCModelPart EarR;

    public MoCModelPart EarL;

    public MoCModelPart WhiskerR;

    public MoCModelPart WhiskerL;

    public MoCModelPart Body;

    public MoCModelPart Tail;

    public MoCModelPart FrontL;

    public MoCModelPart FrontR;

    public MoCModelPart RearL;

    public MoCModelPart RearR;

    public MoCModelPart BodyF;

    public MoCModelRat() {
        this.Head = new MoCModelPart(this, 0, 0);
        this.Head.addBox(-1.5F, -1F, -6F, 3, 4, 6, 0.0F);
        this.Head.setRotationPoint(0.0F, 18F, -9F);
        this.EarR = new MoCModelPart(this, 16, 26);
        this.EarR.addBox(-3.5F, -3F, -2F, 3, 3, 1, 0.0F);
        this.EarR.setRotationPoint(0.0F, 18F, -9F);
        this.EarL = new MoCModelPart(this, 24, 26);
        this.EarL.addBox(0.5F, -3F, -2F, 3, 3, 1, 0.0F);
        this.EarL.setRotationPoint(0.0F, 18F, -9F);
        this.WhiskerR = new MoCModelPart(this, 24, 16);
        this.WhiskerR.addBox(-4.5F, -1F, -6F, 3, 3, 1, 0.0F);
        this.WhiskerR.setRotationPoint(0.0F, 18F, -9F);
        this.WhiskerL = new MoCModelPart(this, 24, 20);
        this.WhiskerL.addBox(1.5F, -1F, -6F, 3, 3, 1, 0.0F);
        this.WhiskerL.setRotationPoint(0.0F, 18F, -9F);
        this.Body = new MoCModelPart(this, 24, 0);
        this.Body.addBox(-4F, -3F, -3F, 8, 8, 8, 0.0F);
        this.Body.setRotationPoint(0.0F, 19F, 0.0F);
        this.Body.rotateAngleX = 1.570796F;
        this.Tail = new MoCModelPart(this, 56, 0);
        this.Tail.addBox(-1F, 0.0F, -1F, 2, 18, 2, 0.0F);
        this.Tail.setRotationPoint(0.0F, 19F, 5F);
        this.Tail.rotateAngleX = 1.570796F;
        this.FrontL = new MoCModelPart(this, 0, 18);
        this.FrontL.addBox(-2F, 0.0F, -3F, 2, 1, 4, 0.0F);
        this.FrontL.setRotationPoint(3F, 22F, -7F);
        this.FrontR = new MoCModelPart(this, 0, 18);
        this.FrontR.addBox(0.0F, 0.0F, -3F, 2, 1, 4, 0.0F);
        this.FrontR.setRotationPoint(-3F, 22F, -7F);
        this.RearL = new MoCModelPart(this, 0, 24);
        this.RearL.addBox(-2F, 0.0F, -4F, 2, 1, 5, 0.0F);
        this.RearL.setRotationPoint(4F, 22F, 2.0F);
        this.RearR = new MoCModelPart(this, 0, 24);
        this.RearR.addBox(0.0F, 0.0F, -4F, 2, 1, 5, 0.0F);
        this.RearR.setRotationPoint(-4F, 22F, 2.0F);
        this.BodyF = new MoCModelPart(this, 32, 16);
        this.BodyF.addBox(-3F, -3F, -7F, 6, 6, 6, 0.0F);
        this.BodyF.setRotationPoint(0.0F, 19F, -2F);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        setRotationAngles(f, f1, f2, f3, f4, f5);
        this.Head.render(f5);
        this.EarR.render(f5);
        this.EarL.render(f5);
        this.WhiskerR.render(f5);
        this.WhiskerL.render(f5);
        this.Body.render(f5);
        this.Tail.render(f5);
        this.FrontL.render(f5);
        this.FrontR.render(f5);
        this.RearL.render(f5);
        this.RearR.render(f5);
        this.BodyF.render(f5);
    }

    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5) {
        this.Head.rotateAngleX = -(f4 / 57.29578F);
        this.Head.rotateAngleY = f3 / 57.29578F;
        this.EarR.rotateAngleX = this.Head.rotateAngleX;
        this.EarR.rotateAngleY = this.Head.rotateAngleY;
        this.EarL.rotateAngleX = this.Head.rotateAngleX;
        this.EarL.rotateAngleY = this.Head.rotateAngleY;
        this.WhiskerR.rotateAngleX = this.Head.rotateAngleX;
        this.WhiskerR.rotateAngleY = this.Head.rotateAngleY;
        this.WhiskerL.rotateAngleX = this.Head.rotateAngleX;
        this.WhiskerL.rotateAngleY = this.Head.rotateAngleY;
        this.FrontL.rotateAngleX = Mth.cos(f * 0.6662F) * 0.6F * f1;
        this.RearL.rotateAngleX = Mth.cos((f * 0.6662F) + 3.141593F) * 0.8F * f1;
        this.RearR.rotateAngleX = Mth.cos(f * 0.6662F) * 0.6F * f1;
        this.FrontR.rotateAngleX = Mth.cos((f * 0.6662F) + 3.141593F) * 0.8F * f1;
        this.Tail.rotateAngleY = this.FrontL.rotateAngleX * 0.625F;
    }
}
