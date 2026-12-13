package velrondevs.mocreaturesrevived.datagen.providers;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.FurnaceFuel;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;
import velrondevs.custommobspawner.MoCSpawnDefaults;
import velrondevs.mocreaturesrevived.datamap.MoCDropData;
import velrondevs.mocreaturesrevived.datamap.MoCDropDefaults;
import velrondevs.mocreaturesrevived.registry.MoCBlocks;
import velrondevs.mocreaturesrevived.registry.MoCDataMaps;
import velrondevs.mocreaturesrevived.registry.MoCItems;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/** Data maps: apariciones por defecto, botín (para JEI), compostables y combustibles. */
public class MoCDataMapProvider extends DataMapProvider {

    public MoCDataMapProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void gather(HolderLookup.Provider provider) {
        var spawns = builder(MoCDataMaps.SPAWN);
        for (MoCSpawnDefaults.Entry entry : MoCSpawnDefaults.entries()) {
            spawns.add(entry.id(), entry.data(), false);
        }

        var drops = builder(MoCDataMaps.DROPS);
        for (Map.Entry<EntityType<?>, List<MoCDropData.Drop>> entry : MoCDropDefaults.build().entrySet()) {
            drops.add(BuiltInRegistries.ENTITY_TYPE.getKey(entry.getKey()), new MoCDropData(entry.getValue()), false);
        }

        var compostables = builder(NeoForgeDataMaps.COMPOSTABLES);
        compostables.add(MoCBlocks.mocLeaf.getId(), new Compostable(0.3F), false);
        compostables.add(MoCBlocks.mocLeafOgre.getId(), new Compostable(0.3F), false);
        compostables.add(MoCBlocks.mocTallGrass.getId(), new Compostable(0.3F), false);
        compostables.add(MoCBlocks.mocTallGrassOgre.getId(), new Compostable(0.3F), false);

        builder(NeoForgeDataMaps.FURNACE_FUELS).add(MoCItems.tusksWood.getId(), new FurnaceFuel(200), false);
    }
}
