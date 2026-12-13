package velrondevs.mocreaturesrevived.entity.ai;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import velrondevs.mocreaturesrevived.entity.MoCEntityAnimal;

import javax.annotation.Nullable;
import java.util.function.Predicate;

/** El cazador debe ser un MoCEntityAnimal. */
public class EntityAIHunt extends EntityAINearestAttackableTargetMoC {

    public EntityAIHunt(PathfinderMob mob, Class<? extends LivingEntity> targetClass, int chance, boolean checkSight,
            boolean onlyNearby, @Nullable Predicate<LivingEntity> predicate) {
        super(mob, targetClass, chance, checkSight, onlyNearby, predicate);
    }

    public EntityAIHunt(PathfinderMob mob, Class<? extends LivingEntity> targetClass, boolean checkSight) {
        this(mob, targetClass, checkSight, false);
    }

    public EntityAIHunt(PathfinderMob mob, Class<? extends LivingEntity> targetClass, boolean checkSight, boolean onlyNearby) {
        this(mob, targetClass, 10, checkSight, onlyNearby, null);
    }

    @Override
    public boolean canUse() {
        return ((MoCEntityAnimal) this.taskOwner).getIsHunting() && super.canUse();
    }
}
