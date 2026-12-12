package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import velrondevs.mocreaturesrevived.client.model.MoCModelTurtle;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityTurtle;

public class MoCRenderTurtle extends MoCRenderMoC<MoCEntityTurtle> {

    private final MoCModelTurtle<MoCEntityTurtle> turtly;

    public MoCRenderTurtle(EntityRendererProvider.Context context, MoCModelTurtle<MoCEntityTurtle> model, float shadow) {
        super(context, model, shadow);
        this.turtly = model;
    }

    @Override
    protected void scale(MoCEntityTurtle entity, PoseStack poseStack, float partialTicks) {
        this.turtly.upsidedown = entity.getIsUpsideDown();
        this.turtly.swingProgress = entity.attackAnim;
        this.turtly.isHiding = entity.getIsHiding();

        if (entity.getIsHiding()) {
            poseStack.translate(0.0F, 0.15F * entity.getEdad() * 0.01F, 0.0F);
        } else if (!entity.getIsUpsideDown() && !entity.isEyeInFluid(FluidTags.WATER)) {
            poseStack.translate(0.0F, 0.05F * entity.getEdad() * 0.01F, 0.0F);
        }
        if (entity.getIsUpsideDown()) {
            rotateAnimal(entity, poseStack);
        }
        float f = entity.getEdad() * 0.01F;
        poseStack.scale(f, f, f);
    }

    protected void rotateAnimal(MoCEntityTurtle entity, PoseStack poseStack) {
        float f = entity.attackAnim * 10F * entity.getFlipDirection();
        float f2 = entity.attackAnim / 30 * entity.getFlipDirection();
        poseStack.mulPose(Axis.ZN.rotationDegrees(180F + f));
        poseStack.translate(0.0F - f2, 0.5F * entity.getEdad() * 0.01F, 0.0F);
    }
}
