package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import velrondevs.mocreaturesrevived.entity.item.MoCEntityThrowableRock;

/** Roca lanzada por los gólems: dibuja girando el bloque que representa. */
public class MoCRenderTRock extends EntityRenderer<MoCEntityThrowableRock> {

    public MoCRenderTRock(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.5F;
    }

    @Override
    public void render(MoCEntityThrowableRock entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer,
            int packedLight) {
        poseStack.pushPose();
        poseStack.translate(-0.5F, 0F, 0.5F);
        poseStack.mulPose(Axis.YN.rotationDegrees(((100 - entity.acceleration) / 10F) * 36F));
        // renderBlockBrightness de 1.12.2 giraba el bloque 90 grados
        poseStack.mulPose(Axis.YP.rotationDegrees(90F));
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(entity.getState(), poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(MoCEntityThrowableRock entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
