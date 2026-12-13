package velrondevs.mocreaturesrevived.entity.monster;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.registry.MoCItems;

public class MoCEntityFireOgre extends MoCEntityOgre {

    public MoCEntityFireOgre(EntityType<? extends MoCEntityFireOgre> type, Level level) {
        super(type, level);
        this.texture = "ogrered.png";
    }

    @Override
    public boolean isFireStarter() {
        return true;
    }

    @Override
    public float getDestroyForce() {
        return MoCConfig.fireOgreStrength;
    }

    @Override
    protected boolean isHarmedByDaylight() {
        return true;
    }

    // El original soltaba "fuego" (sin ítem, es decir nada) salvo en la tirada rara.
    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        if (this.random.nextInt(100) < MoCConfig.rareItemDropChance) {
            MoCEntityHelper.dropDefault(this, level, source, MoCItems.heartfire.get());
        }
    }
}
