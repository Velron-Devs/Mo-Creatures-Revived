package velrondevs.mocreaturesrevived;

import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import velrondevs.custommobspawner.CustomSpawner;
import velrondevs.mocreaturesrevived.command.MoCCommands;
import velrondevs.mocreaturesrevived.config.MoCConfig;
import velrondevs.mocreaturesrevived.data.MoCEggVendorTrade;
import velrondevs.mocreaturesrevived.data.MoCPetKeeperTrade;
import velrondevs.mocreaturesrevived.entity.villager.MoCEggVendorSpawner;
import velrondevs.mocreaturesrevived.entity.villager.MoCPetKeeperTrades;
import velrondevs.mocreaturesrevived.network.MoCMessageHandler;
import velrondevs.mocreaturesrevived.registry.MoCArmorMaterials;
import velrondevs.mocreaturesrevived.registry.MoCBlocks;
import velrondevs.mocreaturesrevived.registry.MoCCreativeTabs;
import velrondevs.mocreaturesrevived.registry.MoCDataComponents;
import velrondevs.mocreaturesrevived.registry.MoCEntityAttributes;
import velrondevs.mocreaturesrevived.registry.MoCEntityTypes;
import velrondevs.mocreaturesrevived.registry.MoCItems;
import velrondevs.mocreaturesrevived.registry.MoCParticles;
import velrondevs.mocreaturesrevived.registry.MoCSounds;
import velrondevs.mocreaturesrevived.registry.MoCVillagers;
import velrondevs.mocreaturesrevived.world.MoCFeatures;

import java.util.UUID;

@Mod(MoCreaturesRevived.MOD_ID)
public class MoCreaturesRevived {

    public static final String MOD_ID = "mocreaturesrevived";
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final String MOC_LOGO = ChatFormatting.WHITE + "[" + ChatFormatting.AQUA + "Mo'Creatures" + ChatFormatting.WHITE + "]";
    public static final GameProfile MOCFAKEPLAYER =
            new GameProfile(UUID.fromString("6E379B45-1111-2222-3333-2FE1A88BCD66"), "[MoCreatures]");

    /** Dimensión "Wyvern Lair" (los archivos de la dimensión salen por datagen). */
    public static final ResourceKey<Level> WYVERN_LAIR = ResourceKey.create(Registries.DIMENSION, id("wyvern_lair"));
    public static final ResourceKey<Biome> WYVERN_LAIR_BIOME = ResourceKey.create(Registries.BIOME, id("wyvernbiome"));

    public MoCreaturesRevived(IEventBus modBus, ModContainer container) {
        MoCSounds.SOUND_EVENTS.register(modBus);
        MoCBlocks.BLOCKS.register(modBus);
        MoCArmorMaterials.ARMOR_MATERIALS.register(modBus);
        MoCDataComponents.DATA_COMPONENTS.register(modBus);
        MoCEntityTypes.ENTITY_TYPES.register(modBus);
        MoCItems.ITEMS.register(modBus);
        MoCParticles.PARTICLE_TYPES.register(modBus);
        MoCCreativeTabs.CREATIVE_TABS.register(modBus);
        MoCFeatures.FEATURES.register(modBus);

        modBus.addListener(MoCEntityAttributes::onAttributeCreation);
        modBus.addListener(MoCCreativeTabs::onBuildContents);
        modBus.addListener(MoCMessageHandler::register);
        NeoForge.EVENT_BUS.addListener(MoCCommands::onRegisterCommands);
        modBus.addListener(MoCEggVendorTrade::register);
        NeoForge.EVENT_BUS.addListener(MoCEggVendorSpawner::onModifyCustomSpawners);
        MoCVillagers.POI_TYPES.register(modBus);
        MoCVillagers.PROFESSIONS.register(modBus);
        modBus.addListener(MoCPetKeeperTrade::register);
        NeoForge.EVENT_BUS.addListener(MoCPetKeeperTrades::onVillagerTrades);

        MoCConfig.register(modBus, container);
        CustomSpawner.register(modBus, container);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
