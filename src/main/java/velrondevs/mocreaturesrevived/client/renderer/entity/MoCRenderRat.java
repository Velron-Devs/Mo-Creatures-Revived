package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import velrondevs.mocreaturesrevived.client.model.MoCModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

import net.minecraft.resources.Identifier;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityRat;

public class MoCRenderRat<T extends MoCEntityRat> extends MoCBaseRenderer<T, MoCModel<T>> {

    public MoCRenderRat(EntityRendererProvider.Context context, MoCModel<T> model, float shadow) {
        super(context, model, shadow);
    }

    @Override
    protected void scale(T entity, PoseStack poseStack, float partialTicks) {
        stretch(entity, poseStack);
        if (entity.climbing()) {
            rotateAnimal(entity, poseStack);
        }
    }

    protected void rotateAnimal(T entity, PoseStack poseStack) {
        poseStack.mulPose(Axis.XN.rotationDegrees(90F));
    }

    protected void stretch(T entity, PoseStack poseStack) {
        float f = 0.8F;
        poseStack.scale(f, f, f);
    }

    @Override
    public Identifier getTextureLocation(T entity) {
        return entity.getTexture();
    }
}
