package velrondevs.mocreaturesrevived.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.Weapon;

public class MoCItemSword extends MoCItem {

    private final int specialWeaponType;

    public MoCItemSword(ToolMaterial material, Item.Properties properties) {
        this(material, 0, false, properties);
    }

    public MoCItemSword(ToolMaterial material, int damageType, boolean fragile, Item.Properties properties) {
        super(properties.sword(material, 3, -2.4F).component(DataComponents.WEAPON, new Weapon(fragile ? 10 : 1)));
        this.specialWeaponType = damageType;
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        MoCItemWeapon.applySpecialEffect(this.specialWeaponType, target);
    }
}
