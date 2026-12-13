package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import velrondevs.mocreaturesrevived.client.model.MoCModel;
import velrondevs.mocreaturesrevived.client.renderer.MoCNameplate;
import velrondevs.mocreaturesrevived.client.renderer.state.MoCRenderState;
import velrondevs.mocreaturesrevived.entity.aquatic.MoCEntityShark;

public class MoCRenderShark extends MoCBaseRenderer<MoCEntityShark, MoCModel<MoCEntityShark>> {

    public MoCRenderShark(EntityRendererProvider.Context context, MoCModel<MoCEntityShark> model, float shadow) {
        super(context, model, shadow);
    }

    @Override
    public void submit(MoCRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, poseStack, collector, camera);
        MoCEntityShark entity = entityOf(state);
        if (entity.renderName()) {
            MoCNameplate.submit(entity, entity.getPetName(), -50, poseStack, collector, camera.yRot, state.lightCoords);
        }
    }

    @Override
    protected void scale(MoCEntityShark entity, PoseStack poseStack, float partialTicks) {
        float f = entity.getEdad() * 0.01F;
        poseStack.scale(f, f, f);
    }

    @Override
    public Identifier getTextureLocation(MoCEntityShark entity) {
        return entity.getTexture();
    }
}
