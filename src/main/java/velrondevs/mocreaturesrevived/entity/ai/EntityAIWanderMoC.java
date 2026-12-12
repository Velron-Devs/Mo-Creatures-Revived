package velrondevs.mocreaturesrevived.entity.ai;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import velrondevs.mocreaturesrevived.entity.IMoCEntity;

public class EntityAIWanderMoC extends RandomStrollGoal {

    public EntityAIWanderMoC(PathfinderMob mob, double speed) {
        super(mob, speed);
    }

    @Override
    public boolean canUse() {
        if (this.mob instanceof IMoCEntity moc && moc.isMovementCeased()) {
            return false;
        }
        return super.canUse();
    }
}
