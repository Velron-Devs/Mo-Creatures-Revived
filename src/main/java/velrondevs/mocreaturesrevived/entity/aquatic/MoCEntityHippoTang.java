package velrondevs.mocreaturesrevived.entity.aquatic;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

public class MoCEntityHippoTang extends MoCEntitySmallFish {

    public MoCEntityHippoTang(EntityType<? extends MoCEntityHippoTang> type, Level level) {
        super(type, level);
        this.setTypeMoC(6);
    }

    @Override
    public ResourceLocation getTexture() {
        return MoCreaturesRevived.id("textures/models/smallfish_hippotang.png");
    }

    @Override
    protected int getEggNumber() {
        return 85;
    }
}
