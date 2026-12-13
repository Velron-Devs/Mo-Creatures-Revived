package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import velrondevs.mocreaturesrevived.client.model.MoCModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import velrondevs.mocreaturesrevived.entity.ambient.MoCEntityButterfly;

public class MoCRenderButterfly extends MoCRenderInsect<MoCEntityButterfly> {

    public MoCRenderButterfly(EntityRendererProvider.Context context, MoCModel<MoCEntityButterfly> model) {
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
