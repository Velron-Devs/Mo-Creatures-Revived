package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import velrondevs.mocreaturesrevived.client.model.MoCModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityBunny;

public class MoCRenderBunny extends MoCRenderMoC<MoCEntityBunny> {

    public MoCRenderBunny(EntityRendererProvider.Context context, MoCModel<MoCEntityBunny> model, float shadow) {
        super(context, model, shadow);
    }

    @Override
    protected void scale(MoCEntityBunny entity, PoseStack poseStack, float partialTicks) {
        if (!entity.getIsAdult()) {
            float f = entity.getEdad() * 0.01F;
            poseStack.scale(f, f, f);
        }
        rotBunny(entity, poseStack);
        poseStack.translate(entity.getAdjustedXOffset(), entity.getAdjustedYOffset(), entity.getAdjustedZOffset());
    }

    protected void rotBunny(MoCEntityBunny entity, PoseStack poseStack) {
        if (!entity.onGround() && entity.getVehicle() == null) {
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
