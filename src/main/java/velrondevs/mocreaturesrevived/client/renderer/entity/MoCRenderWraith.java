package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import velrondevs.mocreaturesrevived.client.model.MoCModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

import net.minecraft.resources.Identifier;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityWraith;

/** La transparencia del espectro la aplica MoCModelWraith. */
public class MoCRenderWraith<T extends MoCEntityWraith> extends MoCBaseRenderer<T, MoCModel<T>> {

    public MoCRenderWraith(EntityRendererProvider.Context context, MoCModel<T> model, float shadow) {
        super(context, model, shadow);
    }

    @Override
    public Identifier getTextureLocation(T entity) {
        return entity.getTexture();
    }
}
