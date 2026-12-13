package velrondevs.mocreaturesrevived.entity.aquatic;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

public class MoCEntityCod extends MoCEntityMediumFish {

    public MoCEntityCod(EntityType<? extends MoCEntityCod> type, Level level) {
        super(type, level);
        this.setTypeMoC(2);
    }

    @Override
    public Identifier getTexture() {
        return MoCreaturesRevived.id("textures/models/mediumfish_cod.png");
    }

    @Override
    protected int getEggNumber() {
        return 71;
    }
}
