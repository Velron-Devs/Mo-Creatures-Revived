package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import velrondevs.mocreaturesrevived.client.model.MoCModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import velrondevs.mocreaturesrevived.entity.ambient.MoCEntityFirefly;

public class MoCRenderFirefly extends MoCRenderInsect<MoCEntityFirefly> {

    public MoCRenderFirefly(EntityRendererProvider.Context context, MoCModel<MoCEntityFirefly> model) {
        super(context, model);
    }

    @Override
    protected void scale(MoCEntityFirefly entity, PoseStack poseStack, float partialTicks) {
        if (entity.getIsFlying()) {
            poseStack.mulPose(Axis.XN.rotationDegrees(40F));
        } else if (entity.climbing()) {
            rotateAnimal(entity, poseStack);
        }
    }
}
