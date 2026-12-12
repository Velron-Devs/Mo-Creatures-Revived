package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import velrondevs.mocreaturesrevived.client.model.MoCModelGoat;
import velrondevs.mocreaturesrevived.client.renderer.MoCNameplate;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityGoat;

public class MoCRenderGoat extends MobRenderer<MoCEntityGoat, MoCModelGoat<MoCEntityGoat>> {

    float depth = 0F;

    public MoCRenderGoat(EntityRendererProvider.Context context, MoCModelGoat<MoCEntityGoat> model, float shadow) {
        super(context, model, shadow);
    }

    @Override
    public ResourceLocation getTextureLocation(MoCEntityGoat entity) {
        return entity.getTexture();
    }

    @Override
    protected void scale(MoCEntityGoat entity, PoseStack poseStack, float partialTicks) {
        poseStack.translate(0.0F, this.depth, 0.0F);
        float f = entity.getEdad() * 0.01F;
        poseStack.scale(f, f, f);
    }

    @Override
    public void render(MoCEntityGoat entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.model.typeInt = entity.getTypeMoC();
        this.model.edad = entity.getEdad() * 0.01F;
        this.model.bleat = entity.getBleating();
        this.model.attacking = entity.getAttacking();
        this.model.legMov = entity.legMovement();
        this.model.earMov = entity.earMovement();
        this.model.tailMov = entity.tailMovement();
        this.model.eatMov = entity.mouthMovement();

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
        if (entity.renderName()) {
            int yOff = (byte) (-15 + (-40 * entity.getEdad() * 0.01F));
            MoCNameplate.render(entity, entity.getPetName(), yOff, poseStack, buffer, packedLight);
        }
    }
}
