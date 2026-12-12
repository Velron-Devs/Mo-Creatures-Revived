package velrondevs.mocreaturesrevived.datagen.providers;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.registry.MoCBlocks;

import java.util.concurrent.CompletableFuture;

/** Tags de bloques. */
public class MoCBlockTagProvider extends BlockTagsProvider {

    public MoCBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries,
                               ExistingFileHelper existingFileHelper) {
        super(output, registries, MoCreaturesRevived.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(MoCBlocks.mocStone.get(), MoCBlocks.mocStoneOgre.get());
        tag(BlockTags.NEEDS_STONE_TOOL).add(MoCBlocks.mocStone.get(), MoCBlocks.mocStoneOgre.get());
        tag(BlockTags.MINEABLE_WITH_SHOVEL).add(MoCBlocks.mocDirt.get(), MoCBlocks.mocDirtOgre.get(),
                MoCBlocks.mocGrass.get(), MoCBlocks.mocGrassOgre.get());
        tag(BlockTags.DIRT).add(MoCBlocks.mocDirt.get(), MoCBlocks.mocDirtOgre.get(),
                MoCBlocks.mocGrass.get(), MoCBlocks.mocGrassOgre.get());
        tag(BlockTags.MINEABLE_WITH_AXE).add(MoCBlocks.mocLog.get(), MoCBlocks.mocLogOgre.get(),
                MoCBlocks.mocPlank.get(), MoCBlocks.mocPlankOgre.get());
        tag(BlockTags.LOGS).add(MoCBlocks.mocLog.get(), MoCBlocks.mocLogOgre.get());
        tag(BlockTags.LOGS_THAT_BURN).add(MoCBlocks.mocLog.get(), MoCBlocks.mocLogOgre.get());
        tag(BlockTags.PLANKS).add(MoCBlocks.mocPlank.get(), MoCBlocks.mocPlankOgre.get());
        tag(BlockTags.LEAVES).add(MoCBlocks.mocLeaf.get(), MoCBlocks.mocLeafOgre.get());
        tag(BlockTags.MINEABLE_WITH_HOE).add(MoCBlocks.mocLeaf.get(), MoCBlocks.mocLeafOgre.get());
        tag(BlockTags.REPLACEABLE).add(MoCBlocks.mocTallGrass.get(), MoCBlocks.mocTallGrassOgre.get());
        tag(BlockTags.REPLACEABLE_BY_TREES).add(MoCBlocks.mocTallGrass.get(), MoCBlocks.mocTallGrassOgre.get());
        tag(BlockTags.SWORD_EFFICIENT).add(MoCBlocks.mocTallGrass.get(), MoCBlocks.mocTallGrassOgre.get());
    }
}
