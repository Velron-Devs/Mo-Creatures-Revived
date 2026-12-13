package velrondevs.mocreaturesrevived.client;

import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.entity.monster.MoCEntityGolem;
import velrondevs.mocreaturesrevived.entity.passive.MoCEntityHorse;
import velrondevs.mocreaturesrevived.registry.MoCParticles;

/**
 * Efectos que antes ofrecía el proxy de cliente. Solo deben llamarse en el lado cliente
 * (level().isClientSide); respetan la densidad particleFX.
 */
public final class MoCClientFX {

    private MoCClientFX() {
    }

    private static void spawn(Level level, ParticleOptions options, double x, double y, double z, double dx, double dy, double dz) {
        level.addParticle(options, true, false, x, y, z, dx, dy, dz);
    }

    private static ColorParticleOption colored(ParticleType<ColorParticleOption> type, float red, float green, float blue) {
        return ColorParticleOption.create(type, red, green, blue);
    }

    public static void UndeadFX(Entity entity) {
        int densityInt = MoCConfig.getParticleFX();
        if (densityInt == 0) {
            return;
        }
        Level level = entity.level();
        int i = (densityInt / 2) * (level.getRandom().nextInt(2) + 1);
        if (i == 0) {
            i = 1;
        }
        if (i > 10) {
            i = 10;
        }
        for (int x = 0; x < i; x++) {
            spawn(level, MoCParticles.UNDEAD.get(), entity.getX(), entity.getY() + level.getRandom().nextFloat() * entity.getBbHeight(),
                    entity.getZ(), 0.0D, 0.0D, 0.0D);
        }
    }

    public static void StarFX(MoCEntityHorse entity) {
        int densityInt = MoCConfig.getParticleFX();
        if (densityInt == 0) {
            return;
        }
        int type = entity.getTypeMoC();
        if ((type >= 50 && type < 60) || type == 36) {
            Level level = entity.level();
            float red = entity.colorFX(1, type);
            float green = entity.colorFX(2, type);
            float blue = entity.colorFX(3, type);

            int i = densityInt * level.getRandom().nextInt(2);
            for (int x = 0; x < i; x++) {
                spawn(level, colored(MoCParticles.STAR.get(), red, green, blue), entity.getX(),
                        entity.getY() + level.getRandom().nextFloat() * entity.getBbHeight(), entity.getZ(), 0.0D, 0.0D, 0.0D);
            }
        }
    }

    public static void LavaFX(Entity entity) {
        if (MoCConfig.getParticleFX() == 0) {
            return;
        }
        Level level = entity.level();
        double dx = level.getRandom().nextGaussian() * 0.02D;
        double dy = level.getRandom().nextGaussian() * 0.02D;
        double dz = level.getRandom().nextGaussian() * 0.02D;
        float width = entity.getBbWidth();
        level.addParticle(ParticleTypes.LAVA, entity.getX() + level.getRandom().nextFloat() * width - width,
                entity.getY() + 0.5D + level.getRandom().nextFloat() * entity.getBbHeight(),
                entity.getZ() + level.getRandom().nextFloat() * width - width, dx, dy, dz);
    }

    public static void VanishFX(MoCEntityHorse entity) {
        int densityInt = MoCConfig.getParticleFX();
        if (densityInt == 0) {
            return;
        }
        int type = entity.getTypeMoC();
        burst(entity, densityInt * 8, colored(MoCParticles.VANISH.get(), entity.colorFX(1, type), entity.colorFX(2, type),
                entity.colorFX(3, type)));
    }

    public static void MaterializeFX(MoCEntityHorse entity) {
        int densityInt = MoCConfig.getParticleFX();
        if (densityInt == 0) {
            return;
        }
        int type = entity.getTypeMoC();
        burst(entity, densityInt * 50, colored(MoCParticles.MATERIALIZE.get(), entity.colorFX(1, type), entity.colorFX(2, type),
                entity.colorFX(3, type)));
    }

    private static void burst(Entity entity, int count, ParticleOptions options) {
        Level level = entity.level();
        for (int i = 0; i < count; ++i) {
            double x = (float) entity.getX() + level.getRandom().nextFloat();
            double y = 0.7D + ((float) entity.getY() + level.getRandom().nextFloat());
            double z = (float) entity.getZ() + level.getRandom().nextFloat();
            int sign = level.getRandom().nextInt(2) * 2 - 1;
            double speedY = (level.getRandom().nextFloat() - 0.5D) * 0.5D;
            double speedX = level.getRandom().nextFloat() * 2.0F * sign;
            double speedZ = level.getRandom().nextFloat() * 2.0F * sign;
            spawn(level, options, x, y, z, speedX, speedY, speedZ);
        }
    }

    public static void VacuumFX(MoCEntityGolem entity) {
        if (MoCConfig.getParticleFX() == 0) {
            return;
        }
        Level level = entity.level();
        for (int i = 0; i < 2; ++i) {
            double x = entity.getX() - (1.5 * Math.cos((MoCTools.realAngle(entity.getYRot() - 90F)) / 57.29578F));
            double z = entity.getZ() - (1.5 * Math.sin((MoCTools.realAngle(entity.getYRot() - 90F)) / 57.29578F));
            double y = entity.getY() + (entity.getBbHeight() - 0.8D - entity.getAdjustedYOffset() * 1.8);
            double speedX = (level.getRandom().nextDouble() - 0.5D) * 4.0D;
            double speedY = -level.getRandom().nextDouble();
            double speedZ = (level.getRandom().nextDouble() - 0.5D) * 4.0D;
            spawn(level, colored(MoCParticles.VACUUM.get(), entity.colorFX(1), entity.colorFX(2), entity.colorFX(3)),
                    x, y, z, speedX, speedY, speedZ);
        }
    }
}
