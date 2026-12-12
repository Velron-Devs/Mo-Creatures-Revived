package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import velrondevs.mocreaturesrevived.client.model.MoCModelBear;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityBear;

public class MoCRenderBear extends MoCRenderMoC<MoCEntityBear> {

    public MoCRenderBear(EntityRendererProvider.Context context, MoCModelBear<MoCEntityBear> model, float shadow) {
        super(context, model, shadow);
    }

    @Override
    protected void scale(MoCEntityBear entity, PoseStack poseStack, float partialTicks) {
        float sizeFactor = entity.getEdad() * 0.01F;
        if (entity.getIsAdult()) {
            sizeFactor = 1.0F;
        }
        sizeFactor *= entity.getBearSize();
        poseStack.scale(sizeFactor, sizeFactor, sizeFactor);
        super.scale(entity, poseStack, partialTicks);
    }
}
