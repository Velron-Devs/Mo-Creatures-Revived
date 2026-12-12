package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityWWolf;

public class MoCRenderWWolf extends MobRenderer<MoCEntityWWolf, EntityModel<MoCEntityWWolf>> {

    public MoCRenderWWolf(EntityRendererProvider.Context context, EntityModel<MoCEntityWWolf> model, float shadow) {
        super(context, model, shadow);
    }

    @Override
    public ResourceLocation getTextureLocation(MoCEntityWWolf entity) {
        return entity.getTexture();
    }
}
