package velrondevs.mocreaturesrevived.entity.ai;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class PathNavigateFlyer extends PathNavigation {

    public PathNavigateFlyer(Mob mob, Level level) {
        super(mob, level);
    }

    @Override
    protected PathFinder createPathFinder(int maxVisitedNodes) {
        this.nodeEvaluator = new FlyNodeProcessor();
        return new PathFinder(this.nodeEvaluator, maxVisitedNodes);
    }

    @Override
    public boolean canNavigateGround() {
        return false;
    }

    @Override
    protected boolean canUpdatePath() {
        return true;
    }

    @Override
    protected Vec3 getTempMobPos() {
        return new Vec3(this.mob.getX(), this.mob.getY() + this.mob.getBbHeight() * 0.5D, this.mob.getZ());
    }

    @Override
    protected void followThePath() {
        Vec3 position = this.getTempMobPos();
        float width = this.mob.getBbWidth() * this.mob.getBbWidth();

        if (position.distanceToSqr(this.path.getEntityPosAtNode(this.mob, this.path.getNextNodeIndex())) < width) {
            this.path.advance();
        }

        for (int i = Math.min(this.path.getNextNodeIndex() + 6, this.path.getNodeCount() - 1); i > this.path.getNextNodeIndex(); --i) {
            Vec3 point = this.path.getEntityPosAtNode(this.mob, i);
            if (point.distanceToSqr(position) <= 36.0D && this.canMoveDirectly(position, point)) {
                this.path.setNextNodeIndex(i);
                break;
            }
        }

        this.doStuckDetection(position);
    }

    @Override
    protected boolean canMoveDirectly(Vec3 from, Vec3 to) {
        Vec3 end = new Vec3(to.x, to.y + this.mob.getBbHeight() * 0.5D, to.z);
        return this.level.clip(new ClipContext(from, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this.mob))
                .getType() == HitResult.Type.MISS;
    }
}
