package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import velrondevs.mocreaturesrevived.client.model.MoCModelKitty;
import velrondevs.mocreaturesrevived.client.renderer.state.MoCRenderState;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityKitty;

public class MoCRenderKitty extends MoCRenderMoC<MoCEntityKitty> {

    private final MoCModelKitty<MoCEntityKitty> pussy1;

    public MoCRenderKitty(EntityRendererProvider.Context context, MoCModelKitty<MoCEntityKitty> model, float shadow) {
        super(context, model, shadow);
        this.pussy1 = model;
    }

    @Override
    public void submit(MoCRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, poseStack, collector, camera);
        MoCEntityKitty entity = entityOf(state);
        Minecraft minecraft = Minecraft.getInstance();
        if (MoCConfig.getDisplayPetIcons() && entity.getIsEmo() && entity.renderName() && minecraft.getCameraEntity() != null
                && entity.distanceTo(minecraft.getCameraEntity()) < 12F) {
            renderEmote(entity, poseStack, collector, camera, state.lightCoords);
        }
    }

    /** Icono de estado de ánimo sobre el gato. */
    private void renderEmote(MoCEntityKitty entity, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera,
                             int packedLight) {
        float scale = 0.01666667F * 1.6F;
        float offset = entity.getIsSitting() ? 0.4F : 0.2F;

        poseStack.pushPose();
        poseStack.translate(0.0F, -offset, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-camera.yRot));
        poseStack.scale(-scale, -scale, scale);
        int size = 32;
        int left = -size / 2;
        int top = -90;
        collector.submitCustomGeometry(poseStack, RenderTypes.text(entity.getEmoteIcon()), (pose, consumer) -> {
            consumer.addVertex(pose, left, top + size, 0.0F).setColor(-1).setUv(0.0F, 1.0F).setLight(packedLight);
            consumer.addVertex(pose, left + size, top + size, 0.0F).setColor(-1).setUv(1.0F, 1.0F).setLight(packedLight);
            consumer.addVertex(pose, left + size, top, 0.0F).setColor(-1).setUv(1.0F, 0.0F).setLight(packedLight);
            consumer.addVertex(pose, left, top, 0.0F).setColor(-1).setUv(0.0F, 0.0F).setLight(packedLight);
        });
        poseStack.popPose();
    }

    @Override
    protected void scale(MoCEntityKitty entity, PoseStack poseStack, float partialTicks) {
        if (!entity.getIsAdult()) {
            float f = entity.getEdad() * 0.01F;
            poseStack.scale(f, f, f);
        }
        this.pussy1.isSitting = entity.getIsSitting();
        this.pussy1.isSwinging = entity.getIsSwinging();
        this.pussy1.swingProgress = entity.attackAnim;
        this.pussy1.kittystate = entity.getKittyState();

        if (entity.getKittyState() == 20) {
            poseStack.mulPose(Axis.ZN.rotationDegrees(90F));
            poseStack.translate(0.2F, 0.0F, -0.2F);
        }
        if (entity.climbingTree() && !entity.onGround()) {
            poseStack.mulPose(Axis.XN.rotationDegrees(90F));
        }
        if (entity.upsideDown()) {
            poseStack.mulPose(Axis.ZN.rotationDegrees(180F));
            poseStack.translate(-0.35F, 0F, -0.55F);
        }
        if (entity.onMaBack()) {
            poseStack.mulPose(Axis.ZN.rotationDegrees(90F));
            poseStack.translate(0.1F, 0.2F, -0.2F);
        }
    }
}
