package velrondevs.mocreaturesrevived.client.model;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.world.entity.LivingEntity;

/** Bípedo estándar (textura 64x32) para la forma humana del hombre lobo. */
public class MoCModelWereHuman<T extends LivingEntity> extends HumanoidModel<T> {

    public MoCModelWereHuman() {
        super(createRoot());
    }

    private static ModelPart createRoot() {
        return LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 32).bakeRoot();
    }
}
