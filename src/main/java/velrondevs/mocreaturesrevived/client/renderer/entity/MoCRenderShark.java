package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import velrondevs.mocreaturesrevived.client.renderer.MoCNameplate;
import velrondevs.mocreaturesrevived.entity.aquatic.MoCEntityShark;

public class MoCRenderShark extends MobRenderer<MoCEntityShark, EntityModel<MoCEntityShark>> {

    public MoCRenderShark(EntityRendererProvider.Context context, EntityModel<MoCEntityShark> model, float shadow) {
        super(context, model, shadow);
    }

    @Override
    public void render(MoCEntityShark entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
        if (entity.renderName()) {
            MoCNameplate.render(entity, entity.getPetName(), -50, poseStack, buffer, packedLight);
        }
    }

    @Override
    protected void scale(MoCEntityShark entity, PoseStack poseStack, float partialTicks) {
        float f = entity.getEdad() * 0.01F;
        poseStack.scale(f, f, f);
    }

    @Override
    public ResourceLocation getTextureLocation(MoCEntityShark entity) {
        return entity.getTexture();
    }
}
