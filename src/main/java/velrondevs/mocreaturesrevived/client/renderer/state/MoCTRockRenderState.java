package velrondevs.mocreaturesrevived.client.renderer.state;

import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

/** Estado de render de la roca lanzada: el bloque que representa y su giro. */
public class MoCTRockRenderState extends EntityRenderState {

    public final BlockModelRenderState block = new BlockModelRenderState();
    public int acceleration;
}
