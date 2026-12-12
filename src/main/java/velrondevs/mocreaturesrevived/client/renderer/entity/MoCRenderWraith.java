package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityWraith;

/** La transparencia del espectro la aplica MoCModelWraith. */
public class MoCRenderWraith<T extends MoCEntityWraith> extends MobRenderer<T, EntityModel<T>> {

    public MoCRenderWraith(EntityRendererProvider.Context context, EntityModel<T> model, float shadow) {
        super(context, model, shadow);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return entity.getTexture();
    }
}
