package velrondevs.mocreaturesrevived.entity.ai;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import velrondevs.mocreaturesrevived.entity.IMoCEntity;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Predicate;

public class EntityAINearestAttackableTargetMoC extends EntitiAITargetMoC {

    protected final Class<? extends LivingEntity> targetClass;
    private final int targetChance;
    protected final Sorter theNearestAttackableTargetSorter;
    protected Predicate<LivingEntity> targetEntitySelector;
    protected LivingEntity targetEntity;
    private IMoCEntity theAttacker;

    public EntityAINearestAttackableTargetMoC(PathfinderMob mob, Class<? extends LivingEntity> targetClass, boolean checkSight) {
        this(mob, targetClass, checkSight, false);
    }

    public EntityAINearestAttackableTargetMoC(PathfinderMob mob, Class<? extends LivingEntity> targetClass, boolean checkSight,
            boolean onlyNearby) {
        this(mob, targetClass, 10, checkSight, onlyNearby, null);
    }

    public EntityAINearestAttackableTargetMoC(PathfinderMob mob, Class<? extends LivingEntity> targetClass, int chance,
            boolean checkSight, boolean onlyNearby, @Nullable Predicate<LivingEntity> selector) {
        super(mob, checkSight, onlyNearby);
        if (mob instanceof IMoCEntity moc) {
            this.theAttacker = moc;
        }
        this.targetClass = targetClass;
        this.targetChance = chance;
        this.theNearestAttackableTargetSorter = new Sorter(mob);
        this.setFlags(EnumSet.of(Flag.TARGET));
        this.targetEntitySelector = target -> {
            if (selector != null && !selector.test(target)) {
                return false;
            }
            if (target instanceof Player player) {
                double distance = getTargetDistance();
                if (player.isShiftKeyDown()) {
                    distance *= 0.8D;
                }
                if (player.isInvisible()) {
                    distance *= 0.7F * Math.max(0.1F, player.getArmorCoverPercentage());
                }
                if (player.distanceTo(this.taskOwner) > distance) {
                    return false;
                }
            }
            return isSuitableTarget(target, false);
        };
    }

    @Override
    public boolean canUse() {
        if (this.theAttacker != null && (this.theAttacker.isMovementCeased() || !this.theAttacker.isNotScared())) {
            return false;
        }
        if (this.targetChance > 0 && this.taskOwner.getRandom().nextInt(reducedTickDelay(this.targetChance)) != 0) {
            return false;
        }
        double distance = this.getTargetDistance();
        List<? extends LivingEntity> list = this.taskOwner.level().getEntitiesOfClass(this.targetClass,
                this.taskOwner.getBoundingBox().expandTowards(distance, 4.0D, distance),
                entity -> EntitySelector.NO_SPECTATORS.test(entity) && this.targetEntitySelector.test(entity));
        if (list.isEmpty()) {
            return false;
        }
        this.targetEntity = list.stream().min(this.theNearestAttackableTargetSorter).orElseThrow();
        return !(this.targetEntity instanceof Player) || this.theAttacker == null || this.theAttacker.shouldAttackPlayers();
    }

    @Override
    public void start() {
        this.taskOwner.setTarget(this.targetEntity);
        super.start();
    }

    public static class Sorter implements Comparator<Entity> {

        private final Entity entity;

        public Sorter(Entity entity) {
            this.entity = entity;
        }

        @Override
        public int compare(Entity first, Entity second) {
            return Double.compare(this.entity.distanceToSqr(first), this.entity.distanceToSqr(second));
        }
    }
}
