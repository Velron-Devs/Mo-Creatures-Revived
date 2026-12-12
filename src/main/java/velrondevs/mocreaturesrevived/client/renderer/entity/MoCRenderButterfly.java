package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import velrondevs.mocreaturesrevived.entity.ambient.MoCEntityButterfly;

public class MoCRenderButterfly extends MoCRenderInsect<MoCEntityButterfly> {

    public MoCRenderButterfly(EntityRendererProvider.Context context, EntityModel<MoCEntityButterfly> model) {
        super(context, model);
    }

    @Override
    protected void scale(MoCEntityButterfly entity, PoseStack poseStack, float partialTicks) {
        if (entity.isOnAir() || !entity.onGround()) {
            poseStack.translate(0.0F, entity.tFloat(), 0.0F);
        }
        if (entity.climbing()) {
            rotateAnimal(entity, poseStack);
        }
        stretch(entity, poseStack);
    }
}
