package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityHorseMob;

public class MoCRenderHorseMob extends MobRenderer<MoCEntityHorseMob, EntityModel<MoCEntityHorseMob>> {

    public MoCRenderHorseMob(EntityRendererProvider.Context context, EntityModel<MoCEntityHorseMob> model) {
        super(context, model, 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(MoCEntityHorseMob entity) {
        return entity.getTexture();
    }
}
