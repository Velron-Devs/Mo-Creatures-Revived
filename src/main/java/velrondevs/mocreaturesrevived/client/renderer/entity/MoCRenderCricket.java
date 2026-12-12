package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import velrondevs.mocreaturesrevived.entity.ambient.MoCEntityCricket;

public class MoCRenderCricket extends MoCRenderMoC<MoCEntityCricket> {

    public MoCRenderCricket(EntityRendererProvider.Context context, EntityModel<MoCEntityCricket> model) {
        super(context, model, 0.0F);
    }

    @Override
    protected void scale(MoCEntityCricket entity, PoseStack poseStack, float partialTicks) {
        if (!entity.onGround()) {
            double motionY = entity.getDeltaMovement().y;
            if (motionY > 0.5D) {
                poseStack.mulPose(Axis.XN.rotationDegrees(35F));
            } else if (motionY < -0.5D) {
                poseStack.mulPose(Axis.XN.rotationDegrees(-35F));
            } else {
                poseStack.mulPose(Axis.XN.rotationDegrees((float) (motionY * 70D)));
            }
        }
    }
}
