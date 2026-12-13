package velrondevs.mocreaturesrevived.world.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import velrondevs.mocreaturesrevived.registry.MoCBlocks;

import java.util.ArrayList;
import java.util.List;

/** Árbol grande de la Wyvern Lair: tronco de 2x2, ramas y copas (port de MoCWorldGenBigTree). */
public class MoCBigTreeFeature extends Feature<NoneFeatureConfiguration> {

    private static final int[] OTHER_AXES = {2, 0, 0, 1, 2, 1};
    private static final int DEFAULT_HEIGHT = 20;
    private static final int LEAF_DISTANCE = 10;
    private static final double HEIGHT_ATTENUATION = 0.618D;
    private static final double BRANCH_SLOPE = 0.381D;

    public MoCBigTreeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        BlockState ground = level.getBlockState(origin.below());
        if (!ground.is(MoCBlocks.mocDirt.get()) && !ground.is(MoCBlocks.mocGrass.get())) {
            return false;
        }
        int[] base = {origin.getX(), origin.getY(), origin.getZ()};
        int heightLimit = DEFAULT_HEIGHT;
        int free = checkLine(level, base, new int[] {base[0], base[1] + heightLimit - 1, base[2]});
        if (free != -1) {
            if (free < 6) {
                return false;
            }
            heightLimit = free;
        }
        int height = (int) (heightLimit * HEIGHT_ATTENUATION);
        if (height >= heightLimit) {
            height = heightLimit - 1;
        }
        List<int[]> nodes = leafNodes(level, context.random(), base, heightLimit, height);
        BlockState leaves = MoCBlocks.mocLeaf.get().defaultBlockState();
        for (int[] node : nodes) {
            for (int y = node[1]; y < node[1] + LEAF_DISTANCE; y++) {
                int layer = y - node[1];
                float size = layer == 0 || layer == LEAF_DISTANCE - 1 ? 2.0F : 3.0F;
                leafDisc(level, node[0], y, node[2], size, leaves);
            }
        }
        BlockState log = MoCBlocks.mocLog.get().defaultBlockState();
        // tronco de 2x2
        for (int[] offset : new int[][] {{0, 0}, {1, 0}, {1, 1}, {0, 1}}) {
            placeLine(level, new int[] {base[0] + offset[0], base[1], base[2] + offset[1]},
                    new int[] {base[0] + offset[0], base[1] + height, base[2] + offset[1]}, log);
        }
        // ramas
        for (int[] node : nodes) {
            if (node[3] - base[1] >= heightLimit * 0.2D) {
                placeLine(level, new int[] {base[0], node[3], base[2]}, new int[] {node[0], node[1], node[2]}, log);
            }
        }
        return true;
    }

    private static List<int[]> leafNodes(WorldGenLevel level, RandomSource random, int[] base, int heightLimit, int height) {
        int perLayer = Math.max(1, (int) (1.382D + Math.pow(heightLimit / 13.0D, 2.0D)));
        int y = base[1] + heightLimit - LEAF_DISTANCE;
        int trunkTop = base[1] + height;
        int layer = y - base[1];
        List<int[]> nodes = new ArrayList<>();
        nodes.add(new int[] {base[0], y, base[2], trunkTop});
        --y;
        while (layer >= 0) {
            float size = layerSize(layer, heightLimit);
            if (size >= 0.0F) {
                for (int i = 0; i < perLayer; i++) {
                    double radius = size * (random.nextFloat() + 0.328D);
                    double angle = random.nextFloat() * 2.0D * Math.PI;
                    int x = Mth.floor(radius * Math.sin(angle) + base[0] + 0.5D);
                    int z = Mth.floor(radius * Math.cos(angle) + base[2] + 0.5D);
                    int[] start = {x, y, z};
                    if (checkLine(level, start, new int[] {x, y + LEAF_DISTANCE, z}) != -1) {
                        continue;
                    }
                    double distance = Math.sqrt(Math.pow(base[0] - x, 2.0D) + Math.pow(base[2] - z, 2.0D));
                    double drop = distance * BRANCH_SLOPE;
                    int branchY = y - drop > trunkTop ? trunkTop : (int) (y - drop);
                    if (checkLine(level, new int[] {base[0], branchY, base[2]}, start) == -1) {
                        nodes.add(new int[] {x, y, z, branchY});
                    }
                }
            }
            --y;
            --layer;
        }
        return nodes;
    }

    private static float layerSize(int layer, int heightLimit) {
        if (layer < heightLimit * 0.3D) {
            return -1.618F;
        }
        float half = heightLimit / 2.0F;
        float fromCenter = half - layer;
        float size;
        if (fromCenter == 0.0F) {
            size = half;
        } else if (Math.abs(fromCenter) >= half) {
            size = 0.0F;
        } else {
            size = (float) Math.sqrt(half * half - fromCenter * fromCenter);
        }
        return size * 0.5F;
    }

    private void leafDisc(WorldGenLevel level, int x, int y, int z, float size, BlockState leaves) {
        int radius = (int) (size + 0.618D);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (Math.pow(Math.abs(dx) + 0.5D, 2.0D) + Math.pow(Math.abs(dz) + 0.5D, 2.0D) > size * size) {
                    continue;
                }
                pos.set(x + dx, y, z + dz);
                BlockState state = level.getBlockState(pos);
                if (state.isAir() || state.is(leaves.getBlock())) {
                    this.setBlock(level, pos, leaves);
                }
            }
        }
    }

    /** Eje principal (el de mayor recorrido) de una línea. */
    private static int mainAxis(int[] delta) {
        int main = 0;
        for (int i = 1; i < 3; i++) {
            if (Math.abs(delta[i]) > Math.abs(delta[main])) {
                main = i;
            }
        }
        return main;
    }

    private void placeLine(WorldGenLevel level, int[] from, int[] to, BlockState state) {
        int[] delta = {to[0] - from[0], to[1] - from[1], to[2] - from[2]};
        int main = mainAxis(delta);
        if (delta[main] == 0) {
            return;
        }
        int second = OTHER_AXES[main];
        int third = OTHER_AXES[main + 3];
        int step = delta[main] > 0 ? 1 : -1;
        double secondSlope = (double) delta[second] / (double) delta[main];
        double thirdSlope = (double) delta[third] / (double) delta[main];
        int[] point = new int[3];
        for (int i = 0; i != delta[main] + step; i += step) {
            point[main] = Mth.floor(from[main] + i + 0.5D);
            point[second] = Mth.floor(from[second] + i * secondSlope + 0.5D);
            point[third] = Mth.floor(from[third] + i * thirdSlope + 0.5D);
            this.setBlock(level, new BlockPos(point[0], point[1], point[2]), state);
        }
    }

    /** -1 si la línea está despejada; si no, los bloques libres antes del obstáculo. */
    private static int checkLine(WorldGenLevel level, int[] from, int[] to) {
        int[] delta = {to[0] - from[0], to[1] - from[1], to[2] - from[2]};
        int main = mainAxis(delta);
        if (delta[main] == 0) {
            return -1;
        }
        int second = OTHER_AXES[main];
        int third = OTHER_AXES[main + 3];
        int step = delta[main] > 0 ? 1 : -1;
        double secondSlope = (double) delta[second] / (double) delta[main];
        double thirdSlope = (double) delta[third] / (double) delta[main];
        int[] point = new int[3];
        for (int i = 0; i != delta[main] + step; i += step) {
            point[main] = from[main] + i;
            point[second] = Mth.floor(from[second] + i * secondSlope);
            point[third] = Mth.floor(from[third] + i * thirdSlope);
            BlockState state = level.getBlockState(new BlockPos(point[0], point[1], point[2]));
            if (!isReplaceable(state)) {
                return Math.abs(i);
            }
        }
        return -1;
    }

    private static boolean isReplaceable(BlockState state) {
        return state.isAir() || state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS)
                || state.is(Blocks.VINE) || state.is(MoCBlocks.mocLeaf.get()) || state.is(MoCBlocks.mocLog.get());
    }
}
