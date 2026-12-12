package velrondevs.mocreaturesrevived.world.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Torre de WorldGenTower. El original nunca la generaba, así que no está en ningún bioma;
 * queda disponible con {@code /place feature mocreaturesrevived:wyvern_tower}.
 */
public class MoCTowerFeature extends Feature<NoneFeatureConfiguration> {

    /** Peldaños de cada tramo de 8 bloques: {x, altura dentro del tramo, z}. */
    private static final int[][] STEPS = {
            {-1, 0, -4}, {-2, 0, -4}, {-4, 1, -1}, {-4, 1, -2}, {-4, 2, 1}, {-4, 2, 2}, {-2, 3, 4}, {-1, 3, 4},
            {1, 4, 4}, {2, 4, 4}, {4, 5, 2}, {4, 5, 1}, {4, 6, -1}, {4, 6, -2}, {2, 7, -4}, {1, 7, -4}};

    public MoCTowerFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        if (level.isEmptyBlock(origin.below())) {
            return false;
        }
        for (int i = 0; i < 9; i++) {
            if (level.isEmptyBlock(origin.offset(4 - i, -1, 0))) {
                return false;
            }
        }
        BlockState wall = Blocks.GRASS_BLOCK.defaultBlockState();
        for (int dy = -3; dy <= 20; dy++) {
            for (int i = -2; i <= 2; i++) {
                put(level, origin, i, dy, -5, wall);
                put(level, origin, i, dy, 5, wall);
                put(level, origin, -5, dy, i, wall);
                put(level, origin, 5, dy, i, wall);
            }
            for (int[] corner : new int[][] {{3, -4}, {4, -3}, {3, 4}, {4, 3}}) {
                put(level, origin, corner[0], dy, corner[1], wall);
                put(level, origin, -corner[0], dy, corner[1], wall);
            }
        }
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                put(level, origin, dx, -1, dz, Blocks.LAVA.defaultBlockState());
            }
        }
        BlockState brick = Blocks.SMOOTH_STONE.defaultBlockState();
        for (int section = 0; section < 24; section += 8) {
            for (int[] step : STEPS) {
                put(level, origin, step[0], section + step[1], step[2], brick);
            }
        }
        return true;
    }

    private static void put(WorldGenLevel level, BlockPos origin, int dx, int dy, int dz, BlockState state) {
        level.setBlock(origin.offset(dx, dy, dz), state, 3);
    }
}
