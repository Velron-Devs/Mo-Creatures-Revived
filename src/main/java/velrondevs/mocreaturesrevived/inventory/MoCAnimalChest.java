package velrondevs.mocreaturesrevived.inventory;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.Container;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Alforjas de un animal: se abre con player.openMenu(cofre). */
public class MoCAnimalChest extends SimpleContainer implements MenuProvider {

    private final String name;

    public MoCAnimalChest(String name, int size) {
        super(size);
        this.name = name;
    }

    public void loadInventoryFromNBT(ValueInput input, String key) {
        load(this, input, key);
    }

    public void saveInventoryToNBT(ValueOutput output, String key) {
        save(this, output, key);
    }

    public void loadInventoryFromNBT(ListTag list, HolderLookup.Provider registries) {
        load(this, list, registries);
    }

    public ListTag saveInventoryToNBT(HolderLookup.Provider registries) {
        return save(this, registries);
    }

    static void load(Container container, ValueInput input, String key) {
        clear(container);
        for (ItemStackWithSlot entry : input.listOrEmpty(key, ItemStackWithSlot.CODEC)) {
            if (entry.isValidInContainer(container.getContainerSize())) {
                container.setItem(entry.slot(), entry.stack());
            }
        }
    }

    static void save(Container container, ValueOutput output, String key) {
        ValueOutput.TypedOutputList<ItemStackWithSlot> list = output.list(key, ItemStackWithSlot.CODEC);
        for (int i = 0; i < container.getContainerSize(); ++i) {
            ItemStack stack = container.getItem(i);
            if (!stack.isEmpty()) {
                list.add(new ItemStackWithSlot(i, stack));
            }
        }
    }

    static void load(Container container, ListTag list, HolderLookup.Provider registries) {
        clear(container);
        RegistryOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
        for (int i = 0; i < list.size(); ++i) {
            ItemStackWithSlot.CODEC.parse(ops, list.get(i)).result()
                    .filter(entry -> entry.isValidInContainer(container.getContainerSize()))
                    .ifPresent(entry -> container.setItem(entry.slot(), entry.stack()));
        }
    }

    static ListTag save(Container container, HolderLookup.Provider registries) {
        RegistryOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
        ListTag list = new ListTag();
        for (int i = 0; i < container.getContainerSize(); ++i) {
            ItemStack stack = container.getItem(i);
            if (!stack.isEmpty()) {
                ItemStackWithSlot.CODEC.encodeStart(ops, new ItemStackWithSlot(i, stack)).result().ifPresent(list::add);
            }
        }
        return list;
    }

    private static void clear(Container container) {
        for (int i = 0; i < container.getContainerSize(); ++i) {
            container.setItem(i, ItemStack.EMPTY);
        }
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
