package velrondevs.mocreaturesrevived.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Punto de llegada a la Wyvern Lair: encima del portal de cuarzo del centro. */
public final class MoCDirectTeleporter {

    private static final BlockPos FALLBACK = new BlockPos(0, 70, 0);

    private MoCDirectTeleporter() {
    }

    /** Genera el chunk central si hace falta y busca el suelo del portal en la columna (0, y, 0). */
    public static BlockPos arrival(ServerLevel lair) {
        lair.getChunk(0, 0);
        for (int y = 56; y < 90; y++) {
            BlockPos floor = new BlockPos(0, y, 0);
            BlockState state = lair.getBlockState(floor);
            if ((state.is(Blocks.QUARTZ_BLOCK) || state.is(Blocks.CHISELED_QUARTZ_BLOCK))
                    && lair.getBlockState(floor.above()).getCollisionShape(lair, floor.above()).isEmpty()
                    && lair.getBlockState(floor.above(2)).getCollisionShape(lair, floor.above(2)).isEmpty()) {
                return floor.above();
            }
        }
        return FALLBACK;
    }
}
