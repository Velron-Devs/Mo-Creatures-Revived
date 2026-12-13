package velrondevs.mocreaturesrevived.datagen.providers;

import net.minecraft.world.level.block.Block;
import net.minecraft.tags.TagKey;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.registry.MoCBlocks;

import java.util.concurrent.CompletableFuture;

/** Tags de bloques. */
public class MoCBlockTagProvider extends BlockTagsProvider {

    public MoCBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, MoCreaturesRevived.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        add(BlockTags.MINEABLE_WITH_PICKAXE, MoCBlocks.mocStone.get(), MoCBlocks.mocStoneOgre.get());
        add(BlockTags.NEEDS_STONE_TOOL, MoCBlocks.mocStone.get(), MoCBlocks.mocStoneOgre.get());
        add(BlockTags.MINEABLE_WITH_SHOVEL, MoCBlocks.mocDirt.get(), MoCBlocks.mocDirtOgre.get(),
                MoCBlocks.mocGrass.get(), MoCBlocks.mocGrassOgre.get());
        add(BlockTags.DIRT, MoCBlocks.mocDirt.get(), MoCBlocks.mocDirtOgre.get(),
                MoCBlocks.mocGrass.get(), MoCBlocks.mocGrassOgre.get());
        add(BlockTags.MINEABLE_WITH_AXE, MoCBlocks.mocLog.get(), MoCBlocks.mocLogOgre.get(),
                MoCBlocks.mocPlank.get(), MoCBlocks.mocPlankOgre.get());
        add(BlockTags.LOGS, MoCBlocks.mocLog.get(), MoCBlocks.mocLogOgre.get());
        add(BlockItemTags.LOGS_THAT_BURN.block(), MoCBlocks.mocLog.get(), MoCBlocks.mocLogOgre.get());
        add(BlockTags.PLANKS, MoCBlocks.mocPlank.get(), MoCBlocks.mocPlankOgre.get());
        add(BlockTags.LEAVES, MoCBlocks.mocLeaf.get(), MoCBlocks.mocLeafOgre.get());
        add(BlockTags.MINEABLE_WITH_HOE, MoCBlocks.mocLeaf.get(), MoCBlocks.mocLeafOgre.get());
        add(BlockTags.REPLACEABLE, MoCBlocks.mocTallGrass.get(), MoCBlocks.mocTallGrassOgre.get());
        add(BlockTags.REPLACEABLE_BY_TREES, MoCBlocks.mocTallGrass.get(), MoCBlocks.mocTallGrassOgre.get());
        add(BlockTags.SWORD_EFFICIENT, MoCBlocks.mocTallGrass.get(), MoCBlocks.mocTallGrassOgre.get());
    }

    private void add(TagKey<Block> tag, Block... entries) {
        TagAppender<Block> appender = tag(tag);
        for (Block entry : entries) {
            appender.add(entry.builtInRegistryHolder().key());
        }
    }
}
