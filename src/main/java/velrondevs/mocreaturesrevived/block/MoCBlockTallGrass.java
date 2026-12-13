package velrondevs.mocreaturesrevived.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.IShearable;

import javax.annotation.Nullable;
import java.util.List;

public class MoCBlockTallGrass extends MoCBlockBush implements IShearable {

    public static final MapCodec<MoCBlockTallGrass> CODEC = simpleCodec(MoCBlockTallGrass::new);
    private static final VoxelShape SHAPE = box(1.6D, 0.0D, 1.6D, 14.4D, 12.8D, 14.4D);

    public MoCBlockTallGrass(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<MoCBlockTallGrass> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public List<ItemStack> onSheared(@Nullable Player player, ItemStack item, Level level, BlockPos pos) {
        return List.of(new ItemStack(this));
    }
}
