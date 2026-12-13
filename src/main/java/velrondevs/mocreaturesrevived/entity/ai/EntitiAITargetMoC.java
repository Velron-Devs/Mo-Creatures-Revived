package velrondevs.mocreaturesrevived.entity.ai;

import net.minecraft.world.entity.EntityTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.scores.Team;
import velrondevs.mocreaturesrevived.entity.MoCEntityAnimal;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityOgre;

public abstract class EntitiAITargetMoC extends Goal {

    protected final PathfinderMob taskOwner;
    /** Si es true, el objetivo debe verse. */
    protected boolean shouldCheckSight;
    /** Si es true, solo objetivos alcanzables con poco esfuerzo. */
    private final boolean nearbyOnly;
    /** Con nearbyOnly: 0 sin objetivo, 1 cercano, 2 demasiado lejos. */
    private int targetSearchStatus;
    private int targetSearchDelay;
    private int targetUnseenTicks;

    public EntitiAITargetMoC(PathfinderMob mob, boolean checkSight, boolean onlyNearby) {
        this.taskOwner = mob;
        this.shouldCheckSight = checkSight;
        this.nearbyOnly = onlyNearby;
    }

    public EntitiAITargetMoC(PathfinderMob mob, boolean checkSight) {
        this(mob, checkSight, false);
    }

    /** ¿Es un objetivo válido? */
    public static boolean isSuitableTarget(Mob attacker, LivingEntity target, boolean includeInvincibles, boolean checkSight) {
        if (target == null || target == attacker || !target.isAlive() || target.is(EntityTypes.GHAST)) {
            return false;
        }
        if (attacker instanceof MoCEntityAnimal mocAttacker && !(target instanceof Player)) {
            if (!mocAttacker.canAttackTarget(target)) {
                return false;
            }
            // no atacar a otros domesticados
            if (mocAttacker.getIsTamed() && target instanceof MoCEntityAnimal animal && animal.getIsTamed()) {
                return false;
            }
        }
        Team team = attacker.getTeam();
        if (team != null && target.getTeam() == team) {
            return false;
        }
        if (attacker instanceof OwnableEntity ownable && ownable.getOwnerReference() != null) {
            if (target instanceof OwnableEntity other && ownable.getOwnerReference().equals(other.getOwnerReference())) {
                return false;
            }
            if (target == ownable.getOwner()) {
                return false;
            }
        } else if (target instanceof Player player && includeInvincibles && player.getAbilities().invulnerable) {
            return false;
        }

        return !checkSight || attacker.getSensing().hasLineOfSight(target);
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = this.taskOwner.getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }
        Team team = this.taskOwner.getTeam();
        if (team != null && target.getTeam() == team) {
            return false;
        }
        double distance = this.getTargetDistance();
        if (this.taskOwner.distanceToSqr(target) > distance * distance) {
            return false;
        }
        if (this.shouldCheckSight) {
            if (this.taskOwner.getSensing().hasLineOfSight(target)) {
                this.targetUnseenTicks = 0;
            } else if (++this.targetUnseenTicks > reducedTickDelay(60)) {
                return false;
            }
        }
        return !(target instanceof Player player) || !player.getAbilities().invulnerable;
    }

    protected double getTargetDistance() {
        if (this.taskOwner instanceof MoCEntityOgre ogre) {
            return ogre.getAttackRange();
        }
        AttributeInstance attribute = this.taskOwner.getAttribute(Attributes.FOLLOW_RANGE);
        return attribute == null ? 16.0D : attribute.getValue();
    }

    @Override
    public void start() {
        this.targetSearchStatus = 0;
        this.targetSearchDelay = 0;
        this.targetUnseenTicks = 0;
    }

    @Override
    public void stop() {
        this.taskOwner.setTarget(null);
    }

    protected boolean isSuitableTarget(LivingEntity target, boolean includeInvincibles) {
        if (!isSuitableTarget(this.taskOwner, target, includeInvincibles, this.shouldCheckSight)) {
            return false;
        }
        if (!this.taskOwner.isWithinHome(target.blockPosition())) {
            return false;
        }
        if (this.nearbyOnly) {
            if (--this.targetSearchDelay <= 0) {
                this.targetSearchStatus = 0;
            }
            if (this.targetSearchStatus == 0) {
                this.targetSearchStatus = this.canEasilyReach(target) ? 1 : 2;
            }
            return this.targetSearchStatus != 2;
        }
        return true;
    }

    /** ¿Hay un camino corto hasta el objetivo? */
    private boolean canEasilyReach(LivingEntity target) {
        this.targetSearchDelay = 10 + this.taskOwner.getRandom().nextInt(5);
        Path path = this.taskOwner.getNavigation().createPath(target, 0);
        if (path == null) {
            return false;
        }
        Node node = path.getEndNode();
        if (node == null) {
            return false;
        }
        int i = node.x - Mth.floor(target.getX());
        int j = node.z - Mth.floor(target.getZ());
        return i * i + j * j <= 2.25D;
    }
}
