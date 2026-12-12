package velrondevs.mocreaturesrevived.datagen.providers;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredHolder;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.item.MoCItemSword;
import velrondevs.mocreaturesrevived.item.MoCItemWeapon;
import velrondevs.mocreaturesrevived.registry.MoCBlocks;
import velrondevs.mocreaturesrevived.registry.MoCItems;

import java.util.Set;

/** Modelos de ítem (los de los bloques cúbicos los escribe {@link MoCBlockStateProvider}). */
public class MoCItemModelProvider extends ItemModelProvider {

    public MoCItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, MoCreaturesRevived.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        Set<Item> handheld = Set.of(MoCItems.whip.get(), MoCItems.staffPortal.get(), MoCItems.staffTeleport.get(),
                MoCItems.builderHammer.get());
        for (DeferredHolder<Item, ? extends Item> entry : MoCItems.ITEMS.getEntries()) {
            Item item = entry.get();
            String name = entry.getId().getPath();
            if (MoCItems.SPAWN_EGGS.contains(entry)) {
                flat(name, "item/generated", modLoc("item/" + name));
            } else if (MoCBlocks.BLOCKS.getEntries().stream().noneMatch(block -> block.getId().equals(entry.getId()))) {
                boolean tool = item instanceof MoCItemSword || item instanceof MoCItemWeapon || handheld.contains(item);
                flat(name, tool ? "item/handheld" : "item/generated", modLoc("item/" + name));
            }
        }
        flat(MoCBlocks.mocTallGrass.getId().getPath(), "item/generated", modLoc("block/tall_grass_wyvern_lair"));
        flat(MoCBlocks.mocTallGrassOgre.getId().getPath(), "item/generated", modLoc("block/tall_grass_ogre_lair"));
        vanillaSpawnEggs();
    }

    /** Huevos vanilla con las texturas de Minecraft 26. */
    private void vanillaSpawnEggs() {
        for (Item egg : BuiltInRegistries.ITEM) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(egg);
            if (egg instanceof SpawnEggItem && id.getNamespace().equals("minecraft")) {
                flat(id.toString(), "item/generated",
                        ResourceLocation.withDefaultNamespace("item/" + id.getPath()));
            }
        }
    }

    private void flat(String name, String parent, ResourceLocation texture) {
        withExistingParent(name, mcLoc(parent)).texture("layer0", texture);
    }
}
