package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntitySnake;

public class MoCRenderSnake extends MoCRenderMoC<MoCEntitySnake> {

    public MoCRenderSnake(EntityRendererProvider.Context context, EntityModel<MoCEntitySnake> model, float shadow) {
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
        if (entity.isEyeInFluid(FluidTags.WATER)) {
            poseStack.translate(0.0F, -0.25F, 0.0F);
        }
        super.scale(entity, poseStack, partialTicks);
    }
}
