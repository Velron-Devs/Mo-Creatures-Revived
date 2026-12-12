package velrondevs.mocreaturesrevived.inventory;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

/** Alforjas de un animal: se abre con player.openMenu(cofre). */
public class MoCAnimalChest extends SimpleContainer implements MenuProvider {

    private final String name;

    public MoCAnimalChest(String name, int size) {
        super(size);
        this.name = name;
    }

    public void loadInventoryFromNBT(ListTag list, HolderLookup.Provider registries) {
        for (int i = 0; i < this.getContainerSize(); ++i) {
            this.setItem(i, ItemStack.EMPTY);
        }
        for (int i = 0; i < list.size(); ++i) {
            CompoundTag tag = list.getCompound(i);
            int slot = tag.getByte("Slot") & 255;
            if (slot < this.getContainerSize()) {
                this.setItem(slot, ItemStack.parseOptional(registries, tag));
            }
        }
    }

    public ListTag saveInventoryToNBT(HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (int i = 0; i < this.getContainerSize(); ++i) {
            ItemStack stack = this.getItem(i);
            if (!stack.isEmpty()) {
                CompoundTag tag = new CompoundTag();
                tag.putByte("Slot", (byte) i);
                list.add(stack.save(registries, tag));
            }
        }
        return list;
    }

    @Override
    public Component getDisplayName() {
        return Component.literal(this.name);
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        // como el cofre de 1.12: filas completas de 9
        int rows = Math.min(6, Math.max(1, this.getContainerSize() / 9));
        MenuType<ChestMenu> type = switch (rows) {
            case 1 -> MenuType.GENERIC_9x1;
            case 2 -> MenuType.GENERIC_9x2;
            case 3 -> MenuType.GENERIC_9x3;
            case 4 -> MenuType.GENERIC_9x4;
            case 5 -> MenuType.GENERIC_9x5;
            default -> MenuType.GENERIC_9x6;
        };
        return new ChestMenu(type, containerId, playerInventory, this, rows);
    }
}
