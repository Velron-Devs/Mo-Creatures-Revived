package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import velrondevs.mocreaturesrevived.entity.MoCEntityInsect;

public class MoCRenderInsect<T extends MoCEntityInsect> extends MoCRenderMoC<T> {

    public MoCRenderInsect(EntityRendererProvider.Context context, EntityModel<T> model) {
        super(context, model, 0.0F);
    }

    @Override
    protected void scale(T entity, PoseStack poseStack, float partialTicks) {
        if (entity.climbing()) {
            rotateAnimal(entity, poseStack);
        }
        stretch(entity, poseStack);
    }

    protected void rotateAnimal(T entity, PoseStack poseStack) {
        poseStack.mulPose(Axis.XN.rotationDegrees(90F));
    }

    protected void stretch(T entity, PoseStack poseStack) {
        float sizeFactor = entity.getSizeFactor();
        poseStack.scale(sizeFactor, sizeFactor, sizeFactor);
    }
}
