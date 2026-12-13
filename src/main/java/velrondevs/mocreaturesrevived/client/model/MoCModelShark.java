package velrondevs.mocreaturesrevived.client.model;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

public class MoCModelShark<T extends Entity> extends MoCModel<T> {

    public MoCModelPart LHead;

    public MoCModelPart RHead;

    public MoCModelPart UHead;

    public MoCModelPart DHead;

    public MoCModelPart RTail;

    public MoCModelPart LTail;

    public MoCModelPart PTail;

    public MoCModelPart Body;

    public MoCModelPart UpperFin;

    public MoCModelPart UpperTailFin;

    public MoCModelPart LowerTailFin;

    public MoCModelPart RightFin;

    public MoCModelPart LeftFin;

    public MoCModelShark() {
        this.Body = new MoCModelPart(this, 6, 6);
        this.Body.addBox(0.0F, 0.0F, 0.0F, 6, 8, 18, 0.0F);
        this.Body.setRotationPoint(-4F, 17F, -10F);
        this.UHead = new MoCModelPart(this, 0, 0);
        this.UHead.addBox(0.0F, 0.0F, 0.0F, 5, 2, 8, 0.0F);
        this.UHead.setRotationPoint(-3.5F, 21F, -16.5F);
        this.UHead.rotateAngleX = 0.5235988F;
        this.DHead = new MoCModelPart(this, 44, 0);
        this.DHead.addBox(0.0F, 0.0F, 0.0F, 5, 2, 5, 0.0F);
        this.DHead.setRotationPoint(-3.5F, 21.5F, -13.5F);
        this.DHead.rotateAngleX = -0.261799F;
        this.RHead = new MoCModelPart(this, 0, 3);
        this.RHead.addBox(0.0F, 0.0F, 0.0F, 1, 6, 6, 0.0F);
        this.RHead.setRotationPoint(-3.45F, 21.3F, -13.85F);
        this.RHead.rotateAngleX = 0.7853981F;
        this.LHead = new MoCModelPart(this, 0, 3);
        this.LHead.addBox(0.0F, 0.0F, 0.0F, 1, 6, 6, 0.0F);
        this.LHead.setRotationPoint(0.45F, 21.3F, -13.8F);
        this.LHead.rotateAngleX = 0.7853981F;
        this.PTail = new MoCModelPart(this, 36, 8);
        this.PTail.addBox(0.0F, 0.0F, 0.0F, 4, 6, 10, 0.0F);
        this.PTail.setRotationPoint(-3F, 18F, 8F);
        this.UpperFin = new MoCModelPart(this, 6, 12);
        this.UpperFin.addBox(0.0F, 0.0F, 0.0F, 1, 4, 8, 0.0F);
        this.UpperFin.setRotationPoint(-1.5F, 17F, -1F);
        this.UpperFin.rotateAngleX = 0.7853981F;
        this.UpperTailFin = new MoCModelPart(this, 6, 12);
        this.UpperTailFin.addBox(0.0F, 0.0F, 0.0F, 1, 4, 8, 0.0F);
        this.UpperTailFin.setRotationPoint(-1.5F, 18F, 16F);
        this.UpperTailFin.rotateAngleX = 0.5235988F;
        this.LowerTailFin = new MoCModelPart(this, 8, 14);
        this.LowerTailFin.addBox(0.0F, 0.0F, 0.0F, 1, 4, 6, 0.0F);
        this.LowerTailFin.setRotationPoint(-1.5F, 21F, 18F);
        this.LowerTailFin.rotateAngleX = -0.7853981F;
        this.LeftFin = new MoCModelPart(this, 18, 0);
        this.LeftFin.addBox(0.0F, 0.0F, 0.0F, 8, 1, 4, 0.0F);
        this.LeftFin.setRotationPoint(2.0F, 24F, -5F);
        this.LeftFin.rotateAngleY = -0.5235988F;
        this.LeftFin.rotateAngleZ = 0.5235988F;
        this.RightFin = new MoCModelPart(this, 18, 0);
        this.RightFin.addBox(0.0F, 0.0F, 0.0F, 8, 1, 4, 0.0F);
        this.RightFin.setRotationPoint(-10F, 27.5F, -1F);
        this.RightFin.rotateAngleY = 0.5235988F;
        this.RightFin.rotateAngleZ = -0.5235988F;
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        setRotationAngles(f, f1, f2, f3, f4, f5);
        this.Body.render(f5);
        this.PTail.render(f5);
        this.UHead.render(f5);
        this.DHead.render(f5);
        this.RHead.render(f5);
        this.LHead.render(f5);
        this.UpperFin.render(f5);
        this.UpperTailFin.render(f5);
        this.LowerTailFin.render(f5);
        this.LeftFin.render(f5);
        this.RightFin.render(f5);
    }

    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5) {
        this.UpperTailFin.rotateAngleY = Mth.cos(f * 0.6662F) * f1;
        this.LowerTailFin.rotateAngleY = Mth.cos(f * 0.6662F) * f1;
    }
}
