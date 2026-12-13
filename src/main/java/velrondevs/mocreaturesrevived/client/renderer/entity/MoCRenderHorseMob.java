package velrondevs.mocreaturesrevived.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import velrondevs.mocreaturesrevived.client.model.MoCModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

import net.minecraft.resources.Identifier;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityHorseMob;

public class MoCRenderHorseMob extends MoCBaseRenderer<MoCEntityHorseMob, MoCModel<MoCEntityHorseMob>> {

    public MoCRenderHorseMob(EntityRendererProvider.Context context, MoCModel<MoCEntityHorseMob> model) {
        super(context, model, 0.5F);
    }

    @Override
    public Identifier getTextureLocation(MoCEntityHorseMob entity) {
        return entity.getTexture();
    }
}
