package velrondevs.mocreaturesrevived.entity.aquatic;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

public class MoCEntityGoldFish extends MoCEntitySmallFish {

    public MoCEntityGoldFish(EntityType<? extends MoCEntityGoldFish> type, Level level) {
        super(type, level);
        this.setTypeMoC(5);
    }

    @Override
    public Identifier getTexture() {
        return MoCreaturesRevived.id("textures/models/smallfish_goldfish.png");
    }

    @Override
    protected int getEggNumber() {
        return 84;
    }
}
