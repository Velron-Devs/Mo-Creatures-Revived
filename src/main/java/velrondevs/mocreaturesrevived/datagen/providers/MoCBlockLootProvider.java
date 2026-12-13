package velrondevs.mocreaturesrevived.datagen.providers;

import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;
import velrondevs.mocreaturesrevived.block.MoCBlockLeaf;
import velrondevs.mocreaturesrevived.block.MoCBlockTallGrass;
import velrondevs.mocreaturesrevived.registry.MoCBlocks;

import java.util.Set;

/** Botín de bloques: todo se suelta a sí mismo; hojas y hierba alta solo con tijeras. */
public class MoCBlockLootProvider extends BlockLootSubProvider {

    public MoCBlockLootProvider(LootTableSubProvider.Context output) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), output);
    }

    @Override
    protected void generate() {
        for (Block block : getKnownBlocks()) {
            if (block instanceof MoCBlockLeaf || block instanceof MoCBlockTallGrass) {
                add(block, createShearsOnlyDrop(block));
            } else {
                dropSelf(block);
            }
        }
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        // el marcador de la cama de gato no tiene ítem ni botín
        return MoCBlocks.BLOCKS.getEntries().stream().<Block>map(DeferredHolder::get)
                .filter(block -> block != MoCBlocks.kittyBedMarker.get())
                .toList();
    }
}
