package velrondevs.mocreaturesrevived.item;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import velrondevs.mocreaturesrevived.util.MoCTools;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

public class MoCItemArmor extends ArmorItem {

    private final String textureName;

    /**
     * @param textureName prefijo de textures/armor/&lt;nombre&gt;_1.png y _2.png
     */
    public MoCItemArmor(Holder<ArmorMaterial> material, ArmorItem.Type type, String textureName, Item.Properties properties) {
        super(material, type, properties);
        this.textureName = textureName;
    }

    @Override
    public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer,
            boolean innerModel) {
        return MoCreaturesRevived.id("textures/armor/" + this.textureName + (innerModel ? "_2" : "_1") + ".png");
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        if (entity instanceof Player player && level.random.nextInt(50) == 0
                && player.getItemBySlot(getEquipmentSlot()) == stack
                && player.getItemBySlot(EquipmentSlot.FEET).getItem() instanceof MoCItemArmor) {
            MoCTools.updatePlayerArmorEffects(player);
        }
    }
}
