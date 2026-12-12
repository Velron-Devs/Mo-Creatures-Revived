package velrondevs.mocreaturesrevived.datagen.providers;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.PoiTypeTags;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.registry.MoCVillagers;

import java.util.concurrent.CompletableFuture;

/** Tags de puntos de interés: los aldeanos sin oficio solo reclaman los de {@code acquirable_job_site}. */
public class MoCPoiTypeTagProvider extends TagsProvider<PoiType> {

    public MoCPoiTypeTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries,
                                 ExistingFileHelper existingFileHelper) {
        super(output, Registries.POINT_OF_INTEREST_TYPE, registries, MoCreaturesRevived.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(PoiTypeTags.ACQUIRABLE_JOB_SITE).add(MoCVillagers.KITTY_BED_POI_KEY);
    }
}
