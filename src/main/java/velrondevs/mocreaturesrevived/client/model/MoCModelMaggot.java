package velrondevs.mocreaturesrevived.client.model;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

public class MoCModelMaggot<T extends Entity> extends MoCModel<T> {

    MoCModelPart Head;
    MoCModelPart Body;
    MoCModelPart Tail;
    MoCModelPart Tailtip;

    public MoCModelMaggot() {
        this.textureWidth = 32;
        this.textureHeight = 32;

        this.Head = new MoCModelPart(this, 0, 11);
        this.Head.addBox(-1F, -1F, -2F, 2, 2, 2);
        this.Head.setRotationPoint(0F, 23F, -2F);

        this.Body = new MoCModelPart(this, 0, 0);
        this.Body.addBox(-1.5F, -2F, 0F, 3, 3, 4);
        this.Body.setRotationPoint(0F, 23F, -2F);

        this.Tail = new MoCModelPart(this, 0, 7);
        this.Tail.addBox(-1F, -1F, 0F, 2, 2, 2);
        this.Tail.setRotationPoint(0F, 23F, 2F);

        this.Tailtip = new MoCModelPart(this, 8, 7);
        this.Tailtip.addBox(-0.5F, 0F, 0F, 1, 1, 1);
        this.Tailtip.setRotationPoint(0F, 23F, 4F);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        //super.render(entity, f, f1, f2, f3, f4, f5);
        setRotationAngles(f, f1, f2, f3, f4, f5);

        //f1 = movement speed!
        //f2 = timer!
        //System.out.println("f2 = " + f2);

        glPushMatrix();
        //float transparency = 0.9F;
        //glColor4f(1.2F, 1.2F, 1.2F, transparency);
        float f9 = -(Mth.cos(f * 3F)) * f1 * 2F;
        //glScalef(1.0F, 1.0F, 1.0F + (f1 * 3F));
        glScalef(1.0F, 1.0F, 1.0F + (f9));

        this.Head.render(f5);
        this.Body.render(f5);
        this.Tail.render(f5);
        this.Tailtip.render(f5);
        glResetColor();
        glPopMatrix();

    }

    @SuppressWarnings("unused")
    private void setRotation(MoCModelPart model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5) {

    }

}
