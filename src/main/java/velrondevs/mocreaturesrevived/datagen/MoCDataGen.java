package velrondevs.mocreaturesrevived.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import velrondevs.custommobspawner.biomes.MoCSpawnBiomeModifier;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.data.MoCEggVendorTrade;
import velrondevs.mocreaturesrevived.data.MoCPetKeeperTrade;
import velrondevs.mocreaturesrevived.datagen.providers.MoCPetKeeperTradeBootstrap;
import velrondevs.mocreaturesrevived.datagen.providers.MoCPoiTypeTagProvider;
import velrondevs.mocreaturesrevived.datagen.providers.MoCEggVendorTrades;
import velrondevs.mocreaturesrevived.datagen.providers.MoCBiomeTagProvider;
import velrondevs.mocreaturesrevived.datagen.providers.MoCBlockLootProvider;
import velrondevs.mocreaturesrevived.datagen.providers.MoCBlockStateProvider;
import velrondevs.mocreaturesrevived.datagen.providers.MoCBlockTagProvider;
import velrondevs.mocreaturesrevived.datagen.providers.MoCDataMapProvider;
import velrondevs.mocreaturesrevived.datagen.providers.MoCEntityLootProvider;
import velrondevs.mocreaturesrevived.datagen.providers.MoCEntityTagProvider;
import velrondevs.mocreaturesrevived.datagen.providers.MoCItemModelProvider;
import velrondevs.mocreaturesrevived.datagen.providers.MoCItemTagProvider;
import velrondevs.mocreaturesrevived.datagen.providers.MoCLangProvider;
import velrondevs.mocreaturesrevived.datagen.providers.MoCRecipeProvider;
import velrondevs.mocreaturesrevived.datagen.providers.MoCSoundProvider;
import velrondevs.mocreaturesrevived.item.MoCItemRecord;
import velrondevs.mocreaturesrevived.registry.MoCSounds;
import velrondevs.mocreaturesrevived.world.MoCWyvernLairData;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/** Punto de entrada del datagen ({@code gradlew runData}). */
@EventBusSubscriber(modid = MoCreaturesRevived.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class MoCDataGen {

    private MoCDataGen() {
    }

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        ExistingFileHelper files = event.getExistingFileHelper();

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
        DatapackBuiltinEntriesProvider datapack = new DatapackBuiltinEntriesProvider(
                output, event.getLookupProvider(), entries, Set.of(MoCreaturesRevived.MOD_ID));
        generator.addProvider(event.includeServer(), datapack);
        CompletableFuture<HolderLookup.Provider> registries = datapack.getRegistryProvider();

        boolean client = event.includeClient();
        generator.addProvider(client, new MoCLangProvider(output, "en_us"));
        // dos proveedores del mismo tipo necesitan nombres distintos; LanguageProvider incluye el idioma
        generator.addProvider(client, new MoCLangProvider(output, "ru_ru"));
        for (String spanish : List.of("es_es", "es_mx", "es_ar")) {
            generator.addProvider(client, new MoCLangProvider(output, spanish));
        }
        generator.addProvider(client, new MoCBlockStateProvider(output, files));
        generator.addProvider(client, new MoCItemModelProvider(output, files));
        generator.addProvider(client, new MoCSoundProvider(output, files));

        boolean server = event.includeServer();
        generator.addProvider(server, new MoCRecipeProvider(output, registries));
        generator.addProvider(server, new LootTableProvider(output, Set.of(), List.of(
                new LootTableProvider.SubProviderEntry(MoCBlockLootProvider::new, LootContextParamSets.BLOCK),
                new LootTableProvider.SubProviderEntry(MoCEntityLootProvider::new, LootContextParamSets.ENTITY)),
                registries));
        MoCBlockTagProvider blockTags = new MoCBlockTagProvider(output, registries, files);
        generator.addProvider(server, blockTags);
        generator.addProvider(server, new MoCItemTagProvider(output, registries, blockTags.contentsGetter(), files));
        generator.addProvider(server, new MoCBiomeTagProvider(output, registries, files));
        generator.addProvider(server, new MoCEntityTagProvider(output, registries, files));
        generator.addProvider(server, new MoCDataMapProvider(output, registries));
        generator.addProvider(server, new MoCPoiTypeTagProvider(output, registries, files));
    }

    private static void jukeboxSongs(BootstrapContext<JukeboxSong> context) {
        context.register(MoCItemRecord.SHUFFLING, new JukeboxSong(
                BuiltInRegistries.SOUND_EVENT.wrapAsHolder(MoCSounds.ITEM_RECORD_SHUFFLING.get()),
                Component.translatable("jukebox_song." + MoCreaturesRevived.MOD_ID + ".shuffling"),
                66.5F, 12));
    }
}
