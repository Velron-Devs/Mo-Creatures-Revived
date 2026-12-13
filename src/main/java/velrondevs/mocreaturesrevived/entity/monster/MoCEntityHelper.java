package velrondevs.mocreaturesrevived.entity.monster;

import velrondevs.mocreaturesrevived.util.MoCTools;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ItemLike;

/** Utilidades comunes de monstruos y pasivos: botín dependiente de estado y colocación del jinete. */
public final class MoCEntityHelper {

    private MoCEntityHelper() {
    }

    /** Botín por defecto de 1.12: de 0 a 2 unidades más las del saqueo. */
    public static void dropDefault(Mob mob, ServerLevel level, DamageSource source, ItemLike item) {
        int count = mob.getRandom().nextInt(3);
        if (source.getEntity() instanceof LivingEntity attacker) {
            Holder<Enchantment> looting = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                    .getOrThrow(Enchantments.LOOTING);
            int bonus = EnchantmentHelper.getEnchantmentLevel(looting, attacker);
            if (bonus > 0) {
                count += mob.getRandom().nextInt(bonus + 1);
            }
        }
        for (int i = 0; i < count; i++) {
            MoCTools.spawnAtLocation(mob, item);
        }
    }

    /**
     * Coloca al jinete a "dist" bloques por detrás del centro (negativo: por delante),
     * como el updatePassenger de 1.12.
     */
    public static void positionRider(Mob mount, Entity passenger, double mountedYOffset, double dist,
            Entity.MoveFunction callback) {
        if (!mount.hasPassenger(passenger)) {
            return;
        }
        double x = mount.getX() + dist * Math.sin(mount.yBodyRot / 57.29578F);
        double z = mount.getZ() - dist * Math.cos(mount.yBodyRot / 57.29578F);
        double y = mount.getY() + mountedYOffset + (passenger instanceof Player ? 0.25D : 0D)
                - passenger.getVehicleAttachmentPoint(mount).y;
        callback.accept(passenger, x, y, z);
    }
}
