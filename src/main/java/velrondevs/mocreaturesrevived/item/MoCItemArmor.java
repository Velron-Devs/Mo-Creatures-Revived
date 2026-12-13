package velrondevs.mocreaturesrevived.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import velrondevs.mocreaturesrevived.util.MoCTools;

import javax.annotation.Nullable;

/** Pieza de armadura del mod; la textura puesta la da el equipment asset de su material. */
public class MoCItemArmor extends Item {

    public MoCItemArmor(Item.Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);
        if (entity instanceof Player player && slot != null && slot.isArmor() && level.getRandom().nextInt(50) == 0
                && player.getItemBySlot(EquipmentSlot.FEET).getItem() instanceof MoCItemArmor) {
            MoCTools.updatePlayerArmorEffects(player);
        }
    }
}
