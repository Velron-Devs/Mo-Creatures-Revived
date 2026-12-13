package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import velrondevs.mocreaturesrevived.client.model.MoCModelWere;
import velrondevs.mocreaturesrevived.client.model.MoCModelWereHuman;
import velrondevs.mocreaturesrevived.client.renderer.state.MoCRenderState;
import velrondevs.mocreaturesrevived.client.renderer.texture.MoCTextures;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityWerewolf;

public class MoCRenderWerewolf extends MoCBaseRenderer<MoCEntityWerewolf, MoCModelWere<MoCEntityWerewolf>> {

    public MoCRenderWerewolf(EntityRendererProvider.Context context, MoCModelWereHuman humanModel,
                             MoCModelWere<MoCEntityWerewolf> model, float shadow) {
        super(context, model, shadow);
        addLayer(new LayerMoCWereHuman(this, humanModel));
    }

    @Override
    public void extractRenderState(MoCEntityWerewolf entity, MoCRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        HumanoidRenderState human = new HumanoidRenderState();
        HumanoidMobRenderer.extractHumanoidRenderState(entity, human, partialTicks, this.itemModelResolver);
        human.ageInTicks = state.ageInTicks;
        human.walkAnimationPos = state.walkAnimationPos;
        human.walkAnimationSpeed = state.walkAnimationSpeed;
        human.bodyRot = state.bodyRot;
        human.yRot = state.yRot;
        human.xRot = state.xRot;
        human.isBaby = state.isBaby;
        human.hasRedOverlay = state.hasRedOverlay;
        state.humanoid = human;
    }

    @Override
    protected void scale(MoCEntityWerewolf entity, PoseStack poseStack, float partialTicks) {
        this.model.hunched = entity.getIsHunched();
    }

    @Override
    public Identifier getTextureLocation(MoCEntityWerewolf entity) {
        return entity.getTexture();
    }

    /** Forma humana superpuesta mientras no está transformado. */
    private static class LayerMoCWereHuman extends RenderLayer<MoCRenderState, MoCModelWere<MoCEntityWerewolf>> {

        private final MoCModelWereHuman mocModel;

        LayerMoCWereHuman(RenderLayerParent<MoCRenderState, MoCModelWere<MoCEntityWerewolf>> parent, MoCModelWereHuman model) {
            super(parent);
            this.mocModel = model;
        }

        @Override
        public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, MoCRenderState state,
                           float yRot, float xRot) {
            MoCEntityWerewolf entity = (MoCEntityWerewolf) state.entity;
            String texture = "wereblank.png";
            if (entity.getIsHumanForm()) {
                texture = switch (entity.getTypeMoC()) {
                    case 1 -> "weredude.png";
                    case 2 -> "werehuman.png";
                    case 4 -> "werewoman.png";
                    default -> "wereoldie.png";
                };
            }
            collector.submitModel(this.mocModel, state.humanoid, poseStack, RenderTypes.entityCutout(MoCTextures.model(texture)),
                    lightCoords, LivingEntityRenderer.getOverlayCoords(state, 0.0F), -1, null, state.outlineColor, null);
        }
    }
}
