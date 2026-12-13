package velrondevs.mocreaturesrevived.inventory;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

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

    public void loadInventoryFromNBT(ValueInput input, String key) {
        MoCAnimalChest.load(this, input, key);
    }

    public void saveInventoryToNBT(ValueOutput output, String key) {
        MoCAnimalChest.save(this, output, key);
    }

    public void loadInventoryFromNBT(ListTag list, HolderLookup.Provider registries) {
        MoCAnimalChest.load(this, list, registries);
    }

    public ListTag saveInventoryToNBT(HolderLookup.Provider registries) {
        return MoCAnimalChest.save(this, registries);
    }
}
