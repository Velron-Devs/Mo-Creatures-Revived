package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Mob;
import velrondevs.mocreaturesrevived.client.model.MoCModel;
import velrondevs.mocreaturesrevived.client.renderer.MoCNameplate;
import velrondevs.mocreaturesrevived.client.renderer.state.MoCRenderState;
import velrondevs.mocreaturesrevived.entity.IMoCEntity;

/** Renderer común: inclinación, escala propia de cada criatura y rótulo de mascota. */
public class MoCRenderMoC<T extends Mob> extends MoCBaseRenderer<T, MoCModel<T>> {

    public MoCRenderMoC(EntityRendererProvider.Context context, MoCModel<T> model, float shadow) {
        super(context, model, shadow);
    }

    @Override
    public void submit(MoCRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, poseStack, collector, camera);
        IMoCEntity entityMoC = (IMoCEntity) state.entity;
        if (entityMoC.renderName()) {
            MoCNameplate.submit(state.entity, entityMoC.getPetName(), entityMoC.nameYOffset(), poseStack, collector,
                    camera.yRot, state.lightCoords);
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
}
