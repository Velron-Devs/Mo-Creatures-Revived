package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import velrondevs.mocreaturesrevived.client.model.MoCModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityBird;

public class MoCRenderBird extends MoCRenderMoC<MoCEntityBird> {

    public MoCRenderBird(EntityRendererProvider.Context context, MoCModel<MoCEntityBird> model, float shadow) {
        super(context, model, shadow);
    }

    /** El tercer parámetro de animación del modelo es el aleteo. */
    @Override
    protected float getBob(MoCEntityBird entity, float partialTicks) {
        float f1 = entity.winge + ((entity.wingb - entity.winge) * partialTicks);
        float f2 = entity.wingd + ((entity.wingc - entity.wingd) * partialTicks);
        return (Mth.sin(f1) + 1.0F) * f2;
    }

    @Override
    protected void scale(MoCEntityBird entity, PoseStack poseStack, float partialTicks) {
    }
}
