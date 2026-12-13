package velrondevs.mocreaturesrevived.datagen.providers;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.PoiTypeTagsProvider;
import net.minecraft.tags.PoiTypeTags;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.registry.MoCVillagers;

import java.util.concurrent.CompletableFuture;

/** Tags de puntos de interés: los aldeanos sin oficio solo reclaman los de {@code acquirable_job_site}. */
public class MoCPoiTypeTagProvider extends PoiTypeTagsProvider {

    public MoCPoiTypeTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, MoCreaturesRevived.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(PoiTypeTags.ACQUIRABLE_JOB_SITE).add(MoCVillagers.KITTY_BED_POI_KEY);
    }
}
