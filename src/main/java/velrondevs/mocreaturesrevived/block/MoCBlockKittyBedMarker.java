package velrondevs.mocreaturesrevived.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import velrondevs.mocreaturesrevived.entity.item.MoCEntityKittyBed;

import javax.annotation.Nullable;

/**
 * Bloque invisible y sin colisión que una cama de gato mantiene en su posición para que exista un
 * punto de interés (el puesto de trabajo del cuidador de mascotas). Sin cama encima, se borra solo.
 */
public class MoCBlockKittyBedMarker extends Block implements LiquidBlockContainer {

    private static final int CHECK_DELAY = 40;

    public MoCBlockKittyBedMarker(BlockBehaviour.Properties properties) {
        super(properties);
    }

    /** true si alguna cama viva (distinta de {@code ignored}) mantiene el marcador de esa posición. */
    public static boolean isClaimed(Level level, BlockPos pos, @Nullable MoCEntityKittyBed ignored) {
        return !level.getEntitiesOfClass(MoCEntityKittyBed.class, new AABB(pos).inflate(1.0D, 1.5D, 1.0D),
                bed -> bed != ignored && bed.isAlive() && pos.equals(bed.getMarkerPos())).isEmpty();
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        level.scheduleTick(pos, this, CHECK_DELAY);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        // las entidades del chunk se cargan después que los bloques: hasta entonces no se decide nada
        if (level.areEntitiesLoaded(ChunkPos.pack(pos)) && !isClaimed(level, pos, null)) {
            level.removeBlock(pos, false);
        } else {
            level.scheduleTick(pos, this, CHECK_DELAY);
        }
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0F;
    }

    @Override
    protected boolean canBeReplaced(BlockState state, Fluid fluid) {
        return false;
    }

    @Override
    public boolean canPlaceLiquid(@Nullable LivingEntity user, BlockGetter level, BlockPos pos, BlockState state, Fluid fluid) {
        return false;
    }

    @Override
    public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluidState) {
        return false;
    }
}
