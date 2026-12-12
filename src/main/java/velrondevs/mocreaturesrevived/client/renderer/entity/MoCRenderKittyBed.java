package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import velrondevs.mocreaturesrevived.client.model.MoCModelKittyBed2;
import velrondevs.mocreaturesrevived.client.model.MoCModelKittyBed;
import velrondevs.mocreaturesrevived.entity.item.MoCEntityKittyBed;

public class MoCRenderKittyBed extends MobRenderer<MoCEntityKittyBed, MoCModelKittyBed<MoCEntityKittyBed>> {

    public static final float[][] fleeceColorTable = { {1.0F, 1.0F, 1.0F}, {0.95F, 0.7F, 0.2F}, {0.9F, 0.5F, 0.85F}, {0.6F, 0.7F, 0.95F},
            {0.9F, 0.9F, 0.2F}, {0.5F, 0.8F, 0.1F}, {0.95F, 0.7F, 0.8F}, {0.3F, 0.3F, 0.3F}, {0.6F, 0.6F, 0.6F}, {0.3F, 0.6F, 0.7F},
            {0.7F, 0.4F, 0.9F}, {0.2F, 0.4F, 0.8F}, {0.5F, 0.4F, 0.3F}, {0.4F, 0.5F, 0.2F}, {0.8F, 0.3F, 0.3F}, {0.1F, 0.1F, 0.1F}};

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
    public ResourceLocation getTextureLocation(MoCEntityKittyBed entity) {
        return entity.getTexture();
    }

    /** Sábana teñida con el color de la cama. */
    private static class LayerMoCKittyBed extends RenderLayer<MoCEntityKittyBed, MoCModelKittyBed<MoCEntityKittyBed>> {

        private final MoCModelKittyBed2<MoCEntityKittyBed> mocModel;

        LayerMoCKittyBed(RenderLayerParent<MoCEntityKittyBed, MoCModelKittyBed<MoCEntityKittyBed>> parent,
                MoCModelKittyBed2<MoCEntityKittyBed> model) {
            super(parent);
            this.mocModel = model;
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, MoCEntityKittyBed entity, float limbSwing,
                float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            float[] fleece = fleeceColorTable[entity.getSheetColor()];
            float f8 = 0.35F;
            int color = FastColor.ARGB32.colorFromFloat(1.0F, f8 * fleece[0], f8 * fleece[1], f8 * fleece[2]);
            this.mocModel.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(entity.getTexture()));
            this.mocModel.renderToBuffer(poseStack, consumer, packedLight, LivingEntityRenderer.getOverlayCoords(entity, 0.0F), color);
        }
    }
}
