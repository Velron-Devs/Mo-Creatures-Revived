package velrondevs.mocreaturesrevived.entity.aquatic;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

public class MoCEntityManderin extends MoCEntitySmallFish {

    public MoCEntityManderin(EntityType<? extends MoCEntityManderin> type, Level level) {
        super(type, level);
        this.setTypeMoC(7);
    }

    @Override
    public ResourceLocation getTexture() {
        return MoCreaturesRevived.id("textures/models/smallfish_manderin.png");
    }

    @Override
    protected int getEggNumber() {
        return 86;
    }
}
