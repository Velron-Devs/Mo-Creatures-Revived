package velrondevs.mocreaturesrevived.entity.aquatic;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

public class MoCEntityAngelFish extends MoCEntitySmallFish {

    public MoCEntityAngelFish(EntityType<? extends MoCEntityAngelFish> type, Level level) {
        super(type, level);
        this.setTypeMoC(2);
    }

    @Override
    public ResourceLocation getTexture() {
        return MoCreaturesRevived.id("textures/models/smallfish_angelfish.png");
    }

    @Override
    protected int getEggNumber() {
        return 81;
    }
}
