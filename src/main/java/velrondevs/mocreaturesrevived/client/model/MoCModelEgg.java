package velrondevs.mocreaturesrevived.client.model;

import net.minecraft.world.entity.Entity;

public class MoCModelEgg<T extends Entity> extends MoCModel<T> {

    public MoCModelEgg() {
        //textureWidth = 64;
        //textureHeight = 32;

        this.Egg1 = new MoCModelPart(this, 0, 0);
        this.Egg1.addBox(0F, 0F, 0F, 3, 3, 3);
        this.Egg1.setRotationPoint(0F, 20F, 0F);

        this.Egg2 = new MoCModelPart(this, 10, 0);
        this.Egg2.addBox(0F, 0F, 0F, 2, 1, 2);
        this.Egg2.setRotationPoint(0.5F, 19.5F, 0.5F);

        this.Egg3 = new MoCModelPart(this, 30, 0);
        this.Egg3.addBox(0F, 0F, 0F, 2, 1, 2);
        this.Egg3.setRotationPoint(0.5F, 22.5F, 0.5F);

        this.Egg4 = new MoCModelPart(this, 24, 0);
        this.Egg4.addBox(0F, 0F, 0F, 1, 2, 2);
        this.Egg4.setRotationPoint(-0.5F, 20.5F, 0.5F);

        this.Egg5 = new MoCModelPart(this, 18, 0);
        this.Egg5.addBox(0F, 0F, 0F, 1, 2, 2);
        this.Egg5.setRotationPoint(2.5F, 20.5F, 0.5F);

    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        super.render(entity, f, f1, f2, f3, f4, f5);
        setRotationAngles(f, f1, f2, f3, f4, f5);
        this.Egg1.render(f5);
        this.Egg2.render(f5);
        this.Egg3.render(f5);
        this.Egg4.render(f5);
        this.Egg5.render(f5);
    }

    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5) {
        //super.setRotationAngles(f, f1, f2, f3, f4, f5);
    }

    public MoCModelPart Egg;
    MoCModelPart Egg1;
    MoCModelPart Egg2;
    MoCModelPart Egg3;
    MoCModelPart Egg4;
    MoCModelPart Egg5;
}
