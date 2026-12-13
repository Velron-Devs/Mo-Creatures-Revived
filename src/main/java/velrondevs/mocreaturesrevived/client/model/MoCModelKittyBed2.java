package velrondevs.mocreaturesrevived.client.model;

import net.minecraft.world.entity.Entity;

public class MoCModelKittyBed2<T extends Entity> extends MoCModel<T> {

    MoCModelPart Sheet;

    public MoCModelKittyBed2() {
        float f = 0.0F;
        this.Sheet = new MoCModelPart(this, 0, 15);
        this.Sheet.addBox(0.0F, 0.0F, 0.0F, 16, 3, 14, f);
        this.Sheet.setRotationPoint(-8F, 21F, -7F);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        this.Sheet.render(f5);
    }
}
