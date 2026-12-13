package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import velrondevs.mocreaturesrevived.client.model.MoCModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

import net.minecraft.resources.Identifier;
import velrondevs.mocreaturesrevived.entity.item.MoCEntityEgg;

public class MoCRenderEgg extends MoCBaseRenderer<MoCEntityEgg, MoCModel<MoCEntityEgg>> {

    public MoCRenderEgg(EntityRendererProvider.Context context, MoCModel<MoCEntityEgg> model, float shadow) {
        super(context, model, shadow);
    }

    @Override
    protected void scale(MoCEntityEgg entity, PoseStack poseStack, float partialTicks) {
        float f = entity.getSize() * 0.01F;
        poseStack.scale(f, f, f);
    }

    @Override
    public Identifier getTextureLocation(MoCEntityEgg entity) {
        return entity.getTexture();
    }
}
