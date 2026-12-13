package velrondevs.mocreaturesrevived.entity.ai;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.entity.IMoCEntity;
import velrondevs.mocreaturesrevived.entity.MoCEntityMob;
import velrondevs.mocreaturesrevived.entity.ambient.MoCEntityAnt;

import java.util.EnumSet;

public class EntityAIWanderMoC2 extends Goal {

    private final PathfinderMob entity;
    private double xPosition;
    private double yPosition;
    private double zPosition;
    private final double speed;
    private int executionChance;
    private boolean mustUpdate;

    public EntityAIWanderMoC2(PathfinderMob mob, double speed) {
        this(mob, speed, 120);
    }

    public EntityAIWanderMoC2(PathfinderMob mob, double speed, int chance) {
        this.entity = mob;
        this.speed = speed;
        this.executionChance = chance;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.entity instanceof IMoCEntity moc && moc.isMovementCeased()) {
            return false;
        }
        if (this.entity.isVehicle() && !(this.entity instanceof MoCEntityAnt || this.entity instanceof MoCEntityMob)) {
            return false;
        }

        if (!this.mustUpdate) {
            if (this.entity.getNoActionTime() >= 100) {
                return false;
            }
            // las metas se evalúan cada dos ticks
            if (this.entity.getRandom().nextInt(reducedTickDelay(this.executionChance)) != 0) {
                return false;
            }
        }

        Vec3 target = RandomPositionGeneratorMoCFlyer.findRandomTarget(this.entity, 10, 12);
        if (target == null) {
            return false;
        }

        if (this.entity instanceof IMoCEntity moc && this.entity.getNavigation() instanceof PathNavigateFlyer) {
            int height = MoCTools.distanceToFloor(this.entity) + Mth.floor(target.y - this.entity.getY());
            if (height < moc.minFlyingHeight() || height > moc.maxFlyingHeight()) {
                return false;
            }
        }

        this.xPosition = target.x;
        this.yPosition = target.y;
        this.zPosition = target.z;
        this.mustUpdate = false;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return !this.entity.getNavigation().isDone() && !this.entity.isVehicle();
    }

    @Override
    public void start() {
        this.entity.getNavigation().moveTo(this.xPosition, this.yPosition, this.zPosition, this.speed);
    }

    /** Fuerza la siguiente ejecución sin azar. */
    public void makeUpdate() {
        this.mustUpdate = true;
    }

    public void setExecutionChance(int chance) {
        this.executionChance = chance;
    }
}
