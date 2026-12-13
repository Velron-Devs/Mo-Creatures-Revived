package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import velrondevs.mocreaturesrevived.client.model.MoCModel;
import velrondevs.mocreaturesrevived.client.renderer.state.MoCRenderState;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityGolem;

public class MoCRenderGolem extends MoCRenderMoC<MoCEntityGolem> {

    public MoCRenderGolem(EntityRendererProvider.Context context, MoCModel<MoCEntityGolem> model, float shadow) {
        super(context, model, shadow);
        addLayer(new LayerMoCGolem(this));
    }

    /** Aura que se desplaza sobre el gólem con mezcla aditiva. */
    private static class LayerMoCGolem extends RenderLayer<MoCRenderState, MoCModel<MoCEntityGolem>> {

        LayerMoCGolem(RenderLayerParent<MoCRenderState, MoCModel<MoCEntityGolem>> parent) {
            super(parent);
        }

        @Override
        public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, MoCRenderState state,
                           float yRot, float xRot) {
            MoCEntityGolem entity = (MoCEntityGolem) state.entity;
            Identifier effectTexture = entity.getEffectTexture();
            if (effectTexture != null) {
                float offset = (state.ageInTicks * 0.01F) % 1.0F;
                getParentModel().submit(state, poseStack, collector, RenderTypes.energySwirl(effectTexture, offset, offset),
                        lightCoords, OverlayTexture.NO_OVERLAY, 0xFF808080, state.outlineColor);
            }
        }
    }
}
