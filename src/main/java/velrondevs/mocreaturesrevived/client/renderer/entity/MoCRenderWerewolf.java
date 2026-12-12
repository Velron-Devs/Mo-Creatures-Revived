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
import velrondevs.mocreaturesrevived.client.model.MoCModelWere;
import velrondevs.mocreaturesrevived.client.model.MoCModelWereHuman;
import velrondevs.mocreaturesrevived.client.renderer.texture.MoCTextures;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityWerewolf;

public class MoCRenderWerewolf extends MobRenderer<MoCEntityWerewolf, MoCModelWere<MoCEntityWerewolf>> {

    public MoCRenderWerewolf(EntityRendererProvider.Context context, MoCModelWereHuman<MoCEntityWerewolf> humanModel,
            MoCModelWere<MoCEntityWerewolf> model, float shadow) {
        super(context, model, shadow);
        addLayer(new LayerMoCWereHuman(this, humanModel));
    }

    @Override
    public void render(MoCEntityWerewolf entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer,
            int packedLight) {
        this.model.hunched = entity.getIsHunched();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(MoCEntityWerewolf entity) {
        return entity.getTexture();
    }

    /** Forma humana superpuesta mientras no está transformado. */
    private static class LayerMoCWereHuman extends RenderLayer<MoCEntityWerewolf, MoCModelWere<MoCEntityWerewolf>> {

        private final MoCModelWereHuman<MoCEntityWerewolf> mocModel;

        LayerMoCWereHuman(RenderLayerParent<MoCEntityWerewolf, MoCModelWere<MoCEntityWerewolf>> parent,
                MoCModelWereHuman<MoCEntityWerewolf> model) {
            super(parent);
            this.mocModel = model;
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, MoCEntityWerewolf entity, float limbSwing,
                float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            String texture = "wereblank.png";
            if (entity.getIsHumanForm()) {
                texture = switch (entity.getTypeMoC()) {
                    case 1 -> "weredude.png";
                    case 2 -> "werehuman.png";
                    case 4 -> "werewoman.png";
                    default -> "wereoldie.png";
                };
            }
            getParentModel().copyPropertiesTo(this.mocModel);
            this.mocModel.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick);
            this.mocModel.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(MoCTextures.model(texture)));
            this.mocModel.renderToBuffer(poseStack, consumer, packedLight, LivingEntityRenderer.getOverlayCoords(entity, 0.0F));
        }
    }
}
