package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import velrondevs.mocreaturesrevived.client.renderer.state.MoCTRockRenderState;
import velrondevs.mocreaturesrevived.entity.item.MoCEntityThrowableRock;

/** Roca lanzada por los gólems: dibuja girando el bloque que representa. */
public class MoCRenderTRock extends EntityRenderer<MoCEntityThrowableRock, MoCTRockRenderState> {

    private static final BlockDisplayContext BLOCK_DISPLAY_CONTEXT = BlockDisplayContext.create();

    private final BlockModelResolver blockModelResolver;

    public MoCRenderTRock(EntityRendererProvider.Context context) {
        super(context);
        this.blockModelResolver = context.getBlockModelResolver();
        this.shadowRadius = 0.5F;
    }

    @Override
    public MoCTRockRenderState createRenderState() {
        return new MoCTRockRenderState();
    }

    @Override
    public void extractRenderState(MoCEntityThrowableRock entity, MoCTRockRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.acceleration = entity.acceleration;
        this.blockModelResolver.update(state.block, entity.getState(), BLOCK_DISPLAY_CONTEXT);
    }

    @Override
    public void submit(MoCTRockRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(-0.5F, 0F, 0.5F);
        poseStack.mulPose(Axis.YN.rotationDegrees(((100 - state.acceleration) / 10F) * 36F));
        // renderBlockBrightness de 1.12.2 giraba el bloque 90 grados
        poseStack.mulPose(Axis.YP.rotationDegrees(90F));
        state.block.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
