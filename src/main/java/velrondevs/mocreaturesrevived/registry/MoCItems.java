package velrondevs.mocreaturesrevived.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.item.ItemBuilderHammer;
import velrondevs.mocreaturesrevived.item.ItemStaffPortal;
import velrondevs.mocreaturesrevived.item.ItemStaffTeleport;
import velrondevs.mocreaturesrevived.item.MoCItem;
import velrondevs.mocreaturesrevived.item.MoCItemArmor;
import velrondevs.mocreaturesrevived.item.MoCItemEgg;
import velrondevs.mocreaturesrevived.item.MoCItemFood;
import velrondevs.mocreaturesrevived.item.MoCItemHayStack;
import velrondevs.mocreaturesrevived.item.MoCItemHorseAmulet;
import velrondevs.mocreaturesrevived.item.MoCItemHorseSaddle;
import velrondevs.mocreaturesrevived.item.MoCItemKittyBed;
import velrondevs.mocreaturesrevived.item.MoCItemLitterBox;
import velrondevs.mocreaturesrevived.item.MoCItemPetAmulet;
import velrondevs.mocreaturesrevived.item.MoCItemRecord;
import velrondevs.mocreaturesrevived.item.MoCItemSugarLump;
import velrondevs.mocreaturesrevived.item.MoCItemSword;
import velrondevs.mocreaturesrevived.item.MoCItemTurtleSoup;
import velrondevs.mocreaturesrevived.item.MoCItemWeapon;
import velrondevs.mocreaturesrevived.item.MoCItemWhip;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.UnaryOperator;

