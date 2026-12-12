package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import velrondevs.mocreaturesrevived.entity.item.MoCEntityEgg;

public class MoCRenderEgg extends MobRenderer<MoCEntityEgg, EntityModel<MoCEntityEgg>> {

    public MoCRenderEgg(EntityRendererProvider.Context context, EntityModel<MoCEntityEgg> model, float shadow) {
        super(context, model, shadow);
    }

    @Override
    protected void scale(MoCEntityEgg entity, PoseStack poseStack, float partialTicks) {
        float f = entity.getSize() * 0.01F;
        poseStack.scale(f, f, f);
    }

    @Override
    public ResourceLocation getTextureLocation(MoCEntityEgg entity) {
        return entity.getTexture();
    }
}
