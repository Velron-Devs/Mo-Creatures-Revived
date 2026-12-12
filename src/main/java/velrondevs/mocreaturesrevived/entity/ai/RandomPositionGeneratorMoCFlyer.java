package velrondevs.mocreaturesrevived.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public class RandomPositionGeneratorMoCFlyer {

    /** Posición aleatoria a xz (horizontal) e y (vertical) bloques. */
    @Nullable
    public static Vec3 findRandomTarget(PathfinderMob mob, int xz, int y) {
        return findRandomTargetBlock(mob, xz, y, null, false);
    }

    @Nullable
    public static Vec3 findRandomTargetBlockTowards(PathfinderMob mob, int xz, int y, Vec3 target) {
        return findRandomTargetBlock(mob, xz, y, target.subtract(mob.getX(), mob.getY(), mob.getZ()), false);
    }

    @Nullable
    public static Vec3 findRandomTargetBlockAwayFrom(PathfinderMob mob, int xz, int y, Vec3 target) {
        return findRandomTargetBlock(mob, xz, y, mob.position().subtract(target), false);
    }

    /** Como las anteriores pero exigiendo un destino estable (RandomPositionGenerator de 1.12.2). */
    @Nullable
    public static Vec3 findRandomStableTarget(PathfinderMob mob, int xz, int y, @Nullable Vec3 awayFrom) {
        return findRandomTargetBlock(mob, xz, y, awayFrom == null ? null : mob.position().subtract(awayFrom), true);
    }

    @Nullable
    private static Vec3 findRandomTargetBlock(PathfinderMob mob, int xz, int y, @Nullable Vec3 direction, boolean stable) {
        RandomSource random = mob.getRandom();
        boolean found = false;
        int bestX = 0;
        int bestY = 0;
        int bestZ = 0;
        float bestWeight = -99999.0F;
        boolean nearHome = false;

        if (mob.hasRestriction()) {
            double distance = mob.getRestrictCenter().distSqr(mob.blockPosition()) + 4.0D;
            double max = mob.getRestrictRadius() + xz;
            nearHome = distance < max * max;
        }

        for (int attempt = 0; attempt < 10; ++attempt) {
            int dx = random.nextInt(2 * xz + 1) - xz;
            int dy = random.nextInt(2 * y + 1) - y;
            int dz = random.nextInt(2 * xz + 1) - xz;

            if (direction == null || dx * direction.x + dz * direction.z >= 0.0D) {
                if (mob.hasRestriction() && xz > 1) {
                    BlockPos home = mob.getRestrictCenter();
                    dx += mob.getX() > home.getX() ? -random.nextInt(xz / 2) : random.nextInt(xz / 2);
                    dz += mob.getZ() > home.getZ() ? -random.nextInt(xz / 2) : random.nextInt(xz / 2);
                }

                BlockPos pos = new BlockPos(Mth.floor(dx + mob.getX()), Mth.floor(dy + mob.getY()), Mth.floor(dz + mob.getZ()));

                if ((!nearHome || mob.isWithinRestriction(pos)) && (!stable || mob.getNavigation().isStableDestination(pos))) {
                    float weight = mob.getWalkTargetValue(pos);
                    if (weight > bestWeight) {
                        bestWeight = weight;
                        bestX = dx;
                        bestY = dy;
                        bestZ = dz;
                        found = true;
                    }
                }
            }
        }

        return found ? new Vec3(bestX + mob.getX(), bestY + mob.getY(), bestZ + mob.getZ()) : null;
    }
}
