package velrondevs.mocreaturesrevived.entity.ai;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import velrondevs.mocreaturesrevived.entity.IMoCEntity;

public class EntityAIFollowAdult extends Goal {

    /** La cría que sigue al adulto. */
    private final Mob childAnimal;
    private Mob parentAnimal;
    private final double moveSpeed;
    private int delayCounter;

    public EntityAIFollowAdult(Mob animal, double speed) {
        this.childAnimal = animal;
        this.moveSpeed = speed;
    }

    @Override
    public boolean canUse() {
        if (!(this.childAnimal instanceof IMoCEntity moc) || moc.getIsAdult()) {
            return false;
        }
        Mob found = null;
        double best = Double.MAX_VALUE;

        for (Mob other : this.childAnimal.level().getEntitiesOfClass(this.childAnimal.getClass(),
                this.childAnimal.getBoundingBox().expandTowards(8.0D, 4.0D, 8.0D))) {
            if (((IMoCEntity) other).getIsAdult()) {
                double d = this.childAnimal.distanceToSqr(other);
                if (d <= best) {
                    best = d;
                    found = other;
                }
            }
        }

        if (found == null || best < 9.0D) {
            return false;
        }
        this.parentAnimal = found;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        if (((IMoCEntity) this.childAnimal).getIsAdult() || !this.parentAnimal.isAlive()) {
            return false;
        }
        double d = this.childAnimal.distanceToSqr(this.parentAnimal);
        return d >= 9.0D && d <= 256.0D;
    }

    @Override
    public void start() {
        this.delayCounter = 0;
    }

    @Override
    public void stop() {
        this.parentAnimal = null;
    }

    @Override
    public void tick() {
        if (--this.delayCounter <= 0) {
            this.delayCounter = adjustedTickDelay(10);
            this.childAnimal.getNavigation().moveTo(this.parentAnimal, this.moveSpeed);
        }
    }
}
