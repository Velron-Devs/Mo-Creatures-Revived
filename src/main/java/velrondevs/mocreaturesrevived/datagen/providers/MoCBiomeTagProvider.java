package velrondevs.mocreaturesrevived.datagen.providers;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.BiomeTagsProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.common.Tags;
import velrondevs.custommobspawner.biomes.MoCBiomeGroups;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

import java.util.concurrent.CompletableFuture;

/** Tags de bioma: los grupos de aparición del CustomSpawner. */
public class MoCBiomeTagProvider extends BiomeTagsProvider {

    public MoCBiomeTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, MoCreaturesRevived.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        for (MoCBiomeGroups.Group group : MoCBiomeGroups.defaults().values()) {
            var appender = tag(group.tag());
            for (TagKey<Biome> included : group.tags()) {
                if (included.location().getNamespace().equals(Identifier.DEFAULT_NAMESPACE)) {
                    appender.addTag(included);
                } else {
                    appender.addOptionalTag(included);
                }
            }
            for (ResourceKey<Biome> biome : group.biomes()) {
                appender.add(biome);
            }
        }
        tag(Tags.Biomes.NO_DEFAULT_MONSTERS).add(MoCreaturesRevived.WYVERN_LAIR_BIOME);
    }
}
