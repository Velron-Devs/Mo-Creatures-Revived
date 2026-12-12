package velrondevs.mocreaturesrevived.datagen.providers;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.registry.MoCEntityTypes;

import java.util.concurrent.CompletableFuture;

/** Tags de tipos de entidad (sustituyen a los antiguos atributos de criatura). */
public class MoCEntityTagProvider extends EntityTypeTagsProvider {

    public MoCEntityTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries,
                                ExistingFileHelper existingFileHelper) {
        super(output, registries, MoCreaturesRevived.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(EntityTypeTags.ARTHROPOD).add(MoCEntityTypes.ANT.get(), MoCEntityTypes.BEE.get(),
                MoCEntityTypes.BUTTERFLY.get(), MoCEntityTypes.CRAB.get(), MoCEntityTypes.CRICKET.get(),
                MoCEntityTypes.DRAGONFLY.get(), MoCEntityTypes.FIREFLY.get(), MoCEntityTypes.FLY.get(),
                MoCEntityTypes.ROACH.get(), MoCEntityTypes.SCORPION.get(), MoCEntityTypes.PET_SCORPION.get());
        tag(EntityTypeTags.UNDEAD).add(MoCEntityTypes.SILVER_SKELETON.get());

        EntityType<?>[] aquatic = {
                MoCEntityTypes.ANCHOVY.get(), MoCEntityTypes.ANGELFISH.get(), MoCEntityTypes.ANGLER.get(),
                MoCEntityTypes.BASS.get(), MoCEntityTypes.CLOWNFISH.get(), MoCEntityTypes.COD.get(),
                MoCEntityTypes.DOLPHIN.get(), MoCEntityTypes.FISHY.get(), MoCEntityTypes.GOLDFISH.get(),
                MoCEntityTypes.HIPPOTANG.get(), MoCEntityTypes.JELLYFISH.get(), MoCEntityTypes.MANDERIN.get(),
                MoCEntityTypes.PIRANHA.get(), MoCEntityTypes.SALMON.get(), MoCEntityTypes.MANTARAY.get(),
                MoCEntityTypes.SHARK.get(), MoCEntityTypes.STINGRAY.get()};
        tag(EntityTypeTags.AQUATIC).add(aquatic);
        tag(EntityTypeTags.CAN_BREATHE_UNDER_WATER).add(aquatic);
    }
}
