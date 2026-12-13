package velrondevs.mocreaturesrevived.config;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Ajustes del mod. Se leen por los campos estáticos en minúscula (los nombres del proxy original).
 * Para cambiarlos en caliente (comandos) se usa {@link #set} con el ConfigValue en mayúsculas.
 */
public final class MoCConfig {

    // ---- cliente
    public static boolean displayPetHealth = true;
    public static boolean displayPetName = true;
    public static boolean displayPetIcons = true;
    public static boolean animateTextures = true;
    public static int particleFX = 3;

    // ---- generales
    public static boolean allowInstaSpawn = false;
    public static boolean debug = false;
    public static boolean forceDespawns = false;

    // ---- criaturas
    public static int minDespawnLightLevel = 2;
    public static int maxDespawnLightLevel = 7;
    public static boolean easyBreeding = false;
    public static boolean elephantBulldozer = true;
    public static int zebraChance = 10;
    public static int ostrichEggDropChance = 3;
    public static boolean staticBed = true;
    public static boolean staticLitter = true;
    public static boolean attackHorses = false;
    public static boolean attackWolves = false;
    public static boolean enableHunters = true;
    public static boolean destroyDrops = false;
    public static boolean killallVillagers = false;
    public static int rareItemDropChance = 25;
    public static int wyvernEggDropChance = 10;
    public static int motherWyvernEggDropChance = 33;

    // ---- acuáticos
    public static boolean attackDolphins = false;

    // ---- monstruos
    public static float ogreStrength = 2.5F;
    public static float caveOgreStrength = 3.0F;
    public static float fireOgreStrength = 2.0F;
    public static short ogreAttackRange = 12;
    public static short fireOgreChance = 25;
    public static short caveOgreChance = 75;
    public static boolean golemDestroyBlocks = true;

    // ---- propiedad
    public static int maxTamed = 10;
    public static int maxOPTamed = 20;
    public static boolean enableOwnership = false;
    public static boolean enableResetOwnership = false;

    // ---- vendedor de huevos
    public static boolean enableEggVendor = true;
    public static int eggVendorSpawnDelay = 24000;
    public static int eggVendorSpawnChance = 35;
    public static int eggVendorDespawnDelay = 48000;

    private static final ModConfigSpec.Builder CLIENT_BUILDER = new ModConfigSpec.Builder();

    static {
        CLIENT_BUILDER.push("global-settings");
    }

    public static final ModConfigSpec.BooleanValue DISPLAY_PET_HEALTH =
            CLIENT_BUILDER.comment("Shows Pet Health").define("displayPetHealth", true);
    public static final ModConfigSpec.BooleanValue DISPLAY_PET_NAME =
            CLIENT_BUILDER.comment("Shows Pet Name").define("displayPetName", true);
    public static final ModConfigSpec.BooleanValue DISPLAY_PET_ICONS =
            CLIENT_BUILDER.comment("Shows Pet Emotes").define("displayPetIcons", true);
    public static final ModConfigSpec.BooleanValue ANIMATE_TEXTURES =
            CLIENT_BUILDER.comment("Animate Textures").define("animateTextures", true);
    public static final ModConfigSpec.IntValue PARTICLE_FX =
            CLIENT_BUILDER.comment("Particle effect density, 0 disables them").defineInRange("particleFX", 3, 0, 10);

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    static {
        BUILDER.push("global-settings");
    }

    public static final ModConfigSpec.BooleanValue ALLOW_INSTA_SPAWN =
            BUILDER.comment("Allows you to instantly spawn MoCreatures from GUI.").define("allowInstaSpawn", false);
    public static final ModConfigSpec.BooleanValue DEBUG =
            BUILDER.comment("Turns on verbose logging").define("debug", false);
    public static final ModConfigSpec.BooleanValue FORCE_DESPAWNS = BUILDER.comment(
            "If true, it will force despawns on all creatures including vanilla for a more dynamic experience while exploring world.",
            "If false, all passive mocreatures will not despawn to prevent other creatures from taking over.",
            "If you experience issues with farm animals despawning, adjust the despawn light levels.")
            .define("forceDespawns", false);

    static {
        BUILDER.pop();
        BUILDER.push("creature-general-settings");
    }

    public static final ModConfigSpec.IntValue MIN_DESPAWN_LIGHT_LEVEL = BUILDER
            .comment("The minimum light level threshold used to determine whether or not to despawn a farm animal.")
            .defineInRange("minDespawnLightLevel", 2, -1, 15);
    public static final ModConfigSpec.IntValue MAX_DESPAWN_LIGHT_LEVEL = BUILDER
            .comment("The maximum light level threshold used to determine whether or not to despawn a farm animal.")
            .defineInRange("maxDespawnLightLevel", 7, -1, 15);
    public static final ModConfigSpec.BooleanValue EASY_BREEDING =
            BUILDER.comment("Makes horse breeding simpler.").define("EasyBreeding", false);
    public static final ModConfigSpec.BooleanValue ELEPHANT_BULLDOZER =
            BUILDER.comment("Allows elephants to break blocks.").define("ElephantBulldozer", true);
    public static final ModConfigSpec.IntValue ZEBRA_CHANCE =
            BUILDER.comment("The percent for spawning a zebra.").defineInRange("ZebraChance", 10, 0, 100);
    public static final ModConfigSpec.IntValue OSTRICH_EGG_DROP_CHANCE = BUILDER
            .comment("A value of 3 means ostriches have a 3% chance to drop an egg.")
            .defineInRange("OstrichEggDropChance", 3, 0, 100);
    public static final ModConfigSpec.BooleanValue STATIC_BED =
            BUILDER.comment("Kitty beds cannot be pushed around.").define("StaticBed", true);
    public static final ModConfigSpec.BooleanValue STATIC_LITTER =
            BUILDER.comment("Litter boxes cannot be pushed around.").define("StaticLitter", true);
    public static final ModConfigSpec.BooleanValue ATTACK_HORSES =
            BUILDER.comment("Allows creatures to attack horses.").define("AttackHorses", false);
    public static final ModConfigSpec.BooleanValue ATTACK_WOLVES =
            BUILDER.comment("Allows creatures to attack wolves.").define("AttackWolves", false);
    public static final ModConfigSpec.BooleanValue ENABLE_HUNTERS = BUILDER
            .comment("Allows creatures to attack other creatures. Not recommended if despawning is off.")
            .define("EnableHunters", true);
    public static final ModConfigSpec.BooleanValue DESTROY_DROPS =
            BUILDER.comment("Destroys items dropped by hunted creatures.").define("DestroyDrops", false);
    public static final ModConfigSpec.BooleanValue KILL_ALL_VILLAGERS =
            BUILDER.comment("Allows creatures to kill villagers.").define("KillAllVillagers", false);
    public static final ModConfigSpec.IntValue RARE_ITEM_DROP_CHANCE = BUILDER
            .comment("A value of 25 means Horses/Ostriches/Scorpions/etc. have a 25% chance to drop a rare item such as a heart of darkness, unicorn, bone when killed.")
            .defineInRange("RareItemDropChance", 25, 0, 100);
    public static final ModConfigSpec.IntValue WYVERN_EGG_DROP_CHANCE = BUILDER
            .comment("A value of 10 means wyverns have a 10% chance to drop an egg.")
            .defineInRange("WyvernEggDropChance", 10, 0, 100);
    public static final ModConfigSpec.IntValue MOTHER_WYVERN_EGG_DROP_CHANCE = BUILDER
            .comment("A value of 33 means mother wyverns have a 33% chance to drop an egg.")
            .defineInRange("MotherWyvernEggDropChance", 33, 0, 100);

    static {
        BUILDER.pop();
        BUILDER.push("water-mob-general-settings");
    }

    public static final ModConfigSpec.BooleanValue ATTACK_DOLPHINS =
            BUILDER.comment("Allows water creatures to attack dolphins.").define("AttackDolphins", false);

    static {
        BUILDER.pop();
        BUILDER.push("monster-general-settings");
    }

    public static final ModConfigSpec.DoubleValue OGRE_STRENGTH =
            BUILDER.comment("The block destruction radius of green Ogres").defineInRange("OgreStrength", 2.5D, 0D, 10D);
    public static final ModConfigSpec.DoubleValue CAVE_OGRE_STRENGTH =
            BUILDER.comment("The block destruction radius of Cave Ogres").defineInRange("CaveOgreStrength", 3.0D, 0D, 10D);
    public static final ModConfigSpec.DoubleValue FIRE_OGRE_STRENGTH =
            BUILDER.comment("The block destruction radius of Fire Ogres").defineInRange("FireOgreStrength", 2.0D, 0D, 10D);
    public static final ModConfigSpec.IntValue OGRE_ATTACK_RANGE =
            BUILDER.comment("The block radius where ogres 'smell' players").defineInRange("OgreAttackRange", 12, 0, 64);
    public static final ModConfigSpec.IntValue FIRE_OGRE_CHANCE = BUILDER
            .comment("The chance percentage of spawning Fire ogres in the Overworld")
            .defineInRange("FireOgreChance", 25, 0, 100);
    public static final ModConfigSpec.IntValue CAVE_OGRE_CHANCE = BUILDER
            .comment("The chance percentage of spawning Cave ogres at depth of 50 in the Overworld")
            .defineInRange("CaveOgreChance", 75, 0, 100);
    public static final ModConfigSpec.BooleanValue GOLEM_DESTROY_BLOCKS =
            BUILDER.comment("Allows Big Golems to break blocks.").define("golemDestroyBlocks", true);

    static {
        BUILDER.pop();
        BUILDER.push("ownership-settings");
    }

    public static final ModConfigSpec.IntValue MAX_TAMED = BUILDER
            .comment("Max tamed creatures a player can have. Requires enableOwnership to be set to true.")
            .defineInRange("maxTamedPerPlayer", 10, 0, 10000);
    public static final ModConfigSpec.IntValue MAX_OP_TAMED = BUILDER
            .comment("Max tamed creatures an op can have. Requires enableOwnership to be set to true.")
            .defineInRange("maxTamedPerOP", 20, 0, 10000);
    public static final ModConfigSpec.BooleanValue ENABLE_OWNERSHIP = BUILDER
            .comment("Assigns player as owner for each creature they tame. Only the owner can interact with the tamed creature.")
            .define("enableOwnership", false);
    public static final ModConfigSpec.BooleanValue ENABLE_RESET_OWNERSHIP = BUILDER
            .comment("Allows players to remove a tamed creatures owner essentially untaming it.")
            .define("enableResetOwnerScroll", false);

    static {
        BUILDER.pop();
        BUILDER.push("egg-vendor-settings");
    }

    public static final ModConfigSpec.BooleanValue ENABLE_EGG_VENDOR = BUILDER
            .comment("Makes the Egg Vendor show up near players from time to time. Also needs the doTraderSpawning and doMobSpawning game rules.")
            .define("enableEggVendor", true);
    public static final ModConfigSpec.IntValue EGG_VENDOR_SPAWN_DELAY = BUILDER
            .comment("Ticks between Egg Vendor spawn attempts (24000 = one Minecraft day).")
            .defineInRange("eggVendorSpawnDelay", 24000, 1200, 1000000);
    public static final ModConfigSpec.IntValue EGG_VENDOR_SPAWN_CHANCE = BUILDER
            .comment("Percent chance that an attempt spawns the Egg Vendor.")
            .defineInRange("eggVendorSpawnChance", 35, 0, 100);
    public static final ModConfigSpec.IntValue EGG_VENDOR_DESPAWN_DELAY = BUILDER
            .comment("Ticks a naturally spawned Egg Vendor stays before leaving.")
            .defineInRange("eggVendorDespawnDelay", 48000, 1200, 1000000);

    private static final Map<String, EntitySettings> ENTITY_SETTINGS = new LinkedHashMap<>();

    static {
        BUILDER.pop();
        BUILDER.comment("Per creature spawn overrides. A value of -1 keeps the value of the spawn data map.").push("entities");
        for (String name : new String[] {
                "ant", "bee", "butterfly", "crab", "cricket", "dragonfly", "firefly", "fly", "maggot", "snail", "roach",
                "blackbear", "grizzlybear", "wildpolarbear", "pandabear", "bird", "boar", "bunny", "crocodile", "deer",
                "duck", "elephant", "ent", "fox", "goat", "kitty", "komododragon", "leopard", "lion", "mole", "mouse",
                "ostrich", "panther", "raccoon", "tiger", "turkey", "turtle", "wildhorse", "wyvern",
                "dolphin", "fishy", "jellyfish", "piranha", "mantaray", "stingray", "shark", "anchovy", "angelfish",
                "angler", "clownfish", "goldfish", "hippotang", "manderin",
                "hellrat", "horsemob", "minigolem", "greenogre", "fireogre", "caveogre", "rat", "scorpion",
                "silverskeleton", "werewolf", "wraith", "wwolf", "manticore",
                "bass", "cod", "salmon", "snake", "biggolem", "flamewraith"}) {
            BUILDER.push(name);
            ENTITY_SETTINGS.put(name, new EntitySettings(
                    BUILDER.define("canspawn", true),
                    BUILDER.defineInRange("frequency", -1, -1, 1000),
                    BUILDER.defineInRange("minspawn", -1, -1, 64),
                    BUILDER.defineInRange("maxspawn", -1, -1, 64),
                    BUILDER.defineInRange("maxchunk", -1, -1, 128)));
            BUILDER.pop();
        }
        BUILDER.pop();
        CLIENT_BUILDER.pop();
    }

    public static final ModConfigSpec SPEC = BUILDER.build();
    public static final ModConfigSpec CLIENT_SPEC = CLIENT_BUILDER.build();

    /** Ajustes de aparición de una criatura; -1 significa "usar el data map". */
    public record EntitySettings(ModConfigSpec.BooleanValue canSpawn, ModConfigSpec.IntValue frequency,
            ModConfigSpec.IntValue minSpawn, ModConfigSpec.IntValue maxSpawn, ModConfigSpec.IntValue maxInChunk) {
    }

    private MoCConfig() {
    }

    public static void register(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.LOCAL, SPEC, MoCreaturesRevived.MOD_ID + "-common.toml");
        container.registerConfig(ModConfig.Type.CLIENT, CLIENT_SPEC);
        modBus.addListener(ModConfigEvent.Loading.class, event -> onConfig(event.getConfig()));
        modBus.addListener(ModConfigEvent.Reloading.class, event -> onConfig(event.getConfig()));
    }

    /** @return los ajustes de la criatura (id sin namespace, p. ej. "blackbear"), o null si no tiene. */
    public static EntitySettings getEntitySettings(String entityName) {
        return ENTITY_SETTINGS.get(entityName);
    }

    public static Map<String, EntitySettings> getAllEntitySettings() {
        return Collections.unmodifiableMap(ENTITY_SETTINGS);
    }

    /** Cambia un ajuste, lo guarda en disco y actualiza los campos estáticos. */
    public static <T> void set(ModConfigSpec.ConfigValue<T> value, T newValue) {
        value.set(newValue);
        value.save();
        if (SPEC.isLoaded()) {
            bakeCommon();
        }
        if (CLIENT_SPEC.isLoaded()) {
            bakeClient();
        }
    }

    public static boolean getDisplayPetName() {
        return displayPetName;
    }

    public static boolean getDisplayPetIcons() {
        return displayPetIcons;
    }

    public static boolean getDisplayPetHealth() {
        return displayPetHealth;
    }

    public static boolean getAnimateTextures() {
        return animateTextures;
    }

    public static int getParticleFX() {
        return particleFX;
    }

    private static void onConfig(ModConfig config) {
        if (config.getSpec() == SPEC) {
            bakeCommon();
        } else if (config.getSpec() == CLIENT_SPEC) {
            bakeClient();
        }
    }

    private static void bakeClient() {
        displayPetHealth = DISPLAY_PET_HEALTH.get();
        displayPetName = DISPLAY_PET_NAME.get();
        displayPetIcons = DISPLAY_PET_ICONS.get();
        animateTextures = ANIMATE_TEXTURES.get();
        particleFX = PARTICLE_FX.get();
    }

    private static void bakeCommon() {
        allowInstaSpawn = ALLOW_INSTA_SPAWN.get();
        debug = DEBUG.get();
        forceDespawns = FORCE_DESPAWNS.get();
        minDespawnLightLevel = MIN_DESPAWN_LIGHT_LEVEL.get();
        maxDespawnLightLevel = MAX_DESPAWN_LIGHT_LEVEL.get();
        easyBreeding = EASY_BREEDING.get();
        elephantBulldozer = ELEPHANT_BULLDOZER.get();
        zebraChance = ZEBRA_CHANCE.get();
        ostrichEggDropChance = OSTRICH_EGG_DROP_CHANCE.get();
        staticBed = STATIC_BED.get();
        staticLitter = STATIC_LITTER.get();
        attackHorses = ATTACK_HORSES.get();
        attackWolves = ATTACK_WOLVES.get();
        enableHunters = ENABLE_HUNTERS.get();
        destroyDrops = DESTROY_DROPS.get();
        killallVillagers = KILL_ALL_VILLAGERS.get();
        rareItemDropChance = RARE_ITEM_DROP_CHANCE.get();
        wyvernEggDropChance = WYVERN_EGG_DROP_CHANCE.get();
        motherWyvernEggDropChance = MOTHER_WYVERN_EGG_DROP_CHANCE.get();
        attackDolphins = ATTACK_DOLPHINS.get();
        ogreStrength = OGRE_STRENGTH.get().floatValue();
        caveOgreStrength = CAVE_OGRE_STRENGTH.get().floatValue();
        fireOgreStrength = FIRE_OGRE_STRENGTH.get().floatValue();
        ogreAttackRange = OGRE_ATTACK_RANGE.get().shortValue();
        fireOgreChance = FIRE_OGRE_CHANCE.get().shortValue();
        caveOgreChance = CAVE_OGRE_CHANCE.get().shortValue();
        golemDestroyBlocks = GOLEM_DESTROY_BLOCKS.get();
        maxTamed = MAX_TAMED.get();
        maxOPTamed = MAX_OP_TAMED.get();
        enableOwnership = ENABLE_OWNERSHIP.get();
        enableResetOwnership = ENABLE_RESET_OWNERSHIP.get();
        enableEggVendor = ENABLE_EGG_VENDOR.get();
        eggVendorSpawnDelay = EGG_VENDOR_SPAWN_DELAY.get();
        eggVendorSpawnChance = EGG_VENDOR_SPAWN_CHANCE.get();
        eggVendorDespawnDelay = EGG_VENDOR_DESPAWN_DELAY.get();
    }
}
