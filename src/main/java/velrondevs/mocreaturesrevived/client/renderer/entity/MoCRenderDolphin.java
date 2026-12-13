package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import velrondevs.mocreaturesrevived.client.model.MoCModel;
import velrondevs.mocreaturesrevived.client.renderer.MoCNameplate;
import velrondevs.mocreaturesrevived.client.renderer.state.MoCRenderState;
import velrondevs.mocreaturesrevived.entity.aquatic.MoCEntityDolphin;

public class MoCRenderDolphin extends MoCBaseRenderer<MoCEntityDolphin, MoCModel<MoCEntityDolphin>> {

    public MoCRenderDolphin(EntityRendererProvider.Context context, MoCModel<MoCEntityDolphin> model, float shadow) {
        super(context, model, shadow);
    }

    @Override
    public void submit(MoCRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, poseStack, collector, camera);
        MoCEntityDolphin entity = entityOf(state);
        if (entity.renderName()) {
            MoCNameplate.submit(entity, entity.getPetName(), -50, poseStack, collector, camera.yRot, state.lightCoords);
        }
    }

    @Override
    protected void scale(MoCEntityDolphin entity, PoseStack poseStack, float partialTicks) {
        float f = entity.getEdad() * 0.01F;
        poseStack.scale(f, f, f);
    }

    @Override
    public Identifier getTextureLocation(MoCEntityDolphin entity) {
        return entity.getTexture();
    }
}
