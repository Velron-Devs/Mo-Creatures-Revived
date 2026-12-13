package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import velrondevs.mocreaturesrevived.client.model.MoCModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.common.NeoForgeMod;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntitySnake;

public class MoCRenderSnake extends MoCRenderMoC<MoCEntitySnake> {

    public MoCRenderSnake(EntityRendererProvider.Context context, MoCModel<MoCEntitySnake> model, float shadow) {
        super(context, model, 0.0F);
    }

    @Override
    protected void scale(MoCEntitySnake entity, PoseStack poseStack, float partialTicks) {
        float f = entity.getSizeF();
        poseStack.scale(f, f, f);
        if (entity.pickedUp()) {
            float xOff = entity.getSizeF() - 1.0F;
            if (xOff > 0.0F) {
                xOff = 0.0F;
            }
            poseStack.translate(xOff, 0.0F, 0.0F);
        }
        if (entity.isEyeInFluid(NeoForgeMod.WATER_TYPE.value())) {
            poseStack.translate(0.0F, -0.25F, 0.0F);
        }
        super.scale(entity, poseStack, partialTicks);
    }
}
