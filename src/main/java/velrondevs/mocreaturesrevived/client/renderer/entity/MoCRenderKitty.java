package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.client.model.MoCModelKitty;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityKitty;

public class MoCRenderKitty extends MoCRenderMoC<MoCEntityKitty> {

    private final MoCModelKitty<MoCEntityKitty> pussy1;

    public MoCRenderKitty(EntityRendererProvider.Context context, MoCModelKitty<MoCEntityKitty> model, float shadow) {
        super(context, model, shadow);
        this.pussy1 = model;
    }

    @Override
    public void render(MoCEntityKitty entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
        Minecraft minecraft = Minecraft.getInstance();
        if (MoCConfig.getDisplayPetIcons() && entity.getIsEmo() && entity.renderName() && minecraft.getCameraEntity() != null
                && entity.distanceTo(minecraft.getCameraEntity()) < 12F) {
            renderEmote(entity, poseStack, buffer, packedLight);
        }
    }

    /** Icono de estado de ánimo sobre el gato. */
    private void renderEmote(MoCEntityKitty entity, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        float scale = 0.01666667F * 1.6F;
        float offset = this.pussy1.isSitting ? 0.4F : 0.2F;
        poseStack.pushPose();
        poseStack.translate(0.0F, -offset, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-Minecraft.getInstance().gameRenderer.getMainCamera().getYRot()));
        poseStack.scale(-scale, -scale, scale);
        Matrix4f pose = poseStack.last().pose();
        VertexConsumer consumer = buffer.getBuffer(RenderType.text(entity.getEmoteIcon()));
        int size = 32;
        int left = -size / 2;
        int top = -90;
        consumer.addVertex(pose, left, top + size, 0.0F).setColor(-1).setUv(0.0F, 1.0F).setLight(packedLight);
        consumer.addVertex(pose, left + size, top + size, 0.0F).setColor(-1).setUv(1.0F, 1.0F).setLight(packedLight);
        consumer.addVertex(pose, left + size, top, 0.0F).setColor(-1).setUv(1.0F, 0.0F).setLight(packedLight);
        consumer.addVertex(pose, left, top, 0.0F).setColor(-1).setUv(0.0F, 0.0F).setLight(packedLight);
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
