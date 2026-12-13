package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import velrondevs.mocreaturesrevived.client.model.MoCModelGoat;
import velrondevs.mocreaturesrevived.client.renderer.MoCNameplate;
import velrondevs.mocreaturesrevived.client.renderer.state.MoCRenderState;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityGoat;

public class MoCRenderGoat extends MoCBaseRenderer<MoCEntityGoat, MoCModelGoat<MoCEntityGoat>> {

    float depth = 0F;

    public MoCRenderGoat(EntityRendererProvider.Context context, MoCModelGoat<MoCEntityGoat> model, float shadow) {
        super(context, model, shadow);
    }

    @Override
    public Identifier getTextureLocation(MoCEntityGoat entity) {
        return entity.getTexture();
    }

    @Override
    protected void scale(MoCEntityGoat entity, PoseStack poseStack, float partialTicks) {
        this.model.typeInt = entity.getTypeMoC();
        this.model.edad = entity.getEdad() * 0.01F;
        this.model.bleat = entity.getBleating();
        this.model.attacking = entity.getAttacking();
        this.model.legMov = entity.legMovement();
        this.model.earMov = entity.earMovement();
        this.model.tailMov = entity.tailMovement();
        this.model.eatMov = entity.mouthMovement();

        poseStack.translate(0.0F, this.depth, 0.0F);
        float f = entity.getEdad() * 0.01F;
        poseStack.scale(f, f, f);
    }

    @Override
    public void submit(MoCRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, poseStack, collector, camera);
        MoCEntityGoat entity = entityOf(state);
        if (entity.renderName()) {
            int yOff = (byte) (-15 + (-40 * entity.getEdad() * 0.01F));
            MoCNameplate.submit(entity, entity.getPetName(), yOff, poseStack, collector, camera.yRot, state.lightCoords);
        }
    }
}
