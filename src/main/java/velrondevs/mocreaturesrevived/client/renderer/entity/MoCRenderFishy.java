package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import velrondevs.mocreaturesrevived.client.model.MoCModel;
import velrondevs.mocreaturesrevived.client.renderer.state.MoCRenderState;
import velrondevs.mocreaturesrevived.entity.aquatic.MoCEntityFishy;

public class MoCRenderFishy extends MoCBaseRenderer<MoCEntityFishy, MoCModel<MoCEntityFishy>> {

    public MoCRenderFishy(EntityRendererProvider.Context context, MoCModel<MoCEntityFishy> model, float shadow) {
        super(context, model, shadow);
    }

    @Override
    public void extractRenderState(MoCEntityFishy entity, MoCRenderState state, float partialTicks) {
        if (entity.getTypeMoC() == 0) {
            entity.selectType();
        }
        super.extractRenderState(entity, state, partialTicks);
    }

    @Override
    protected void scale(MoCEntityFishy entity, PoseStack poseStack, float partialTicks) {
        if (!entity.getIsAdult()) {
            float f = entity.getEdad() * 0.01F;
            poseStack.scale(f, f, f);
        }
        poseStack.translate(0.0F, 0.3F, 0.0F);
    }

    @Override
    public Identifier getTextureLocation(MoCEntityFishy entity) {
        return entity.getTexture();
    }
}
