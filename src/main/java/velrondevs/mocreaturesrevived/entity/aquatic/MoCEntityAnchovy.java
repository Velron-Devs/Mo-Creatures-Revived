package velrondevs.mocreaturesrevived.entity.aquatic;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

public class MoCEntityAnchovy extends MoCEntitySmallFish {

    public MoCEntityAnchovy(EntityType<? extends MoCEntityAnchovy> type, Level level) {
        super(type, level);
        this.setTypeMoC(1);
    }

    @Override
    public ResourceLocation getTexture() {
        return MoCreaturesRevived.id("textures/models/smallfish_anchovy.png");
    }

    @Override
    protected int getEggNumber() {
        return 80;
    }
}
