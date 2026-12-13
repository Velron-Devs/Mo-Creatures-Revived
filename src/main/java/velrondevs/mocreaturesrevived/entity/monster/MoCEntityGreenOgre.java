package velrondevs.mocreaturesrevived.entity.monster;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class MoCEntityGreenOgre extends MoCEntityOgre {

    public MoCEntityGreenOgre(EntityType<? extends MoCEntityGreenOgre> type, Level level) {
        super(type, level);
        this.texture = "ogregreen.png";
    }
}
