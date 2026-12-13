package velrondevs.mocreaturesrevived.client.model;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import velrondevs.mocreaturesrevived.entity.aquatic.MoCEntityFishy;

public class MoCModelFishy<T extends Entity> extends MoCModel<T> {

    public MoCModelPart Body;
    public MoCModelPart UpperFin;
    public MoCModelPart LowerFin;
    public MoCModelPart RightFin;
    public MoCModelPart LeftFin;
    public MoCModelPart Tail;

    public MoCModelFishy() {
        this.Body = new MoCModelPart(this, 0, 0);
        this.Body.addBox(0.0F, 0.0F, -3.5F, 1, 5, 5, 0.0F);
        this.Body.setRotationPoint(0.0F, 18F, -1F);
        this.Body.rotateAngleX = 0.7853981F;
        this.Tail = new MoCModelPart(this, 12, 0);
        this.Tail.addBox(0.0F, 0.0F, 0.0F, 1, 3, 3, 0.0F);
        this.Tail.setRotationPoint(0.0F, 20.5F, 3F);
        this.Tail.rotateAngleX = 0.7853981F;
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        setRotationAngles(f, f1, f2, f3, f4, f5);
        MoCEntityFishy smallFish = (MoCEntityFishy)entity;
        float yOffset = smallFish.getAdjustedYOffset();
        float xOffset = smallFish.getAdjustedXOffset();
        float zOffset = smallFish.getAdjustedZOffset();
        glPushMatrix();
        glTranslatef(xOffset, yOffset, zOffset);
        this.Body.render(f5);
        this.Tail.render(f5);
        glPopMatrix();
    }

    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5) {
        this.Tail.rotateAngleY = Mth.cos(f * 0.6662F) * 1.4F * f1;
    }
}
