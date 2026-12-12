package velrondevs.mocreaturesrevived.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/** Hojas sin decaimiento, como en el original. Solo se recogen con tijeras (loot table). */
public class MoCBlockLeaf extends MoCBlock {

    public MoCBlockLeaf(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
        return 1;
    }
}
