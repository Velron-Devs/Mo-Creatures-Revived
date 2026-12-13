package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import velrondevs.mocreaturesrevived.client.model.MoCModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityHellRat;

public class MoCRenderHellRat extends MoCRenderRat<MoCEntityHellRat> {

    public MoCRenderHellRat(EntityRendererProvider.Context context, MoCModel<MoCEntityHellRat> model, float shadow) {
        super(context, model, shadow);
    }

    @Override
    protected void stretch(MoCEntityHellRat entity, PoseStack poseStack) {
        float f = 1.3F;
        poseStack.scale(f, f, f);
    }
}
