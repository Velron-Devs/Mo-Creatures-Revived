package velrondevs.mocreaturesrevived.inventory;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.item.ItemStack;

/** Dos alforjas vistas como una, con un tamaño fijo (27 o 56). */
public class MoCAnimalChestBig extends CompoundContainer {

    private final int mySize;

    public MoCAnimalChestBig(MoCAnimalChest first, MoCAnimalChest second, int size) {
        super(first, second);
        this.mySize = size;
    }

    @Override
    public int getContainerSize() {
        return this.mySize;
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
}
