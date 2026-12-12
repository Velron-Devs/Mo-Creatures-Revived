package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import velrondevs.mocreaturesrevived.entity.aquatic.MoCEntityFishy;

public class MoCRenderFishy extends MobRenderer<MoCEntityFishy, EntityModel<MoCEntityFishy>> {

    public MoCRenderFishy(EntityRendererProvider.Context context, EntityModel<MoCEntityFishy> model, float shadow) {
        super(context, model, shadow);
    }

    @Override
    public void render(MoCEntityFishy entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        if (entity.getTypeMoC() == 0) {
            entity.selectType();
        }
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    protected void scale(MoCEntityFishy entity, PoseStack poseStack, float partialTicks) {
        if (!entity.getIsAdult()) {
            float f = entity.getEdad() * 0.01F;
            poseStack.scale(f, f, f);
        }
        poseStack.translate(0.0F, 0.3F, 0.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(MoCEntityFishy entity) {
        return entity.getTexture();
    }
}
