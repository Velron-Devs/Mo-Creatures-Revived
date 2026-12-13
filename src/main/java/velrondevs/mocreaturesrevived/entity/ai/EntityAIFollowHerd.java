package velrondevs.mocreaturesrevived.entity.ai;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import velrondevs.mocreaturesrevived.entity.IMoCEntity;

public class EntityAIFollowHerd extends Goal {

    private final Mob theAnimal;
    private Mob herdAnimal;
    private final double moveSpeed;
    private final double maxRange;
    private final double minRange;
    private int delayCounter;
    private int executionChance;

    public EntityAIFollowHerd(Mob animal, double speed, double minRange, double maxRange, int chance) {
        this.theAnimal = animal;
        this.moveSpeed = speed;
        this.minRange = minRange;
        this.maxRange = maxRange;
        this.executionChance = chance;
    }

    public EntityAIFollowHerd(Mob animal, double speed) {
        this(animal, speed, 4D, 20D, 120);
    }

    @Override
    public boolean canUse() {
        if (this.theAnimal.getRandom().nextInt(reducedTickDelay(this.executionChance)) != 0) {
            return false;
        }

        Mob found = null;
        double best = Double.MAX_VALUE;
        for (Mob other : this.theAnimal.level().getEntitiesOfClass(this.theAnimal.getClass(),
                this.theAnimal.getBoundingBox().expandTowards(this.maxRange, 4.0D, this.maxRange))) {
            double d = this.theAnimal.distanceToSqr(other);
            if (d >= this.minRange && this.theAnimal != other) {
                best = d;
                found = other;
            }
        }

        if (found == null || best < this.maxRange) {
            return false;
        }
        this.herdAnimal = found;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        if (this.theAnimal instanceof IMoCEntity moc && moc.isMovementCeased()) {
            return false;
        }
        if (!this.herdAnimal.isAlive()) {
            return false;
        }
        double d = this.theAnimal.distanceToSqr(this.herdAnimal);
        return d >= this.minRange && d <= this.maxRange;
    }

    @Override
    public void start() {
        this.delayCounter = 0;
    }

    @Override
    public void stop() {
        this.herdAnimal = null;
    }

    @Override
    public void tick() {
        if (--this.delayCounter <= 0) {
            this.delayCounter = adjustedTickDelay(20);
            this.theAnimal.getNavigation().moveTo(this.herdAnimal, this.moveSpeed);
        }
    }

    public void setExecutionChance(int chance) {
        this.executionChance = chance;
    }
}
