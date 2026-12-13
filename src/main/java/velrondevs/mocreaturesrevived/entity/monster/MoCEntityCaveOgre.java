package velrondevs.mocreaturesrevived.entity.monster;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import velrondevs.mocreaturesrevived.config.MoCConfig;

public class MoCEntityCaveOgre extends MoCEntityOgre {

    public MoCEntityCaveOgre(EntityType<? extends MoCEntityCaveOgre> type, Level level) {
        super(type, level);
        this.texture = "ogreblue.png";
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MoCEntityOgre.createAttributes().add(Attributes.MAX_HEALTH, 50.0D);
    }

    @Override
    public float getDestroyForce() {
        return MoCConfig.caveOgreStrength;
    }

    @Override
    protected boolean isHarmedByDaylight() {
        return true;
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason reason) {
        return !level.canSeeSky(this.blockPosition()) && this.getY() < 50D && super.checkSpawnRules(level, reason);
    }
}