public class MoCItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MoCreaturesRevived.MOD_ID);

    /** Huevos generadores, en orden de registro (van a la pestaña vanilla de huevos). */
    public static final List<DeferredItem<SpawnEggItem>> SPAWN_EGGS = new ArrayList<>();

    /** Criatura y colores de cada huevo (no se pueden leer del ítem hasta que se cargan los datapacks). */
    public static final Map<DeferredItem<SpawnEggItem>, SpawnEggInfo> SPAWN_EGG_INFO = new LinkedHashMap<>();

    public record SpawnEggInfo(DeferredHolder<EntityType<?>, ? extends EntityType<?>> type, int primaryColor, int secondaryColor) {
    }

    /** Etiqueta vacía: la espada de plata no se repara. */
    public static final TagKey<Item> REPAIRS_SILVER = TagKey.create(Registries.ITEM, MoCreaturesRevived.id("repairs_silver"));

    private static final ToolMaterial SILVER = new ToolMaterial(BlockTags.INCORRECT_FOR_WOODEN_TOOL, 250, 6.0F, 4.0F, 15,
            REPAIRS_SILVER);

    public static final DeferredItem<SpawnEggItem> eggVendorSpawnEgg =
            spawnEgg("eggvendor", MoCEntityTypes.EGG_VENDOR, 3046706, 12422002);

    public static final DeferredItem<MoCItemRecord> recordshuffle = register("recordshuffle", MoCItemRecord::new, p -> p.stacksTo(1));
    public static final DeferredItem<MoCItemHorseSaddle> horsesaddle = register("horsesaddle", MoCItemHorseSaddle::new, p -> p.stacksTo(32));

    public static final DeferredItem<MoCItem> sharkteeth = simple("sharkteeth");
    public static final DeferredItem<MoCItemHayStack> haystack = register("haystack", MoCItemHayStack::new, p -> p.stacksTo(16));
    public static final DeferredItem<MoCItemSugarLump> sugarlump =
            register("sugarlump", MoCItemSugarLump::new, p -> p.stacksTo(32).food(foodProperties(3, 0.6F)));
    public static final DeferredItem<MoCItemEgg> mocegg = register("mocegg", MoCItemEgg::new, p -> p.stacksTo(16));
    public static final DeferredItem<MoCItem> bigcatclaw = simple("bigcatclaw");
    public static final DeferredItem<MoCItemWhip> whip = register("whip", MoCItemWhip::new, p -> p.durability(24));
    public static final DeferredItem<ItemStaffPortal> staffPortal = register("staffportal", ItemStaffPortal::new, p -> p.durability(3));
    public static final DeferredItem<ItemStaffTeleport> staffTeleport = register("staffteleport", ItemStaffTeleport::new, p -> p.durability(128));

    public static final DeferredItem<MoCItem> medallion = simple("medallion");
    /** Camas de gato por color, en el orden de los colores de lana de 1.12. */
    @SuppressWarnings("unchecked")
    public static final DeferredItem<MoCItemKittyBed>[] kittybed = new DeferredItem[16];
    public static final DeferredItem<MoCItemLitterBox> litterbox = register("kittylitter", MoCItemLitterBox::new, p -> p.stacksTo(16));
    public static final DeferredItem<MoCItem> woolball = simple("woolball");

    public static final DeferredItem<MoCItem> petfood = simple("petfood");
    public static final DeferredItem<ItemBuilderHammer> builderHammer = register("builderhammer", ItemBuilderHammer::new, p -> p.durability(2048));

    public static final DeferredItem<MoCItem> hideCroc = simple("reptilehide");
    public static final DeferredItem<MoCItem> fur = simple("fur");

    public static final DeferredItem<MoCItem> essencedarkness = simple("essencedarkness");
    public static final DeferredItem<MoCItem> essencefire = simple("essencefire");
    public static final DeferredItem<MoCItem> essenceundead = simple("essenceundead");
    public static final DeferredItem<MoCItem> essencelight = simple("essencelight");

    public static final DeferredItem<MoCItemHorseAmulet> amuletbone = register("amuletbone", MoCItemHorseAmulet::new, p -> p.stacksTo(1));
    public static final DeferredItem<MoCItemHorseAmulet> amuletbonefull = register("amuletbonefull", MoCItemHorseAmulet::new, p -> p.stacksTo(1));
    public static final DeferredItem<MoCItemHorseAmulet> amuletghost = register("amuletghost", MoCItemHorseAmulet::new, p -> p.stacksTo(1));
    public static final DeferredItem<MoCItemHorseAmulet> amuletghostfull = register("amuletghostfull", MoCItemHorseAmulet::new, p -> p.stacksTo(1));
    public static final DeferredItem<MoCItemHorseAmulet> amuletfairy = register("amuletfairy", MoCItemHorseAmulet::new, p -> p.stacksTo(1));
    public static final DeferredItem<MoCItemHorseAmulet> amuletfairyfull = register("amuletfairyfull", MoCItemHorseAmulet::new, p -> p.stacksTo(1));
    public static final DeferredItem<MoCItemHorseAmulet> amuletpegasus = register("amuletpegasus", MoCItemHorseAmulet::new, p -> p.stacksTo(1));
    public static final DeferredItem<MoCItemHorseAmulet> amuletpegasusfull = register("amuletpegasusfull", MoCItemHorseAmulet::new, p -> p.stacksTo(1));
    public static final DeferredItem<MoCItemPetAmulet> fishnet = register("fishnet", MoCItemPetAmulet::new, p -> p.stacksTo(1));
    public static final DeferredItem<MoCItemPetAmulet> fishnetfull = register("fishnetfull", MoCItemPetAmulet::new, p -> p.stacksTo(1));
    public static final DeferredItem<MoCItemPetAmulet> petamulet = register("petamulet", p -> new MoCItemPetAmulet(1, p), p -> p.stacksTo(1));
    public static final DeferredItem<MoCItemPetAmulet> petamuletfull = register("petamuletfull", p -> new MoCItemPetAmulet(1, p), p -> p.stacksTo(1));

    public static final DeferredItem<MoCItem> heartdarkness = simple("heartdarkness");
    public static final DeferredItem<MoCItem> heartfire = simple("heartfire");
    public static final DeferredItem<MoCItem> heartundead = simple("heartundead");
    public static final DeferredItem<MoCItem> unicornhorn = simple("unicornhorn");
    public static final DeferredItem<MoCItem> horsearmorcrystal = simple("horsearmorcrystal");

    public static final DeferredItem<MoCItem> animalHide = simple("hide");
    public static final DeferredItem<MoCItem> chitinCave = simple("chitinblack");
    public static final DeferredItem<MoCItem> chitinFrost = simple("chitinfrost");
    public static final DeferredItem<MoCItem> chitinNether = simple("chitinnether");
    public static final DeferredItem<MoCItem> chitin = simple("chitin");

    // Armas
    public static final DeferredItem<MoCItemSword> nunchaku = sword("nunchaku", ToolMaterial.IRON, 0);
    public static final DeferredItem<MoCItemSword> sai = sword("sai", ToolMaterial.IRON, 0);
    public static final DeferredItem<MoCItemSword> bo = sword("bo", ToolMaterial.IRON, 0);
    public static final DeferredItem<MoCItemSword> katana = sword("katana", ToolMaterial.IRON, 0);
    public static final DeferredItem<MoCItemSword> sharksword = sword("sharksword", ToolMaterial.IRON, 0);
    public static final DeferredItem<MoCItemSword> silversword = sword("silversword", SILVER, 0);

    public static final DeferredItem<MoCItemSword> scorpSwordCave = sword("scorpswordcave", ToolMaterial.IRON, 4);
    public static final DeferredItem<MoCItemSword> scorpSwordFrost = sword("scorpswordfrost", ToolMaterial.IRON, 2);
    public static final DeferredItem<MoCItemSword> scorpSwordNether = sword("scorpswordnether", ToolMaterial.IRON, 3);
    public static final DeferredItem<MoCItemSword> scorpSwordDirt = sword("scorpsworddirt", ToolMaterial.IRON, 1);
    public static final DeferredItem<MoCItemWeapon> scorpStingCave =
            register("scorpstingcave", p -> new MoCItemWeapon(ToolMaterial.GOLD, 4, true, p), p -> p);
    public static final DeferredItem<MoCItemWeapon> scorpStingFrost =
            register("scorpstingfrost", p -> new MoCItemWeapon(ToolMaterial.GOLD, 2, true, p), p -> p);
    public static final DeferredItem<MoCItemWeapon> scorpStingNether =
            register("scorpstingnether", p -> new MoCItemWeapon(ToolMaterial.GOLD, 3, true, p), p -> p);
    public static final DeferredItem<MoCItemWeapon> scorpStingDirt =
            register("scorpstingdirt", p -> new MoCItemWeapon(ToolMaterial.GOLD, 1, true, p), p -> p);

    public static final DeferredItem<MoCItemWeapon> tusksWood =
            register("tuskswood", p -> new MoCItemWeapon(ToolMaterial.WOOD, p),
                    p -> p.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE));
    public static final DeferredItem<MoCItemWeapon> tusksIron =
            register("tusksiron", p -> new MoCItemWeapon(ToolMaterial.IRON, p), p -> p);
    public static final DeferredItem<MoCItemWeapon> tusksDiamond =
            register("tusksdiamond", p -> new MoCItemWeapon(ToolMaterial.DIAMOND, p), p -> p);

    // Armaduras
    public static final DeferredItem<MoCItemArmor> plateCroc =
            armor("reptileplate", MoCArmorMaterials.CROC, ArmorType.CHESTPLATE);
    public static final DeferredItem<MoCItemArmor> helmetCroc =
            armor("reptilehelmet", MoCArmorMaterials.CROC, ArmorType.HELMET);
    public static final DeferredItem<MoCItemArmor> legsCroc =
            armor("reptilelegs", MoCArmorMaterials.CROC, ArmorType.LEGGINGS);
    public static final DeferredItem<MoCItemArmor> bootsCroc =
            armor("reptileboots", MoCArmorMaterials.CROC, ArmorType.BOOTS);

    public static final DeferredItem<MoCItemArmor> chestFur =
            armor("furchest", MoCArmorMaterials.FUR, ArmorType.CHESTPLATE);
    public static final DeferredItem<MoCItemArmor> helmetFur =
            armor("furhelmet", MoCArmorMaterials.FUR, ArmorType.HELMET);
    public static final DeferredItem<MoCItemArmor> legsFur =
            armor("furlegs", MoCArmorMaterials.FUR, ArmorType.LEGGINGS);
    public static final DeferredItem<MoCItemArmor> bootsFur =
            armor("furboots", MoCArmorMaterials.FUR, ArmorType.BOOTS);

    public static final DeferredItem<MoCItemArmor> chestHide =
            armor("hidechest", MoCArmorMaterials.HIDE, ArmorType.CHESTPLATE);
    public static final DeferredItem<MoCItemArmor> helmetHide =
            armor("hidehelmet", MoCArmorMaterials.HIDE, ArmorType.HELMET);
    public static final DeferredItem<MoCItemArmor> legsHide =
            armor("hidelegs", MoCArmorMaterials.HIDE, ArmorType.LEGGINGS);
    public static final DeferredItem<MoCItemArmor> bootsHide =
            armor("hideboots", MoCArmorMaterials.HIDE, ArmorType.BOOTS);

    public static final DeferredItem<MoCItemArmor> scorpPlateDirt =
            armor("scorpplatedirt", MoCArmorMaterials.SCORP_DIRT, ArmorType.CHESTPLATE);
    public static final DeferredItem<MoCItemArmor> scorpHelmetDirt =
            armor("scorphelmetdirt", MoCArmorMaterials.SCORP_DIRT, ArmorType.HELMET);
    public static final DeferredItem<MoCItemArmor> scorpLegsDirt =
            armor("scorplegsdirt", MoCArmorMaterials.SCORP_DIRT, ArmorType.LEGGINGS);
    public static final DeferredItem<MoCItemArmor> scorpBootsDirt =
            armor("scorpbootsdirt", MoCArmorMaterials.SCORP_DIRT, ArmorType.BOOTS);

    public static final DeferredItem<MoCItemArmor> scorpPlateFrost =
            armor("scorpplatefrost", MoCArmorMaterials.SCORP_FROST, ArmorType.CHESTPLATE);
    public static final DeferredItem<MoCItemArmor> scorpHelmetFrost =
            armor("scorphelmetfrost", MoCArmorMaterials.SCORP_FROST, ArmorType.HELMET);
    public static final DeferredItem<MoCItemArmor> scorpLegsFrost =
            armor("scorplegsfrost", MoCArmorMaterials.SCORP_FROST, ArmorType.LEGGINGS);
    public static final DeferredItem<MoCItemArmor> scorpBootsFrost =
            armor("scorpbootsfrost", MoCArmorMaterials.SCORP_FROST, ArmorType.BOOTS);

    public static final DeferredItem<MoCItemArmor> scorpPlateCave =
            armor("scorpplatecave", MoCArmorMaterials.SCORP_CAVE, ArmorType.CHESTPLATE);
    public static final DeferredItem<MoCItemArmor> scorpHelmetCave =
            armor("scorphelmetcave", MoCArmorMaterials.SCORP_CAVE, ArmorType.HELMET);
    public static final DeferredItem<MoCItemArmor> scorpLegsCave =
            armor("scorplegscave", MoCArmorMaterials.SCORP_CAVE, ArmorType.LEGGINGS);
    public static final DeferredItem<MoCItemArmor> scorpBootsCave =
            armor("scorpbootscave", MoCArmorMaterials.SCORP_CAVE, ArmorType.BOOTS);

    public static final DeferredItem<MoCItemArmor> scorpPlateNether =
            armor("scorpplatenether", MoCArmorMaterials.SCORP_NETHER, ArmorType.CHESTPLATE);
    public static final DeferredItem<MoCItemArmor> scorpHelmetNether =
            armor("scorphelmetnether", MoCArmorMaterials.SCORP_NETHER, ArmorType.HELMET);
    public static final DeferredItem<MoCItemArmor> scorpLegsNether =
            armor("scorplegsnether", MoCArmorMaterials.SCORP_NETHER, ArmorType.LEGGINGS);
    public static final DeferredItem<MoCItemArmor> scorpBootsNether =
            armor("scorpbootsnether", MoCArmorMaterials.SCORP_NETHER, ArmorType.BOOTS);

    public static final DeferredItem<MoCItem> elephantHarness = simple("elephantharness");
    public static final DeferredItem<MoCItem> elephantChest = simple("elephantchest");
    public static final DeferredItem<MoCItem> elephantGarment = simple("elephantgarment");
    public static final DeferredItem<MoCItem> elephantHowdah = simple("elephanthowdah");
    public static final DeferredItem<MoCItem> mammothPlatform = simple("mammothplatform");
    public static final DeferredItem<MoCItem> scrollFreedom = simple("scrolloffreedom");
    public static final DeferredItem<MoCItem> scrollOfSale = simple("scrollofsale");
    public static final DeferredItem<MoCItem> scrollOfOwner = simple("scrollofowner");

    // Comida
    public static final DeferredItem<MoCItemFood> cookedTurkey = register("turkeycooked", MoCItemFood::new, food(8, 0.6F));
    public static final DeferredItem<MoCItemFood> crabraw = register("crabraw", MoCItemFood::new, rawMeat(2, 0.3F));
    public static final DeferredItem<MoCItemFood> crabcooked = register("crabcooked", MoCItemFood::new, food(6, 0.6F));
    public static final DeferredItem<MoCItemFood> omelet = register("omelet", MoCItemFood::new, food(4, 0.6F));
    public static final DeferredItem<MoCItemFood> ostrichraw = register("ostrichraw", MoCItemFood::new, rawMeat(2, 0.3F));
    public static final DeferredItem<MoCItemFood> ostrichcooked = register("ostrichcooked", MoCItemFood::new, food(6, 0.6F));
    public static final DeferredItem<MoCItemFood> ratBurger = register("ratburger", MoCItemFood::new, food(8, 0.6F));
    public static final DeferredItem<MoCItemFood> ratCooked = register("ratcooked", MoCItemFood::new, food(4, 0.6F));
    public static final DeferredItem<MoCItemFood> ratRaw = register("ratraw", MoCItemFood::new, rawMeat(2, 0.3F));
    public static final DeferredItem<MoCItemFood> rawTurkey = register("turkeyraw", MoCItemFood::new, rawMeat(3, 0.3F));
    public static final DeferredItem<MoCItemFood> turtleraw = register("turtleraw", MoCItemFood::new, food(2, 0.3F));
    public static final DeferredItem<MoCItemTurtleSoup> turtlesoup = register("turtlesoup", MoCItemTurtleSoup::new,
            p -> p.stacksTo(1).food(foodProperties(6, 0.6F)).usingConvertsTo(Items.BOWL));

    static {
        for (int i = 0; i < 16; i++) {
            DyeColor color = DyeColor.byId(i);
            // en 1.12 el gris claro se llamaba "silver"
            String name = color == DyeColor.LIGHT_GRAY ? "silver" : color.getName();
            int sheet = i;
            kittybed[i] = register("kittybed_" + name, p -> new MoCItemKittyBed(sheet, p), p -> p);
        }

        // Huevos generadores
        spawnEgg("bird", MoCEntityTypes.BIRD, 14020607, 14020607);
        spawnEgg("blackbear", MoCEntityTypes.BEAR, 10, 1);
        spawnEgg("boar", MoCEntityTypes.BOAR, 14772545, 9141102);
        spawnEgg("bunny", MoCEntityTypes.BUNNY, 12623485, 9141102);
        spawnEgg("crocodile", MoCEntityTypes.CROCODILE, 16711680, 65407);
        spawnEgg("duck", MoCEntityTypes.DUCK, 14021607, 15656192);
        spawnEgg("deer", MoCEntityTypes.DEER, 14021607, 33023);
        spawnEgg("elephant", MoCEntityTypes.ELEPHANT, 14772545, 23423);
        spawnEgg("ent", MoCEntityTypes.ENT, 12623485, 16711680);
        spawnEgg("fox", MoCEntityTypes.FOX, 14772545, 5253242);
        spawnEgg("goat", MoCEntityTypes.GOAT, 7434694, 6053069);
        spawnEgg("grizzlybear", MoCEntityTypes.GRIZZLY_BEAR, 14772545, 1);
        spawnEgg("kitty", MoCEntityTypes.KITTY, 12623485, 5253242);
        spawnEgg("komododragon", MoCEntityTypes.KOMODO_DRAGON, 16711680, 23423);
        spawnEgg("leoger", MoCEntityTypes.LEOGER, 14772545, 14772545);
        spawnEgg("leopard", MoCEntityTypes.LEOPARD, 13749760, 10);
        spawnEgg("liard", MoCEntityTypes.LIARD, 15313474, 13749760);
        spawnEgg("lion", MoCEntityTypes.LION, 15313474, 13749760);
        spawnEgg("liger", MoCEntityTypes.LIGER, 15313474, 12623485);
        spawnEgg("lither", MoCEntityTypes.LITHER, 15313474, 14772545);
        spawnEgg("mole", MoCEntityTypes.MOLE, 14020607, 16711680);
        spawnEgg("mouse", MoCEntityTypes.MOUSE, 14772545, 0);
        spawnEgg("ostrich", MoCEntityTypes.OSTRICH, 14020607, 9639167);
        spawnEgg("pandabear", MoCEntityTypes.PANDA_BEAR, 10, 9141102);
        spawnEgg("panthard", MoCEntityTypes.PANTHARD, 10, 13749760);
        spawnEgg("panther", MoCEntityTypes.PANTHER, 10, 205);
        spawnEgg("panthger", MoCEntityTypes.PANTHGER, 10, 14772545);
        spawnEgg("wildpolarbear", MoCEntityTypes.POLAR_BEAR, 14020607, 9141102);
        spawnEgg("raccoon", MoCEntityTypes.RACCOON, 14772545, 13749760);
        spawnEgg("snake", MoCEntityTypes.SNAKE, 14020607, 13749760);
        spawnEgg("tiger", MoCEntityTypes.TIGER, 14772545, 0);
        spawnEgg("turtle", MoCEntityTypes.TURTLE, 14772545, 9320590);
        spawnEgg("turkey", MoCEntityTypes.TURKEY, 14020607, 16711680);
        spawnEgg("wildhorse", MoCEntityTypes.WILDHORSE, 12623485, 15656192);
        spawnEgg("wyvern", MoCEntityTypes.WYVERN, 14772545, 65407);
        spawnEgg("caveogre", MoCEntityTypes.CAVE_OGRE, 16711680, 33023);
        spawnEgg("flamewraith", MoCEntityTypes.FLAME_WRAITH, 16711680, 12623485);
        spawnEgg("fireogre", MoCEntityTypes.FIRE_OGRE, 16711680, 9320595);
        spawnEgg("greenogre", MoCEntityTypes.GREEN_OGRE, 16711680, 65407);
        spawnEgg("biggolem", MoCEntityTypes.BIG_GOLEM, 16711680, 16622);
        spawnEgg("horsemob", MoCEntityTypes.HORSEMOB, 16711680, 9320590);
        spawnEgg("hellrat", MoCEntityTypes.HELLRAT, 16711680, 14772545);
        spawnEgg("manticore", MoCEntityTypes.MANTICORE, 16711680, 0);
        spawnEgg("minigolem", MoCEntityTypes.MINI_GOLEM, 16711680, 13749760);
        spawnEgg("rat", MoCEntityTypes.RAT, 16711680, 9141102);
        spawnEgg("silverskeleton", MoCEntityTypes.SILVER_SKELETON, 16711680, 33023);
        spawnEgg("scorpion", MoCEntityTypes.SCORPION, 16711680, 6053069);
        spawnEgg("werewolf", MoCEntityTypes.WEREWOLF, 16711680, 7434694);
        spawnEgg("wraith", MoCEntityTypes.WRAITH, 16711680, 0);
        spawnEgg("wwolf", MoCEntityTypes.WWOLF, 16711680, 13749760);
        spawnEgg("anchovy", MoCEntityTypes.ANCHOVY, 5665535, 205);
        spawnEgg("angelfish", MoCEntityTypes.ANGELFISH, 5665535, 7434694);
        spawnEgg("angler", MoCEntityTypes.ANGLER, 5665535, 10);
        spawnEgg("bass", MoCEntityTypes.BASS, 33023, 2372490);
        spawnEgg("clownfish", MoCEntityTypes.CLOWNFISH, 5665535, 14772545);
        spawnEgg("cod", MoCEntityTypes.COD, 33023, 16622);
        spawnEgg("dolphin", MoCEntityTypes.DOLPHIN, 33023, 15631086);
        spawnEgg("fishy", MoCEntityTypes.FISHY, 5665535, 65407);
        spawnEgg("goldfish", MoCEntityTypes.GOLDFISH, 5665535, 15656192);
        spawnEgg("hippotang", MoCEntityTypes.HIPPOTANG, 5665535, 2037680);
        spawnEgg("jellyfish", MoCEntityTypes.JELLYFISH, 33023, 14772545);
        spawnEgg("manderin", MoCEntityTypes.MANDERIN, 5665535, 12623485);
        spawnEgg("piranha", MoCEntityTypes.PIRANHA, 33023, 16711680);
        spawnEgg("salmon", MoCEntityTypes.SALMON, 33023, 12623485);
        spawnEgg("mantaray", MoCEntityTypes.MANTARAY, 33023, 9141102);
        spawnEgg("shark", MoCEntityTypes.SHARK, 33023, 9013643);
        spawnEgg("stingray", MoCEntityTypes.STINGRAY, 33023, 6053069);
        spawnEgg("ant", MoCEntityTypes.ANT, 65407, 12623485);
        spawnEgg("bee", MoCEntityTypes.BEE, 65407, 15656192);
        spawnEgg("butterfly", MoCEntityTypes.BUTTERFLY, 65407, 7434694);
        spawnEgg("crab", MoCEntityTypes.CRAB, 65407, 13749760);
        spawnEgg("cricket", MoCEntityTypes.CRICKET, 65407, 16622);
        spawnEgg("dragonfly", MoCEntityTypes.DRAGONFLY, 65407, 14020607);
        spawnEgg("firefly", MoCEntityTypes.FIREFLY, 65407, 9320590);
        spawnEgg("fly", MoCEntityTypes.FLY, 65407, 1);
        spawnEgg("maggot", MoCEntityTypes.MAGGOT, 65407, 9141102);
        spawnEgg("snail", MoCEntityTypes.SNAIL, 65407, 14772545);
        spawnEgg("roach", MoCEntityTypes.ROACH, 65407, 13749760);
    }

    private static <T extends Item> DeferredItem<T> register(String name, Function<Item.Properties, T> factory,
            UnaryOperator<Item.Properties> properties) {
        return ITEMS.registerItem(name, factory, properties);
    }

    private static DeferredItem<MoCItem> simple(String name) {
        return register(name, MoCItem::new, p -> p);
    }

    private static DeferredItem<MoCItemSword> sword(String name, ToolMaterial material, int damageType) {
        return register(name, p -> new MoCItemSword(material, damageType, false, p), p -> p);
    }

    private static DeferredItem<MoCItemArmor> armor(String name, ArmorMaterial material, ArmorType type) {
        return register(name, MoCItemArmor::new, p -> p.humanoidArmor(material, type));
    }

    private static UnaryOperator<Item.Properties> food(int nutrition, float saturation) {
        return p -> p.food(foodProperties(nutrition, saturation));
    }

    /** Carne cruda: 80 % de probabilidad de hambre, como en el original. */
    private static UnaryOperator<Item.Properties> rawMeat(int nutrition, float saturation) {
        Consumable consumable = Consumables.defaultFood()
                .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.HUNGER, 30, 0), 0.8F))
                .build();
        return p -> p.food(foodProperties(nutrition, saturation), consumable);
    }

    private static FoodProperties foodProperties(int nutrition, float saturation) {
        return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build();
    }

    private static <T extends Mob> DeferredItem<SpawnEggItem> spawnEgg(String entity,
            DeferredHolder<EntityType<?>, EntityType<T>> type, int primaryColor, int secondaryColor) {
        DeferredItem<SpawnEggItem> egg =
                ITEMS.registerItem(entity + "_spawn_egg", SpawnEggItem::new, p -> p.spawnEgg(type.get()));
        SPAWN_EGGS.add(egg);
        SPAWN_EGG_INFO.put(egg, new SpawnEggInfo(type, primaryColor, secondaryColor));
        return egg;
    }
}
