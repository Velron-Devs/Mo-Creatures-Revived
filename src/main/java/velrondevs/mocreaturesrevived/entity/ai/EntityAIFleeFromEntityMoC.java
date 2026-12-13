package velrondevs.mocreaturesrevived.entity.ai;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import velrondevs.mocreaturesrevived.entity.IMoCEntity;
import velrondevs.mocreaturesrevived.entity.MoCEntityAquatic;

import java.util.EnumSet;
import java.util.List;
import java.util.function.Predicate;

public class EntityAIFleeFromEntityMoC extends Goal {

    protected final PathfinderMob entity;
    private final double farSpeed;
    private final double nearSpeed;
    protected Entity closestLivingEntity;
    private final float avoidDistance;
    private final Predicate<Entity> avoidTargetSelector;

    private double randPosX;
    private double randPosY;
    private double randPosZ;

    public EntityAIFleeFromEntityMoC(PathfinderMob mob, Predicate<Entity> targetSelector, float searchDistance, double farSpeed,
            double nearSpeed) {
        this.entity = mob;
        this.avoidTargetSelector = targetSelector;
        this.avoidDistance = searchDistance;
        this.farSpeed = farSpeed;
        this.nearSpeed = nearSpeed;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.entity instanceof IMoCEntity moc && moc.isNotScared()) {
            return false;
        }

        if (this.entity instanceof MoCEntityAquatic && !this.entity.isInWater()) {
            return false;
        }

        List<Entity> list = this.entity.level().getEntities(this.entity,
                this.entity.getBoundingBox().expandTowards(this.avoidDistance, 3.0D, this.avoidDistance),
                EntitySelector.NO_SPECTATORS
                        .and(other -> other.isAlive() && this.entity.getSensing().hasLineOfSight(other))
                        .and(this.avoidTargetSelector));

        if (list.isEmpty()) {
            return false;
        }
        this.closestLivingEntity = list.get(0);
        Vec3 target = RandomPositionGeneratorMoCFlyer.findRandomStableTarget(this.entity, 16, 7, this.closestLivingEntity.position());

        if (target == null || this.closestLivingEntity.distanceToSqr(target)
                < this.closestLivingEntity.distanceToSqr(this.entity)) {
            return false;
        }
        this.randPosX = target.x;
        this.randPosY = target.y;
        this.randPosZ = target.z;
        return true;
    }

    @Override
    public void start() {
        this.entity.getNavigation().moveTo(this.randPosX, this.randPosY, this.randPosZ, this.nearSpeed);
    }

    @Override
    public boolean canContinueToUse() {
        return !this.entity.getNavigation().isDone();
    }

    @Override
    public void stop() {
        this.closestLivingEntity = null;
    }

    @Override
    public void tick() {
        if (this.closestLivingEntity != null) {
            this.entity.getNavigation().setSpeedModifier(
                    this.entity.distanceToSqr(this.closestLivingEntity) < 8.0D ? this.nearSpeed : this.farSpeed);
        }
    }
}
