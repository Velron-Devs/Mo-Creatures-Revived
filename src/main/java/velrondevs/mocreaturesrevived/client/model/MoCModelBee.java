package velrondevs.mocreaturesrevived.client.model;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import velrondevs.mocreaturesrevived.entity.ambient.MoCEntityBee;

public class MoCModelBee<T extends Entity> extends MoCModel<T> {

    MoCModelPart Abdomen;
    MoCModelPart FrontLegs;
    MoCModelPart RAntenna;
    MoCModelPart LAntenna;
    MoCModelPart RightWing;
    MoCModelPart RearLegs;
    MoCModelPart MidLegs;
    MoCModelPart Head;
    MoCModelPart Mouth;
    MoCModelPart Tail;
    MoCModelPart FoldedWings;
    MoCModelPart LeftWing;
    MoCModelPart Thorax;

    public MoCModelBee() {
        super(RenderTypes::entityTranslucent);
        this.textureWidth = 32;
        this.textureHeight = 32;

        this.Head = new MoCModelPart(this, 0, 9);
        this.Head.addBox(-1F, 0F, -1F, 2, 1, 2);
        this.Head.setRotationPoint(0F, 21.5F, -2F);
        setRotation(this.Head, -2.171231F, 0F, 0F);

        this.RAntenna = new MoCModelPart(this, 0, 17);
        this.RAntenna.addBox(-0.5F, 0F, -1F, 1, 0, 1);
        this.RAntenna.setRotationPoint(-0.5F, 20.2F, -2.3F);
        setRotation(this.RAntenna, -1.041001F, 0.7853982F, 0F);

        this.LAntenna = new MoCModelPart(this, 0, 12);
        this.LAntenna.addBox(-0.5F, 0F, -1F, 1, 0, 1);
        this.LAntenna.setRotationPoint(0.5F, 20.2F, -2.3F);
        setRotation(this.LAntenna, -1.041001F, -0.7853982F, 0F);

        this.Mouth = new MoCModelPart(this, 0, 13);
        this.Mouth.addBox(0F, 0F, -1F, 1, 1, 1);
        this.Mouth.setRotationPoint(0F, 21.5F, -2F);
        setRotation(this.Mouth, -0.4461433F, 0.3569147F, 0.7853982F);

        this.Thorax = new MoCModelPart(this, 0, 5);
        this.Thorax.addBox(-1F, 0F, -1F, 2, 2, 2);
        this.Thorax.setRotationPoint(0F, 20.5F, -1F);

        this.Abdomen = new MoCModelPart(this, 0, 0);
        this.Abdomen.addBox(-1F, 0F, -1F, 2, 3, 2);
        this.Abdomen.setRotationPoint(0F, 21.5F, 0F);
        setRotation(this.Abdomen, 1.249201F, 0F, 0F);

        this.Tail = new MoCModelPart(this, 0, 15);
        this.Tail.addBox(-0.5F, 0F, 0F, 1, 1, 1);
        this.Tail.setRotationPoint(0F, 22F, 2F);
        setRotation(this.Tail, 0.2379431F, 0F, 0F);

        this.FrontLegs = new MoCModelPart(this, 4, 14);
        this.FrontLegs.addBox(-1F, 0F, 0F, 2, 2, 0);
        this.FrontLegs.setRotationPoint(0F, 22F, -1.8F);
        setRotation(this.FrontLegs, 0.1487144F, 0F, 0F);

        this.RearLegs = new MoCModelPart(this, 8, 1);
        this.RearLegs.addBox(-1.5F, 0F, 0F, 3, 3, 0);
        this.RearLegs.setRotationPoint(0F, 22.5F, -0.4F);
        setRotation(this.RearLegs, 0.8922867F, 0F, 0F);

        this.MidLegs = new MoCModelPart(this, 4, 12);
        this.MidLegs.addBox(-1F, 0F, 0F, 2, 2, 0);
        this.MidLegs.setRotationPoint(0F, 22.5F, -1.2F);
        setRotation(this.MidLegs, 0.5948578F, 0F, 0F);

        this.LeftWing = new MoCModelPart(this, 0, 17);
        this.LeftWing.addBox(-1F, 0F, 0.5F, 2, 0, 4);
        this.LeftWing.setRotationPoint(0F, 20.4F, -1F);
        setRotation(this.LeftWing, 0F, 1.047198F, 0F);

        this.RightWing = new MoCModelPart(this, 0, 17);
        this.RightWing.addBox(-1F, 0F, 0.5F, 2, 0, 4);
        this.RightWing.setRotationPoint(0F, 20.4F, -1F);
        setRotation(this.RightWing, 0F, -1.047198F, 0F);

        this.FoldedWings = new MoCModelPart(this, 0, 17);
        this.FoldedWings.addBox(-1F, 0F, 0F, 2, 0, 4);
        this.FoldedWings.setRotationPoint(0F, 20.5F, -1F);
        setRotation(this.FoldedWings, 0.0001745F, 0F, 0F);

    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        MoCEntityBee entitybee = (MoCEntityBee) entity;
        boolean isFlying = (entitybee.getIsFlying() || entitybee.getDeltaMovement().y < -0.1D);
        setRotationAngles(f, f1, f2, f3, f4, f5, !isFlying);
        this.Abdomen.render(f5);
        this.FrontLegs.render(f5);
        this.RAntenna.render(f5);
        this.LAntenna.render(f5);

        this.RearLegs.render(f5);
        this.MidLegs.render(f5);
        this.Head.render(f5);
        this.Mouth.render(f5);
        this.Tail.render(f5);
        this.Thorax.render(f5);

        if (!isFlying) {
            this.FoldedWings.render(f5);
        } else {
            glPushMatrix();
            float transparency = 0.6F;
            glColor4f(0.8F, 0.8F, 0.8F, transparency);
            this.LeftWing.render(f5);
            this.RightWing.render(f5);
            glResetColor();
            glPopMatrix();
        }
    }

    private void setRotation(MoCModelPart model, float x, float y, float z) {
        model.rotateAngleX = x;
        model.rotateAngleY = y;
        model.rotateAngleZ = z;
    }

    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, boolean onGround) {
        //super.setRotationAngles(f, f1, f2, f3, f4, f5);
        float WingRot = Mth.cos((f2 * 3.0F)) * 0.7F;
        this.RightWing.rotateAngleZ = WingRot;
        this.LeftWing.rotateAngleZ = -WingRot;
        float legMov = 0F;
        float legMovB = 0F;

        if (!onGround) {
            legMov = (f1 * 1.5F);
            legMovB = legMov;
        } else {
            legMov = Mth.cos((f * 1.5F) + 3.141593F) * 2.0F * f1;
            legMovB = Mth.cos(f * 1.5F) * 2.0F * f1;
        }

        this.FrontLegs.rotateAngleX = 0.1487144F + legMov;
        this.MidLegs.rotateAngleX = 0.5948578F + legMovB;
        this.RearLegs.rotateAngleX = 1.070744F + legMov;
    }
}
