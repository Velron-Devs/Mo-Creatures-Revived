package velrondevs.mocreaturesrevived.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

/** Hierba de las guaridas: se propaga sobre su propia tierra y muere sin luz. */
public class MoCBlockGrass extends MoCBlock {

    private final Supplier<? extends Block> dirt;

    public MoCBlockGrass(BlockBehaviour.Properties properties, Supplier<? extends Block> dirt) {
        super(properties);
        this.dirt = dirt;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.isAreaLoaded(pos, 3)) {
            return;
        }
        BlockPos above = pos.above();
        if (level.getMaxLocalRawBrightness(above) < 4 && level.getBlockState(above).getLightBlock(level, above) > 2) {
            level.setBlockAndUpdate(pos, this.dirt.get().defaultBlockState());
        } else if (level.getMaxLocalRawBrightness(above) >= 9) {
            for (int i = 0; i < 4; ++i) {
                BlockPos target = pos.offset(random.nextInt(3) - 1, random.nextInt(5) - 3, random.nextInt(3) - 1);
                BlockPos targetAbove = target.above();
                if (level.getBlockState(target).is(this.dirt.get()) && level.getMaxLocalRawBrightness(targetAbove) >= 4
                        && level.getBlockState(targetAbove).getLightBlock(level, targetAbove) <= 2) {
                    level.setBlockAndUpdate(target, this.defaultBlockState());
                }
            }
        }
    }
}
