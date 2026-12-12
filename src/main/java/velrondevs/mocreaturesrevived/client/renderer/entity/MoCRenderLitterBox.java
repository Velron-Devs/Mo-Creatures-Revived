package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import velrondevs.mocreaturesrevived.client.model.MoCModelLitterBox;
import velrondevs.mocreaturesrevived.entity.item.MoCEntityLitterBox;

public class MoCRenderLitterBox extends MobRenderer<MoCEntityLitterBox, MoCModelLitterBox<MoCEntityLitterBox>> {

    public MoCRenderLitterBox(EntityRendererProvider.Context context, MoCModelLitterBox<MoCEntityLitterBox> model, float shadow) {
        super(context, model, shadow);
    }

    @Override
    protected void scale(MoCEntityLitterBox entity, PoseStack poseStack, float partialTicks) {
        this.model.usedlitter = entity.getUsedLitter();
    }

    @Override
    public ResourceLocation getTextureLocation(MoCEntityLitterBox entity) {
        return entity.getTexture();
    }
}
