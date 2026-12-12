package velrondevs.mocreaturesrevived.entity.aquatic;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

public class MoCEntityClownFish extends MoCEntitySmallFish {

    public MoCEntityClownFish(EntityType<? extends MoCEntityClownFish> type, Level level) {
        super(type, level);
        this.setTypeMoC(4);
    }

    @Override
    public ResourceLocation getTexture() {
        return MoCreaturesRevived.id("textures/models/smallfish_clownfish.png");
    }

    @Override
    protected int getEggNumber() {
        return 83;
    }
}
