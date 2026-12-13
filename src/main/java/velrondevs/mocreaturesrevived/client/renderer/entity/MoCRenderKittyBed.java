package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import velrondevs.mocreaturesrevived.client.model.MoCModelKittyBed2;
import velrondevs.mocreaturesrevived.client.model.MoCModelKittyBed;
import velrondevs.mocreaturesrevived.client.renderer.state.MoCRenderState;
import velrondevs.mocreaturesrevived.entity.item.MoCEntityKittyBed;

public class MoCRenderKittyBed extends MoCBaseRenderer<MoCEntityKittyBed, MoCModelKittyBed<MoCEntityKittyBed>> {

    public static final float[][] fleeceColorTable = {
            {1.0F, 1.0F, 1.0F}, {0.95F, 0.7F, 0.2F}, {0.9F, 0.5F, 0.85F}, {0.6F, 0.7F, 0.95F},
            {0.9F, 0.9F, 0.2F}, {0.5F, 0.8F, 0.1F}, {0.95F, 0.7F, 0.8F}, {0.3F, 0.3F, 0.3F},
            {0.6F, 0.6F, 0.6F}, {0.3F, 0.6F, 0.7F}, {0.7F, 0.4F, 0.9F}, {0.2F, 0.4F, 0.8F},
            {0.5F, 0.4F, 0.3F}, {0.4F, 0.5F, 0.2F}, {0.8F, 0.3F, 0.3F}, {0.1F, 0.1F, 0.1F}};

    public MoCRenderKittyBed(EntityRendererProvider.Context context, MoCModelKittyBed<MoCEntityKittyBed> model,
                             MoCModelKittyBed2<MoCEntityKittyBed> sheetModel, float shadow) {
        super(context, model, shadow);
        addLayer(new LayerMoCKittyBed(this, sheetModel));
    }

    @Override
    protected void scale(MoCEntityKittyBed entity, PoseStack poseStack, float partialTicks) {
        this.model.hasMilk = entity.getHasMilk();
        this.model.hasFood = entity.getHasFood();
        this.model.pickedUp = entity.getPickedUp();
        this.model.milklevel = entity.milklevel;
    }

    @Override
    public Identifier getTextureLocation(MoCEntityKittyBed entity) {
        return entity.getTexture();
    }

    /** Sábana teñida con el color de la cama. */
    private static class LayerMoCKittyBed extends RenderLayer<MoCRenderState, MoCModelKittyBed<MoCEntityKittyBed>> {

        private final MoCModelKittyBed2<MoCEntityKittyBed> mocModel;

        LayerMoCKittyBed(RenderLayerParent<MoCRenderState, MoCModelKittyBed<MoCEntityKittyBed>> parent,
                         MoCModelKittyBed2<MoCEntityKittyBed> model) {
            super(parent);
            this.mocModel = model;
        }

        @Override
        public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, MoCRenderState state,
                           float yRot, float xRot) {
            MoCEntityKittyBed entity = (MoCEntityKittyBed) state.entity;
            float[] fleece = fleeceColorTable[entity.getSheetColor()];
            float f8 = 0.35F;
            int color = ARGB.colorFromFloat(1.0F, f8 * fleece[0], f8 * fleece[1], f8 * fleece[2]);
            this.mocModel.submit(state, poseStack, collector, RenderTypes.entityCutout(entity.getTexture()), lightCoords,
                    LivingEntityRenderer.getOverlayCoords(state, 0.0F), color, state.outlineColor);
        }
    }
}
