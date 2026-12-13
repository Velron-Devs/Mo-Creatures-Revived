package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import velrondevs.mocreaturesrevived.client.model.MoCModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityMouse;

public class MoCRenderMouse extends MoCRenderMoC<MoCEntityMouse> {

    public MoCRenderMouse(EntityRendererProvider.Context context, MoCModel<MoCEntityMouse> model, float shadow) {
        super(context, model, shadow);
    }

    @Override
    protected void scale(MoCEntityMouse entity, PoseStack poseStack, float partialTicks) {
        float f = 0.6F;
        poseStack.scale(f, f, f);
        if (entity.upsideDown()) {
            poseStack.mulPose(Axis.XN.rotationDegrees(-90F));
            poseStack.translate(-0.55F, 0F, 0F);
        }
        if (entity.climbing()) {
            poseStack.mulPose(Axis.XN.rotationDegrees(90F));
        }
    }
}
