package velrondevs.mocreaturesrevived.world.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Portal de cuarzo del centro de la Wyvern Lair; solo se genera en el chunk (0, 0). */
public class MoCPortalFeature extends Feature<NoneFeatureConfiguration> {

    private static final int MIN_Y = 56;
    private static final int MAX_Y = 71;
    /** Altura usada si en la columna central no hay suelo, para no dejar al jugador sin salida. */
    private static final int FALLBACK_Y = 68;

    public MoCPortalFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        if ((origin.getX() >> 4) != 0 || (origin.getZ() >> 4) != 0) {
            return false;
        }
        for (int y = MIN_Y; y <= MAX_Y; y++) {
            BlockPos pos = new BlockPos(0, y, 0);
            if (isQuartz(level.getBlockState(pos)) || isQuartz(level.getBlockState(pos.above()))
                    || isQuartz(level.getBlockState(pos.below()))) {
                return false;
            }
            if (!level.isEmptyBlock(pos) && level.isEmptyBlock(pos.above())) {
                build(level, pos);
                return true;
            }
        }
        build(level, new BlockPos(0, FALLBACK_Y, 0));
        return true;
    }

    private static boolean isQuartz(BlockState state) {
        return state.is(Blocks.QUARTZ_BLOCK) || state.is(Blocks.CHISELED_QUARTZ_BLOCK)
                || state.is(Blocks.QUARTZ_PILLAR) || state.is(Blocks.QUARTZ_STAIRS);
    }

    private void build(WorldGenLevel level, BlockPos base) {
        int x = base.getX();
        int y = base.getY();
        int z = base.getZ();
        BlockState stairs = Blocks.QUARTZ_STAIRS.defaultBlockState();
        fill(level, x - 2, x + 1, y + 1, z - 3, z - 3, stairs.setValue(StairBlock.FACING, Direction.SOUTH));
        fill(level, x - 2, x + 1, y + 1, z + 2, z + 2, stairs.setValue(StairBlock.FACING, Direction.NORTH));
        BlockState chiseled = Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState();
        fill(level, x - 2, x + 1, y + 1, z - 2, z + 1, chiseled);
        fill(level, x - 1, x, y + 1, z - 1, z, Blocks.QUARTZ_BLOCK.defaultBlockState());
        // techo
        fill(level, x - 3, x - 3, y + 6, z - 3, z + 2, chiseled);
        fill(level, x + 2, x + 2, y + 6, z - 3, z + 2, chiseled);
        // pilares
        BlockState pillar = Blocks.QUARTZ_PILLAR.defaultBlockState();
        for (int dy = 0; dy <= 5; dy++) {
            fill(level, x - 3, x - 3, y + dy, z - 3, z - 3, pillar);
            fill(level, x - 3, x - 3, y + dy, z + 2, z + 2, pillar);
            fill(level, x + 2, x + 2, y + dy, z - 3, z - 3, pillar);
            fill(level, x + 2, x + 2, y + dy, z + 2, z + 2, pillar);
        }
    }

    private void fill(WorldGenLevel level, int x1, int x2, int y, int z1, int z2, BlockState state) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = x1; x <= x2; x++) {
            for (int z = z1; z <= z2; z++) {
                level.setBlock(pos.set(x, y, z), state, 2);
            }
        }
    }
}
