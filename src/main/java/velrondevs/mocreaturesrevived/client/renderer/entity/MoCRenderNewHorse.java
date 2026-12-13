package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import velrondevs.mocreaturesrevived.client.model.MoCModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityHorse;

public class MoCRenderNewHorse extends MoCRenderMoC<MoCEntityHorse> {

    public MoCRenderNewHorse(EntityRendererProvider.Context context, MoCModel<MoCEntityHorse> model) {
        super(context, model, 0.5F);
    }

    @Override
    protected void scale(MoCEntityHorse entity, PoseStack poseStack, float partialTicks) {
        if (!entity.getIsAdult() || entity.getTypeMoC() > 64) {
            stretch(entity, poseStack);
        }
        if (entity.getIsGhost()) {
            poseStack.translate(0.0F, -0.3F + (entity.tFloat() / 5F), 0.0F);
        }
        super.scale(entity, poseStack, partialTicks);
    }

    protected void stretch(MoCEntityHorse entity, PoseStack poseStack) {
        float sizeFactor = entity.getEdad() * 0.01F;
        if (entity.getIsAdult()) {
            sizeFactor = 1.0F;
        }
        // burros
        if (entity.getTypeMoC() > 64) {
            sizeFactor *= 0.9F;
        }
        poseStack.scale(sizeFactor, sizeFactor, sizeFactor);
    }
}
