package velrondevs.mocreaturesrevived.entity.ai;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.phys.Vec3;
import velrondevs.mocreaturesrevived.entity.IMoCEntity;

public class EntityAIPanicMoC extends PanicGoal {

    public EntityAIPanicMoC(PathfinderMob mob, double speed) {
        super(mob, speed);
    }

    @Override
    public boolean canUse() {
        if (this.mob instanceof IMoCEntity moc && moc.isNotScared()) {
            return false;
        }
        return super.canUse();
    }

    /** Como en 1.12.2: cualquier agresor o estar en llamas. */
    @Override
    protected boolean shouldPanic() {
        return this.mob.getLastHurtByMob() != null || this.mob.isOnFire();
    }

    /** Generador propio: el vanilla actual descarta posiciones en el agua. */
    @Override
    protected boolean findRandomPosition() {
        Vec3 target = RandomPositionGeneratorMoCFlyer.findRandomStableTarget(this.mob, 5, 4, null);
        if (target == null) {
            return false;
        }
        this.posX = target.x;
        this.posY = target.y;
        this.posZ = target.z;
        return true;
    }
}
