package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import velrondevs.mocreaturesrevived.client.model.MoCModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityScorpion;

public class MoCRenderScorpion extends MoCRenderMoC<MoCEntityScorpion> {

    public MoCRenderScorpion(EntityRendererProvider.Context context, MoCModel<MoCEntityScorpion> model, float shadow) {
        super(context, model, shadow);
    }

    @Override
    protected void scale(MoCEntityScorpion entity, PoseStack poseStack, float partialTicks) {
        if (entity.climbing()) {
            poseStack.mulPose(Axis.XN.rotationDegrees(90F));
        }
        if (!entity.getIsAdult()) {
            float f = entity.getEdad() * 0.01F;
            poseStack.scale(f, f, f);
            if (entity.getIsPicked()) {
                poseStack.mulPose(Axis.XN.rotationDegrees(-90F));
                poseStack.translate(-1.5F, -0.5F, -2.5F);
            }
        } else {
            poseStack.translate(0.0F, -0.1F, 0.0F);
        }
    }
}
