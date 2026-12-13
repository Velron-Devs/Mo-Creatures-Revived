package velrondevs.mocreaturesrevived.datagen.providers;

import net.minecraft.tags.TagKey;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider.TagLookup;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagCopyingItemTagProvider;
import net.neoforged.neoforge.registries.DeferredHolder;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.item.MoCItemArmor;
import velrondevs.mocreaturesrevived.item.MoCItemSword;
import velrondevs.mocreaturesrevived.item.MoCItemWeapon;
import velrondevs.mocreaturesrevived.registry.MoCArmorMaterials;
import velrondevs.mocreaturesrevived.registry.MoCItems;

import java.util.concurrent.CompletableFuture;

/** Tags de ítems. */
public class MoCItemTagProvider extends BlockTagCopyingItemTagProvider {

    public MoCItemTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries,
                              CompletableFuture<TagLookup<Block>> blockTags) {
        super(output, registries, blockTags, MoCreaturesRevived.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        copy(BlockTags.LOGS, ItemTags.LOGS);
        copy(BlockItemTags.LOGS_THAT_BURN.block(), ItemTags.LOGS_THAT_BURN);
        copy(BlockTags.PLANKS, ItemTags.PLANKS);
        copy(BlockTags.LEAVES, ItemTags.LEAVES);
        copy(BlockTags.DIRT, ItemTags.DIRT);

        for (DeferredHolder<Item, ? extends Item> entry : MoCItems.ITEMS.getEntries()) {
            Item item = entry.get();
            if (item instanceof MoCItemArmor) {
                // los componentes aún no están enlazados en el datagen: la pieza sale del id
                String name = entry.getId().getPath();
                if (name.contains("helmet")) {
                    add(ItemTags.HEAD_ARMOR, item);
                } else if (name.contains("legs")) {
                    add(ItemTags.LEG_ARMOR, item);
                } else if (name.contains("boots")) {
                    add(ItemTags.FOOT_ARMOR, item);
                } else {
                    add(ItemTags.CHEST_ARMOR, item);
                }
            } else if (item instanceof MoCItemSword || item instanceof MoCItemWeapon) {
                add(ItemTags.SWORDS, item);
            }
        }

        // ningún ítem vanilla repara estos materiales: los tags existen vacíos para que un datapack los llene
        tag(MoCArmorMaterials.REPAIRS_ARMOR);
        tag(MoCItems.REPAIRS_SILVER);

        add(ItemTags.MEAT, MoCItems.crabraw.get(), MoCItems.crabcooked.get(), MoCItems.ostrichraw.get(),
                MoCItems.ostrichcooked.get(), MoCItems.ratRaw.get(), MoCItems.ratCooked.get(), MoCItems.ratBurger.get(),
                MoCItems.rawTurkey.get(), MoCItems.cookedTurkey.get(), MoCItems.turtleraw.get());
        add(Tags.Items.FOODS_RAW_MEAT, MoCItems.crabraw.get(), MoCItems.ostrichraw.get(), MoCItems.ratRaw.get(),
                MoCItems.rawTurkey.get(), MoCItems.turtleraw.get());
        add(Tags.Items.FOODS_COOKED_MEAT, MoCItems.crabcooked.get(), MoCItems.ostrichcooked.get(),
                MoCItems.ratCooked.get(), MoCItems.cookedTurkey.get());
        add(Tags.Items.FOODS_SOUP, MoCItems.turtlesoup.get());
        add(ItemTags.DURABILITY_ENCHANTABLE, MoCItems.whip.get(), MoCItems.builderHammer.get(),
                MoCItems.staffTeleport.get());
        add(Tags.Items.MUSIC_DISCS, MoCItems.recordshuffle.get());
    }

    private void add(TagKey<Item> tag, Item... entries) {
        TagAppender<Item> appender = tag(tag);
        for (Item entry : entries) {
            appender.add(entry.builtInRegistryHolder().key());
        }
    }
}
