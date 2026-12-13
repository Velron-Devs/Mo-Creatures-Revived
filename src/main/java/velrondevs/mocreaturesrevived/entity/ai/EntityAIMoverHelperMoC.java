package velrondevs.mocreaturesrevived.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.entity.IMoCEntity;
import velrondevs.mocreaturesrevived.entity.MoCEntityAquatic;

/** Control de movimiento para criaturas terrestres, voladoras y nadadoras. */
public class EntityAIMoverHelperMoC extends MoveControl {

    private final PathfinderMob creature;

    public EntityAIMoverHelperMoC(PathfinderMob mob) {
        super(mob);
        this.creature = mob;
    }

    private void tickOnGround() {
        if (this.operation == Operation.STRAFE) {
            float attribute = (float) this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED);
            float speed = (float) this.speedModifier * attribute;
            float forward = this.strafeForwards;
            float strafe = this.strafeRight;
            float length = Mth.sqrt(forward * forward + strafe * strafe);

            if (length < 1.0F) {
                length = 1.0F;
            }

            length = speed / length;
            forward *= length;
            strafe *= length;
            float sin = Mth.sin(this.mob.getYRot() * Mth.DEG_TO_RAD);
            float cos = Mth.cos(this.mob.getYRot() * Mth.DEG_TO_RAD);
            float dx = forward * cos - strafe * sin;
            float dz = strafe * cos + forward * sin;
            PathNavigation navigation = this.mob.getNavigation();

            if (navigation != null) {
                NodeEvaluator evaluator = navigation.getNodeEvaluator();
                if (evaluator != null && evaluator.getPathType(this.mob,
                        BlockPos.containing(this.mob.getX() + dx, this.mob.getY(), this.mob.getZ() + dz)) != PathType.WALKABLE) {
                    this.strafeForwards = 1.0F;
                    this.strafeRight = 0.0F;
                    speed = attribute;
                }
            }

            this.mob.setSpeed(speed);
            this.mob.setZza(this.strafeForwards);
            this.mob.setXxa(this.strafeRight);
            this.operation = Operation.WAIT;
        } else if (this.operation == Operation.MOVE_TO) {
            this.operation = Operation.WAIT;
            double dx = this.wantedX - this.mob.getX();
            double dz = this.wantedZ - this.mob.getZ();
            double dy = this.wantedY - this.mob.getY();

            if (dx * dx + dy * dy + dz * dz < 2.5000003E-7D) {
                this.mob.setZza(0.0F);
                return;
            }

            float yaw = (float) (Mth.atan2(dz, dx) * (180D / Math.PI)) - 90.0F;
            this.mob.setYRot(this.rotlerp(this.mob.getYRot(), yaw, 20.0F));
            this.mob.setSpeed((float) (this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED)));

            if (dy > this.mob.maxUpStep() && dx * dx + dz * dz < Math.max(1.0F, this.mob.getBbWidth())) {
                this.mob.getJumpControl().jump();
            }
        } else {
            this.mob.setZza(0.0F);
        }
    }

    @Override
    public void tick() {
        boolean isFlyer = this.creature instanceof IMoCEntity moc && moc.isFlyer();
        boolean isSwimmer = this.creature.isInWater();
        float limitAngle = 90F;
        if (!isFlyer && !isSwimmer) {
            tickOnGround();
            return;
        }

        if (isFlyer && !this.creature.isVehicle()) {
            this.flyingMovementUpdate();
        }

        if (isSwimmer) {
            this.swimmerMovementUpdate();
            limitAngle = 30F;
        }
        if (this.operation == Operation.MOVE_TO && !this.creature.getNavigation().isDone()) {
            double dx = this.wantedX - this.creature.getX();
            double dy = this.wantedY - this.creature.getY();
            double dz = this.wantedZ - this.creature.getZ();
            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (dist < 0.5D) {
                this.mob.setZza(0.0F);
                this.creature.getNavigation().stop();
                return;
            }
            dy /= dist;
            float yaw = (float) (Math.atan2(dz, dx) * 180.0D / Math.PI) - 90.0F;
            this.creature.setYRot(this.rotlerp(this.creature.getYRot(), yaw, limitAngle));
            this.creature.yBodyRot = this.creature.getYRot();
            float target = (float) (this.speedModifier * this.creature.getAttributeValue(Attributes.MOVEMENT_SPEED));
            this.creature.setSpeed(this.creature.getSpeed() + (target - this.creature.getSpeed()) * 0.125F);
            double wobble = Math.sin((this.creature.tickCount + this.creature.getId()) * 0.75D) * 0.01D;
            double cos = Math.cos(this.creature.getYRot() * Mth.DEG_TO_RAD);
            double sin = Math.sin(this.creature.getYRot() * Mth.DEG_TO_RAD);
            this.creature.setDeltaMovement(this.creature.getDeltaMovement().add(
                    wobble * cos,
                    wobble * (sin + cos) * 0.25D + this.creature.getSpeed() * dy * 1.5D,
                    wobble * sin));
        }
    }

    /** Lleva a las criaturas voladoras a su altura de vuelo. */
    private void flyingMovementUpdate() {
        IMoCEntity moc = (IMoCEntity) this.creature;
        Vec3 motion = this.creature.getDeltaMovement();
        double y = motion.y;
        if (moc.getIsFlying()) {
            int distY = MoCTools.distanceToFloor(this.creature);
            if (distY <= moc.minFlyingHeight()
                    && (this.creature.horizontalCollision || this.creature.getRandom().nextInt(100) == 0)) {
                y += 0.02D;
            }
            if (distY > moc.maxFlyingHeight() || this.creature.getRandom().nextInt(150) == 0) {
                y -= 0.02D;
            }
        } else if (y < 0) {
            y *= 0.6D;
        }
        this.creature.setDeltaMovement(motion.x, y, motion.z);
    }

    /** Hace flotar a las criaturas en el agua a su profundidad. */
    private void swimmerMovementUpdate() {
        if (this.creature.isVehicle() || !(this.creature instanceof IMoCEntity moc)) {
            return;
        }

        double distToSurface = MoCTools.waterSurfaceAtGivenEntity(this.creature) - this.creature.getY();
        if (distToSurface > moc.getDivingDepth()) {
            Vec3 motion = this.creature.getDeltaMovement();
            this.creature.setDeltaMovement(motion.x, Math.max(motion.y, 0D) + 0.001D + distToSurface * 0.01D, motion.z);
        }

        if (!this.creature.getNavigation().isDone() && this.creature.horizontalCollision) {
            if (this.creature instanceof MoCEntityAquatic) {
                Vec3 motion = this.creature.getDeltaMovement();
                this.creature.setDeltaMovement(motion.x, 0.05D, motion.z);
            } else {
                moc.forceEntityJump();
            }
        }

        LivingEntity target = this.creature.getTarget();
        if (target != null && target.getY() < this.wantedY - 0.5D && this.creature.distanceTo(target) < 10F) {
            Vec3 motion = this.creature.getDeltaMovement();
            if (motion.y < -0.1D) {
                this.creature.setDeltaMovement(motion.x, -0.1D, motion.z);
            }
        }
    }
}
