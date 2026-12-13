package velrondevs.mocreaturesrevived.world.feature;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

/** Enredaderas de la Wyvern Lair: sube desde y=64 hasta la primera cara donde agarrarse. */
public class MoCVinesFeature implements Feature {

    public static final MapCodec<MoCVinesFeature> CODEC = MapCodec.unit(MoCVinesFeature::new);

    @Override
    public MapCodec<MoCVinesFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
        BlockPos.MutableBlockPos pos = origin.mutable();
        int startX = pos.getX();
        int startZ = pos.getZ();
        boolean placed = false;
        for (int y = 64; y < 128; y++) {
            pos.setY(y);
            if (level.isEmptyBlock(pos)) {
                for (Direction side : Direction.Plane.HORIZONTAL) {
                    // la enredadera se agarra al vecino del lado contrario a la cara pulsada
                    Direction attached = side.getOpposite();
                    if (VineBlock.isAcceptableNeighbour(level, pos.relative(attached), attached)) {
                        this.setBlock(level, pos, Blocks.VINE.defaultBlockState()
                                .setValue(VineBlock.getPropertyForFace(attached), true));
                        placed = true;
                        break;
                    }
                }
            } else {
                pos.setX(startX + random.nextInt(4) - random.nextInt(4));
                pos.setZ(startZ + random.nextInt(4) - random.nextInt(4));
            }
        }
        return placed;
    }
}
