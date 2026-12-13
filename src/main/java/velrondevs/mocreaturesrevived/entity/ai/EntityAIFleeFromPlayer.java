package velrondevs.mocreaturesrevived.entity.ai;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import velrondevs.mocreaturesrevived.entity.IMoCEntity;

import java.util.EnumSet;

public class EntityAIFleeFromPlayer extends Goal {

    private final PathfinderMob mob;
    protected double speed;
    protected double distance;
    private double randPosX;
    private double randPosY;
    private double randPosZ;

    public EntityAIFleeFromPlayer(PathfinderMob mob, double speed, double distanceToCheck) {
        this.mob = mob;
        this.distance = distanceToCheck;
        this.speed = speed;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.mob instanceof IMoCEntity moc && moc.isNotScared()) {
            return false;
        }

        if (!this.IsNearPlayer(this.distance)) {
            return false;
        }
        Vec3 target = RandomPositionGeneratorMoCFlyer.findRandomStableTarget(this.mob, 5, 4, null);
        if (target == null) {
            return false;
        }
        this.randPosX = target.x;
        this.randPosY = target.y;
        this.randPosZ = target.z;
        return true;
    }

    protected boolean IsNearPlayer(double d) {
        return this.mob.level().getNearestPlayer(this.mob, d) != null;
    }

    @Override
    public void start() {
        this.mob.getNavigation().moveTo(this.randPosX, this.randPosY, this.randPosZ, this.speed);
    }

    @Override
    public boolean canContinueToUse() {
        return !this.mob.getNavigation().isDone();
    }
}
