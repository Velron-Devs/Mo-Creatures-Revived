package velrondevs.mocreaturesrevived.datagen.providers;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredHolder;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.item.MoCItemSword;
import velrondevs.mocreaturesrevived.item.MoCItemWeapon;
import velrondevs.mocreaturesrevived.registry.MoCItems;

import java.util.concurrent.CompletableFuture;

/** Tags de ítems. */
public class MoCItemTagProvider extends ItemTagsProvider {

    public MoCItemTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries,
                              CompletableFuture<TagLookup<Block>> blockTags, ExistingFileHelper existingFileHelper) {
        super(output, registries, blockTags, MoCreaturesRevived.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        copy(BlockTags.LOGS, ItemTags.LOGS);
        copy(BlockTags.LOGS_THAT_BURN, ItemTags.LOGS_THAT_BURN);
        copy(BlockTags.PLANKS, ItemTags.PLANKS);
        copy(BlockTags.LEAVES, ItemTags.LEAVES);
        copy(BlockTags.DIRT, ItemTags.DIRT);

        for (DeferredHolder<Item, ? extends Item> entry : MoCItems.ITEMS.getEntries()) {
            Item item = entry.get();
            if (item instanceof ArmorItem armor) {
                switch (armor.getType()) {
                    case HELMET -> tag(ItemTags.HEAD_ARMOR).add(item);
                    case CHESTPLATE -> tag(ItemTags.CHEST_ARMOR).add(item);
                    case LEGGINGS -> tag(ItemTags.LEG_ARMOR).add(item);
                    case BOOTS -> tag(ItemTags.FOOT_ARMOR).add(item);
                    default -> {
                    }
                }
            } else if (item instanceof MoCItemSword || item instanceof MoCItemWeapon) {
                tag(ItemTags.SWORDS).add(item);
            }
        }

        tag(ItemTags.MEAT).add(MoCItems.crabraw.get(), MoCItems.crabcooked.get(), MoCItems.ostrichraw.get(),
                MoCItems.ostrichcooked.get(), MoCItems.ratRaw.get(), MoCItems.ratCooked.get(), MoCItems.ratBurger.get(),
                MoCItems.rawTurkey.get(), MoCItems.cookedTurkey.get(), MoCItems.turtleraw.get());
        tag(Tags.Items.FOODS_RAW_MEAT).add(MoCItems.crabraw.get(), MoCItems.ostrichraw.get(), MoCItems.ratRaw.get(),
                MoCItems.rawTurkey.get(), MoCItems.turtleraw.get());
        tag(Tags.Items.FOODS_COOKED_MEAT).add(MoCItems.crabcooked.get(), MoCItems.ostrichcooked.get(),
                MoCItems.ratCooked.get(), MoCItems.cookedTurkey.get());
        tag(Tags.Items.FOODS_SOUP).add(MoCItems.turtlesoup.get());
        tag(ItemTags.DURABILITY_ENCHANTABLE).add(MoCItems.whip.get(), MoCItems.builderHammer.get(),
                MoCItems.staffTeleport.get());
        tag(Tags.Items.MUSIC_DISCS).add(MoCItems.recordshuffle.get());
    }
}
