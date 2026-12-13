package velrondevs.mocreaturesrevived.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import velrondevs.mocreaturesrevived.entity.IMoCEntity;
import velrondevs.mocreaturesrevived.entity.IMoCTameable;

import java.util.EnumSet;

/** El animal debe implementar IMoCTameable. */
public class EntityAIFollowOwnerPlayer extends Goal {

    private final Mob thePet;
    private Player theOwner;
    private final double speed;
    private int delayCounter;
    private final float maxDist;
    private final float minDist;

    public EntityAIFollowOwnerPlayer(Mob pet, double speed, float minDist, float maxDist) {
        this.thePet = pet;
        this.speed = speed;
        this.minDist = minDist;
        this.maxDist = maxDist;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (((IMoCEntity) this.thePet).getIsSitting()) {
            return false;
        }

        Player player = EntityAITools.getIMoCTameableOwner((IMoCTameable) this.thePet);
        if (player == null) {
            return false;
        }

        double distance = this.thePet.distanceToSqr(player);
        if (distance < this.minDist * this.minDist || distance > this.maxDist * this.maxDist) {
            return false;
        }
        this.theOwner = player;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return !this.thePet.getNavigation().isDone() && this.thePet.distanceToSqr(this.theOwner) > this.maxDist * this.maxDist
                && !((IMoCEntity) this.thePet).getIsSitting();
    }

    @Override
    public void start() {
        this.delayCounter = 0;
    }

    @Override
    public void stop() {
        this.theOwner = null;
        this.thePet.getNavigation().stop();
    }

    private boolean isEmptyBlock(BlockPos pos) {
        Level level = this.thePet.level();
        BlockState state = level.getBlockState(pos);
        return state.isAir() || !state.isCollisionShapeFullBlock(level, pos);
    }

    @Override
    public void tick() {
        this.thePet.getLookControl().setLookAt(this.theOwner, 10.0F, this.thePet.getMaxHeadXRot());

        if (((IMoCEntity) this.thePet).getIsSitting() || --this.delayCounter > 0) {
            return;
        }
        this.delayCounter = adjustedTickDelay(10);

        if (this.thePet.getNavigation().moveTo(this.theOwner, this.speed) || this.thePet.isLeashed()
                || this.thePet.distanceToSqr(this.theOwner) < 144.0D) {
            return;
        }

        // teletransporte junto al dueño
        Level level = this.thePet.level();
        int i = Mth.floor(this.theOwner.getX()) - 2;
        int j = Mth.floor(this.theOwner.getZ()) - 2;
        int k = Mth.floor(this.theOwner.getBoundingBox().minY);

        for (int l = 0; l <= 4; ++l) {
            for (int i1 = 0; i1 <= 4; ++i1) {
                BlockPos below = new BlockPos(i + l, k - 1, j + i1);
                if ((l < 1 || i1 < 1 || l > 3 || i1 > 3) && level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)
                        && isEmptyBlock(below.above()) && isEmptyBlock(below.above(2))) {
                    this.thePet.snapTo(i + l + 0.5F, k, j + i1 + 0.5F, this.thePet.getYRot(), this.thePet.getXRot());
                    this.thePet.getNavigation().stop();
                    return;
                }
            }
        }
    }
}
