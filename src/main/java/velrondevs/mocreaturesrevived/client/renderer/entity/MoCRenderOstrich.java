package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityOstrich;

public class MoCRenderOstrich extends MoCRenderMoC<MoCEntityOstrich> {

    public MoCRenderOstrich(EntityRendererProvider.Context context, EntityModel<MoCEntityOstrich> model, float shadow) {
        super(context, model, 0.5F);
    }

    @Override
    protected void scale(MoCEntityOstrich entity, PoseStack poseStack, float partialTicks) {
        if (entity.getTypeMoC() == 1) {
            float f = entity.getEdad() * 0.01F;
            poseStack.scale(f, f, f);
        }
        super.scale(entity, poseStack, partialTicks);
    }
}
