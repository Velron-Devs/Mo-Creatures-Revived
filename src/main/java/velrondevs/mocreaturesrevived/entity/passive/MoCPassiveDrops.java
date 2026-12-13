package velrondevs.mocreaturesrevived.entity.passive;

import velrondevs.mocreaturesrevived.util.MoCTools;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ItemLike;

/** Botín que depende del estado de la criatura (lo que en 1.12 decidía getDropItem). */
final class MoCPassiveDrops {

    private MoCPassiveDrops() {
    }

    /** De 0 a 2 unidades más el saqueo, como dropFewItems de 1.12. */
    static void dropFewItems(LivingEntity creature, ServerLevel level, DamageSource source, ItemLike item) {
        int count = creature.getRandom().nextInt(3);
        if (source.getEntity() instanceof LivingEntity attacker) {
            Holder<Enchantment> looting = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                    .getOrThrow(Enchantments.LOOTING);
            int bonus = EnchantmentHelper.getEnchantmentLevel(looting, attacker);
            if (bonus > 0) {
                count += creature.getRandom().nextInt(bonus + 1);
            }
        }
        for (int i = 0; i < count; i++) {
            MoCTools.spawnAtLocation(creature, item);
        }
    }
}
