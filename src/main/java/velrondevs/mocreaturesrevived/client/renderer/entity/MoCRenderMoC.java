package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import velrondevs.mocreaturesrevived.client.renderer.MoCNameplate;
import velrondevs.mocreaturesrevived.entity.IMoCEntity;

/** Renderer común: inclinación, escala propia de cada criatura y rótulo de mascota. */
public class MoCRenderMoC<T extends Mob> extends MobRenderer<T, EntityModel<T>> {

    public MoCRenderMoC(EntityRendererProvider.Context context, EntityModel<T> model, float shadow) {
        super(context, model, shadow);
    }

    @Override
    public void render(T entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
        IMoCEntity entityMoC = (IMoCEntity) entity;
        if (entityMoC.renderName()) {
            MoCNameplate.render(entity, entityMoC.getPetName(), entityMoC.nameYOffset(), poseStack, buffer, packedLight);
        }
    }

    @Override
    protected void scale(T entity, PoseStack poseStack, float partialTicks) {
        IMoCEntity mocreature = (IMoCEntity) entity;
        adjustPitch(mocreature, poseStack);
        adjustRoll(mocreature, poseStack);
        adjustYaw(mocreature, poseStack);
        stretchMoC(mocreature, poseStack);
    }

    /** Inclina la criatura hacia delante o atrás. */
    protected void adjustPitch(IMoCEntity mocreature, PoseStack poseStack) {
        float f = mocreature.pitchRotationOffset();
        if (f != 0) {
            poseStack.mulPose(Axis.XN.rotationDegrees(f));
        }
    }

    /** Ladea la criatura. */
    protected void adjustRoll(IMoCEntity mocreature, PoseStack poseStack) {
        float f = mocreature.rollRotationOffset();
        if (f != 0) {
            poseStack.mulPose(Axis.ZN.rotationDegrees(f));
        }
    }

    protected void adjustYaw(IMoCEntity mocreature, PoseStack poseStack) {
        float f = mocreature.yawRotationOffset();
        if (f != 0) {
            poseStack.mulPose(Axis.YN.rotationDegrees(f));
        }
    }

    protected void stretchMoC(IMoCEntity mocreature, PoseStack poseStack) {
        float f = mocreature.getSizeFactor();
        if (f != 0) {
            poseStack.scale(f, f, f);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return ((IMoCEntity) entity).getTexture();
    }
}
