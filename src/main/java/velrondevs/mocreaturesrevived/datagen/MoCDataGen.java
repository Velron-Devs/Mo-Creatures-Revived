package velrondevs.mocreaturesrevived.datagen;

import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import velrondevs.custommobspawner.biomes.MoCSpawnBiomeModifier;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.data.MoCEggVendorTrade;
import velrondevs.mocreaturesrevived.data.MoCPetKeeperTrade;
import velrondevs.mocreaturesrevived.datagen.providers.MoCBiomeTagProvider;
import velrondevs.mocreaturesrevived.datagen.providers.MoCBlockLootProvider;
import velrondevs.mocreaturesrevived.datagen.providers.MoCBlockTagProvider;
import velrondevs.mocreaturesrevived.datagen.providers.MoCDataMapProvider;
import velrondevs.mocreaturesrevived.datagen.providers.MoCEggVendorTrades;
import velrondevs.mocreaturesrevived.datagen.providers.MoCEntityLootProvider;
import velrondevs.mocreaturesrevived.datagen.providers.MoCEntityTagProvider;
import velrondevs.mocreaturesrevived.datagen.providers.MoCEquipmentAssetProvider;
import velrondevs.mocreaturesrevived.datagen.providers.MoCItemTagProvider;
import velrondevs.mocreaturesrevived.datagen.providers.MoCLangProvider;
import velrondevs.mocreaturesrevived.datagen.providers.MoCModelProvider;
import velrondevs.mocreaturesrevived.datagen.providers.MoCPetKeeperTradeBootstrap;
import velrondevs.mocreaturesrevived.datagen.providers.MoCPoiTypeTagProvider;
import velrondevs.mocreaturesrevived.datagen.providers.MoCRecipeProvider;
import velrondevs.mocreaturesrevived.datagen.providers.MoCSoundProvider;
import velrondevs.mocreaturesrevived.item.MoCItemRecord;
import velrondevs.mocreaturesrevived.registry.MoCSounds;
import velrondevs.mocreaturesrevived.world.MoCWyvernLairData;

import java.util.List;
import java.util.Set;

/** Punto de entrada del datagen ({@code gradlew runClientData}); genera recursos y datos. */
@EventBusSubscriber(modid = MoCreaturesRevived.MOD_ID)
public final class MoCDataGen {

    private MoCDataGen() {
    }

    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
        RegistrySetBuilder entries = new RegistrySetBuilder()
                .add(Registries.NOISE_SETTINGS, MoCWyvernLairData::noiseSettings)
                .add(Registries.DIMENSION_TYPE, MoCWyvernLairData::dimensionType)
                .add(Registries.CONFIGURED_FEATURE, MoCWyvernLairData::configuredFeatures)
                .add(Registries.PLACED_FEATURE, MoCWyvernLairData::placedFeatures)
                .add(Registries.BIOME, MoCWyvernLairData::biome)
                .add(Registries.LEVEL_STEM, MoCWyvernLairData::levelStem)
                .add(Registries.JUKEBOX_SONG, MoCDataGen::jukeboxSongs)
                .add(MoCEggVendorTrade.REGISTRY, MoCEggVendorTrades::bootstrap)
                .add(MoCPetKeeperTrade.REGISTRY, MoCPetKeeperTradeBootstrap::bootstrap)
                .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, MoCSpawnBiomeModifier::bootstrap);
        // a partir de aquí getLookupProvider() incluye lo que se genera arriba
        event.createDatapackRegistryObjects(entries, Set.of(MoCreaturesRevived.MOD_ID));

        event.createProvider(output -> new MoCLangProvider(output, "en_us"));
        // dos proveedores del mismo tipo necesitan nombres distintos; LanguageProvider incluye el idioma
        for (String locale : List.of("ru_ru", "es_es", "es_mx", "es_ar")) {
            event.createProvider(output -> new MoCLangProvider(output, locale));
        }
        event.createProvider(MoCModelProvider::new);
        event.createProvider(MoCSoundProvider::new);
        event.createProvider(MoCEquipmentAssetProvider::new);

        event.createProvider(MoCRecipeProvider.Runner::new);
        event.createProvider((output, registries) -> new LootTableProvider(output, Set.of(), List.of(
                new LootTableProvider.SubProviderEntry(MoCBlockLootProvider::new, LootContextParamSets.BLOCK),
                new LootTableProvider.SubProviderEntry(MoCEntityLootProvider::new, LootContextParamSets.ENTITY)),
                registries));
        event.createBlockAndItemTags(MoCBlockTagProvider::new, MoCItemTagProvider::new);
        event.createProvider(MoCBiomeTagProvider::new);
        event.createProvider(MoCEntityTagProvider::new);
        event.createProvider(MoCDataMapProvider::new);
        event.createProvider(MoCPoiTypeTagProvider::new);
    }

    private static void jukeboxSongs(BootstrapContext<JukeboxSong> context) {
        context.register(MoCItemRecord.SHUFFLING, new JukeboxSong(
                BuiltInRegistries.SOUND_EVENT.wrapAsHolder(MoCSounds.ITEM_RECORD_SHUFFLING.get()),
                Component.translatable("jukebox_song." + MoCreaturesRevived.MOD_ID + ".shuffling"),
                66.5F, 12));
    }
}
