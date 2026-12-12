package velrondevs.mocreaturesrevived.item;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;

public class MoCItemSword extends SwordItem {

    private final int specialWeaponType;
    private final boolean breakable;

    public MoCItemSword(Tier material, Item.Properties properties) {
        this(material, 0, false, properties);
    }

    public MoCItemSword(Tier material, int damageType, boolean fragile, Item.Properties properties) {
        super(material, properties.attributes(SwordItem.createAttributes(material, 3, -2.4F)));
        this.specialWeaponType = damageType;
        this.breakable = fragile;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        MoCItemWeapon.applySpecialEffect(this.specialWeaponType, target);
        return true;
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(this.breakable ? 10 : 1, attacker, EquipmentSlot.MAINHAND);
    }
}
