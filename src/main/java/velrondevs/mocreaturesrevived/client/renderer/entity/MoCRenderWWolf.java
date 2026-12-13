package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import velrondevs.mocreaturesrevived.client.model.MoCModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

import net.minecraft.resources.Identifier;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityWWolf;

public class MoCRenderWWolf extends MoCBaseRenderer<MoCEntityWWolf, MoCModel<MoCEntityWWolf>> {

    public MoCRenderWWolf(EntityRendererProvider.Context context, MoCModel<MoCEntityWWolf> model, float shadow) {
        super(context, model, shadow);
    }

    @Override
    public Identifier getTextureLocation(MoCEntityWWolf entity) {
        return entity.getTexture();
    }
}
