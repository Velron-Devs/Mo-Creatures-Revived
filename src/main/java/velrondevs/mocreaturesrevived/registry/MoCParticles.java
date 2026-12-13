package velrondevs.mocreaturesrevived.registry;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

/**
 * Partículas propias. Las de color usan {@link ColorParticleOption}; la velocidad que reciben es la
 * cruda del original (las clases de partícula del cliente aplican sus factores).
 */
public class MoCParticles {

    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(Registries.PARTICLE_TYPE, MoCreaturesRevived.MOD_ID);

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> UNDEAD =
            PARTICLE_TYPES.register("undead", () -> new SimpleParticleType(false));
    public static final DeferredHolder<ParticleType<?>, ParticleType<ColorParticleOption>> STAR = color("star");
    /** MoCEntityFXVanish que se dispersa (implode = false). */
    public static final DeferredHolder<ParticleType<?>, ParticleType<ColorParticleOption>> VANISH = color("vanish");
    /** MoCEntityFXVanish que converge en su origen (implode = true). */
    public static final DeferredHolder<ParticleType<?>, ParticleType<ColorParticleOption>> MATERIALIZE = color("materialize");
    public static final DeferredHolder<ParticleType<?>, ParticleType<ColorParticleOption>> VACUUM = color("vacuum");

    private static DeferredHolder<ParticleType<?>, ParticleType<ColorParticleOption>> color(String name) {
        return PARTICLE_TYPES.register(name, () -> new ParticleType<ColorParticleOption>(false) {
            @Override
            public MapCodec<ColorParticleOption> codec() {
                return ColorParticleOption.codec(this);
            }

            @Override
            public StreamCodec<? super RegistryFriendlyByteBuf, ColorParticleOption> streamCodec() {
                return ColorParticleOption.streamCodec(this);
            }
        });
    }
}
