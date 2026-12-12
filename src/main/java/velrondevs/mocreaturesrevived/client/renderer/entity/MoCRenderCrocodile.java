package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import velrondevs.mocreaturesrevived.client.model.MoCModelCrocodile;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityCrocodile;

public class MoCRenderCrocodile extends MobRenderer<MoCEntityCrocodile, MoCModelCrocodile<MoCEntityCrocodile>> {

    public MoCRenderCrocodile(EntityRendererProvider.Context context, MoCModelCrocodile<MoCEntityCrocodile> model, float shadow) {
        super(context, model, shadow);
    }

    @Override
    public ResourceLocation getTextureLocation(MoCEntityCrocodile entity) {
        return entity.getTexture();
    }

    @Override
    protected void scale(MoCEntityCrocodile entity, PoseStack poseStack, float partialTicks) {
        this.model.biteProgress = entity.biteProgress;
        this.model.swimming = entity.isSwimmingMoC();
        this.model.resting = entity.getIsSitting();
        if (entity.isSpinning()) {
            spinCroc(entity, entity.getVehicle() instanceof LivingEntity prey ? prey : null, poseStack);
        }
        float f = entity.getEdad() * 0.01F;
        poseStack.scale(f, f, f);
        if (entity.getIsSitting() && !entity.isEyeInFluid(FluidTags.WATER)) {
            poseStack.translate(0.0F, 0.2F, 0.0F);
        }
    }

    protected void spinCroc(MoCEntityCrocodile entity, LivingEntity prey, PoseStack poseStack) {
        int intSpin = entity.spinInt;
        int direction = 1;
        if (intSpin > 40) {
            intSpin -= 40;
            direction = -1;
        }
        int intEndSpin = intSpin;
        if (intSpin >= 20) {
            intEndSpin = (20 - (intSpin - 20));
        }
        if (intEndSpin == 0) {
            intEndSpin = 1;
        }
        float f3 = (((intEndSpin) - 1.0F) / 20F) * 1.6F;
        f3 = Mth.sqrt(f3);
        if (f3 > 1.0F) {
            f3 = 1.0F;
        }
        f3 *= direction;
        poseStack.mulPose(Axis.ZP.rotationDegrees(f3 * 90F));

        if (prey != null) {
            prey.deathTime = intEndSpin;
        }
    }
}
