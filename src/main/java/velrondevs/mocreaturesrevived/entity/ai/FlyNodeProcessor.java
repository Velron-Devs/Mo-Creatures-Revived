package velrondevs.mocreaturesrevived.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.level.pathfinder.Target;
import net.minecraft.world.phys.AABB;

/** Evaluador de nodos para vuelo: cualquier hueco de aire donde quepa la criatura. */
public class FlyNodeProcessor extends NodeEvaluator {

    @Override
    public Node getStart() {
        AABB box = this.mob.getBoundingBox();
        return openNode(Mth.floor(box.minX), Mth.floor(box.minY + 0.5D), Mth.floor(box.minZ));
    }

    @Override
    public Target getTarget(double x, double y, double z) {
        double half = this.mob.getBbWidth() / 2.0F;
        return this.getTargetNodeAt(x - half, y + 0.5D, z - half);
    }

    @Override
    public int getNeighbors(Node[] options, Node current) {
        int count = 0;
        for (Direction direction : Direction.values()) {
            int x = current.x + direction.getStepX();
            int y = current.y + direction.getStepY();
            int z = current.z + direction.getStepZ();
            if (isFree(x, y, z) == PathType.OPEN) {
                Node node = openNode(x, y, z);
                if (!node.closed) {
                    options[count++] = node;
                }
            }
        }
        return count;
    }

    private Node openNode(int x, int y, int z) {
        Node node = this.getNode(x, y, z);
        node.type = PathType.OPEN;
        node.costMalus = 0.0F;
        return node;
    }

    private PathType isFree(int x, int y, int z) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int i = x; i < x + this.entityWidth; ++i) {
            for (int j = y; j < y + this.entityHeight; ++j) {
                for (int k = z; k < z + this.entityDepth; ++k) {
                    if (!this.currentContext.getBlockState(pos.set(i, j, k)).isAir()) {
                        return PathType.BLOCKED;
                    }
                }
            }
        }
        return PathType.OPEN;
    }

    @Override
    public PathType getPathTypeOfMob(PathfindingContext context, int x, int y, int z, Mob mob) {
        return PathType.OPEN;
    }

    @Override
    public PathType getPathType(PathfindingContext context, int x, int y, int z) {
        return PathType.OPEN;
    }
}
