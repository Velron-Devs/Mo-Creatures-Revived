package velrondevs.mocreaturesrevived.client;

import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import velrondevs.mocreaturesrevived.registry.MoCParticles;

/** Une cada tipo de partícula del registro con su clase de cliente. */
public final class MoCParticleProviders {

    private MoCParticleProviders() {
    }

    public static void register(RegisterParticleProvidersEvent event) {
        event.registerSpecial(MoCParticles.UNDEAD.get(),
                (type, level, x, y, z, speedX, speedY, speedZ, random) -> new MoCEntityFXUndead(level, x, y, z));
        event.registerSpecial(MoCParticles.STAR.get(),
                (type, level, x, y, z, speedX, speedY, speedZ, random) -> new MoCEntityFXStar(level, x, y, z,
                        type.getRed(), type.getGreen(), type.getBlue()));
        event.registerSpecial(MoCParticles.VANISH.get(),
                (type, level, x, y, z, speedX, speedY, speedZ, random) -> new MoCEntityFXVanish(level, x, y, z, speedX, speedY, speedZ,
                        type.getRed(), type.getGreen(), type.getBlue(), false));
        event.registerSpecial(MoCParticles.MATERIALIZE.get(),
                (type, level, x, y, z, speedX, speedY, speedZ, random) -> new MoCEntityFXVanish(level, x, y, z, speedX, speedY, speedZ,
                        type.getRed(), type.getGreen(), type.getBlue(), true));
        event.registerSpecial(MoCParticles.VACUUM.get(),
                (type, level, x, y, z, speedX, speedY, speedZ, random) -> new MoCEntityFXVacuum(level, x, y, z, speedX, speedY, speedZ,
                        type.getRed(), type.getGreen(), type.getBlue()));
    }
}
