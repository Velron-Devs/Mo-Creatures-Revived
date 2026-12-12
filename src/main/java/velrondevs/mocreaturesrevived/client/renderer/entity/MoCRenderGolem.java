package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityGolem;

public class MoCRenderGolem extends MoCRenderMoC<MoCEntityGolem> {

    public MoCRenderGolem(EntityRendererProvider.Context context, EntityModel<MoCEntityGolem> model, float shadow) {
        super(context, model, shadow);
        addLayer(new LayerMoCGolem(this));
    }

    /** Aura que se desplaza sobre el gólem con mezcla aditiva. */
    private static class LayerMoCGolem extends RenderLayer<MoCEntityGolem, EntityModel<MoCEntityGolem>> {

        LayerMoCGolem(RenderLayerParent<MoCEntityGolem, EntityModel<MoCEntityGolem>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, MoCEntityGolem entity, float limbSwing,
                float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            ResourceLocation effectTexture = entity.getEffectTexture();
            if (effectTexture != null) {
                float offset = ((entity.tickCount + partialTick) * 0.01F) % 1.0F;
                VertexConsumer consumer = buffer.getBuffer(RenderType.energySwirl(effectTexture, offset, offset));
                getParentModel().renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, 0xFF808080);
            }
        }
    }
}
