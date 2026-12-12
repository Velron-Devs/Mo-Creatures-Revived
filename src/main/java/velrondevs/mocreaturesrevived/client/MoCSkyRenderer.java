package velrondevs.mocreaturesrevived.client;

import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.world.phys.Vec3;

/**
 * Cielo de la Wyvern Lair (antes MoCSkyRenderer vacío + WorldProviderWyvernEnd): sin sol, luna ni
 * colores de amanecer, niebla verde oscura constante y nubes a altura 76. El dimension_type debe usar
 * "mocreaturesrevived:wyvern_lair" como effects.
 */
public class MoCSkyRenderer extends DimensionSpecialEffects {

    private static final Vec3 FOG_COLOR = new Vec3(0.0D, 98.0D / 255.0D * 0.15D, 73.0D / 255.0D * 0.15D);

    public MoCSkyRenderer() {
        super(76.0F, true, SkyType.NONE, false, false);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 fogColor, float brightness) {
        return FOG_COLOR;
    }

    @Override
    public boolean isFoggyAt(int x, int y) {
        return true;
    }

    @Override
    public float[] getSunriseColor(float timeOfDay, float partialTicks) {
        return null;
    }
}
