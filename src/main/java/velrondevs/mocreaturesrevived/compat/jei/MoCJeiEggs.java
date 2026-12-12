package velrondevs.mocreaturesrevived.compat.jei;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import velrondevs.mocreaturesrevived.item.MoCItemEgg;
import velrondevs.mocreaturesrevived.registry.MoCEntityTypes;
import velrondevs.mocreaturesrevived.registry.MoCItems;

import java.util.ArrayList;
import java.util.List;

/** Criaturas que muestra JEI y los huevos que corresponden a cada una. */
final class MoCJeiEggs {

    private MoCJeiEggs() {
    }

    /** Todas las criaturas del mod (sin huevos, camas, areneros ni rocas). */
    static List<EntityType<?>> creatures() {
        List<EntityType<?>> list = new ArrayList<>();
        for (DeferredHolder<EntityType<?>, ? extends EntityType<?>> holder : MoCEntityTypes.ENTITY_TYPES.getEntries()) {
            EntityType<?> type = holder.get();
            if (type.getCategory() != MobCategory.MISC) {
                list.add(type);
            }
        }
        return list;
    }

    /** Huevo generador, o vacío si la criatura no tiene. */
    static ItemStack spawnEgg(EntityType<?> type) {
        for (DeferredItem<DeferredSpawnEggItem> egg : MoCItems.SPAWN_EGGS) {
            ItemStack stack = egg.toStack();
            if (egg.get().getType(stack) == type) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    /** Huevos ({@code mocegg}) de los que nace la criatura, según MoCEntityEgg. */
    static List<ItemStack> hatchEggs(EntityType<?> type) {
        if (type == MoCEntityTypes.FISHY.get()) {
            return range(0, 10);
        } else if (type == MoCEntityTypes.SHARK.get()) {
            return range(11, 11);
        } else if (type == MoCEntityTypes.PIRANHA.get()) {
            return range(90, 90);
        } else if (type == MoCEntityTypes.ANCHOVY.get()) {
            return range(80, 80);
        } else if (type == MoCEntityTypes.ANGELFISH.get()) {
            return range(81, 81);
        } else if (type == MoCEntityTypes.ANGLER.get()) {
            return range(82, 82);
        } else if (type == MoCEntityTypes.CLOWNFISH.get()) {
            return range(83, 83);
        } else if (type == MoCEntityTypes.GOLDFISH.get()) {
            return range(84, 84);
        } else if (type == MoCEntityTypes.HIPPOTANG.get()) {
            return range(85, 85);
        } else if (type == MoCEntityTypes.MANDERIN.get()) {
            return range(86, 86);
        } else if (type == MoCEntityTypes.SALMON.get()) {
            return range(70, 70);
        } else if (type == MoCEntityTypes.COD.get()) {
            return range(71, 71);
        } else if (type == MoCEntityTypes.BASS.get()) {
            return range(72, 72);
        } else if (type == MoCEntityTypes.SNAKE.get()) {
            return range(21, 28);
        } else if (type == MoCEntityTypes.OSTRICH.get()) {
            return range(30, 31);
        } else if (type == MoCEntityTypes.KOMODO_DRAGON.get()) {
            return range(33, 33);
        } else if (type == MoCEntityTypes.PET_SCORPION.get()) {
            return range(41, 45);
        } else if (type == MoCEntityTypes.WYVERN.get()) {
            return range(50, 61);
        } else if (type == MoCEntityTypes.MANTICORE_PET.get()) {
            return range(62, 65);
        }
        return List.of();
    }

    private static List<ItemStack> range(int from, int to) {
        List<ItemStack> list = new ArrayList<>();
        for (int i = from; i <= to; i++) {
            list.add(MoCItemEgg.stackOf(i));
        }
        return list;
    }
}
