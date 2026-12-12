package velrondevs.mocreaturesrevived.registry;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.common.SimpleTier;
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
import java.util.List;
import java.util.function.Function;

public class MoCItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MoCreaturesRevived.MOD_ID);

    /** Huevos generadores, en orden de registro (van a la pestaña vanilla de huevos). */
    public static final List<DeferredItem<DeferredSpawnEggItem>> SPAWN_EGGS = new ArrayList<>();

    private static final Tier SILVER = new SimpleTier(BlockTags.INCORRECT_FOR_WOODEN_TOOL, 250, 6.0F, 4.0F, 15,
            () -> Ingredient.EMPTY);

    public static final DeferredItem<DeferredSpawnEggItem> eggVendorSpawnEgg =
            spawnEgg("eggvendor", MoCEntityTypes.EGG_VENDOR, 3046706, 12422002);

    public static final DeferredItem<MoCItemRecord> recordshuffle = register("recordshuffle", MoCItemRecord::new, props().stacksTo(1));
    public static final DeferredItem<MoCItemHorseSaddle> horsesaddle = register("horsesaddle", MoCItemHorseSaddle::new, props().stacksTo(32));

    public static final DeferredItem<MoCItem> sharkteeth = simple("sharkteeth");
    public static final DeferredItem<MoCItemHayStack> haystack = register("haystack", MoCItemHayStack::new, props().stacksTo(16));
    public static final DeferredItem<MoCItemSugarLump> sugarlump =
            register("sugarlump", MoCItemSugarLump::new, props().stacksTo(32).food(food(3, 0.6F)));
    public static final DeferredItem<MoCItemEgg> mocegg = register("mocegg", MoCItemEgg::new, props().stacksTo(16));
    public static final DeferredItem<MoCItem> bigcatclaw = simple("bigcatclaw");
    public static final DeferredItem<MoCItemWhip> whip = register("whip", MoCItemWhip::new, props().durability(24));
    public static final DeferredItem<ItemStaffPortal> staffPortal = register("staffportal", ItemStaffPortal::new, props().durability(3));
    public static final DeferredItem<ItemStaffTeleport> staffTeleport = register("staffteleport", ItemStaffTeleport::new, props().durability(128));

    public static final DeferredItem<MoCItem> medallion = simple("medallion");
    /** Camas de gato por color, en el orden de los colores de lana de 1.12. */
    @SuppressWarnings("unchecked")
    public static final DeferredItem<MoCItemKittyBed>[] kittybed = new DeferredItem[16];
    public static final DeferredItem<MoCItemLitterBox> litterbox = register("kittylitter", MoCItemLitterBox::new, props().stacksTo(16));
    public static final DeferredItem<MoCItem> woolball = simple("woolball");

    public static final DeferredItem<MoCItem> petfood = simple("petfood");
    public static final DeferredItem<ItemBuilderHammer> builderHammer = register("builderhammer", ItemBuilderHammer::new, props().durability(2048));

    public static final DeferredItem<MoCItem> hideCroc = simple("reptilehide");
    public static final DeferredItem<MoCItem> fur = simple("fur");

    public static final DeferredItem<MoCItem> essencedarkness = simple("essencedarkness");
    public static final DeferredItem<MoCItem> essencefire = simple("essencefire");
    public static final DeferredItem<MoCItem> essenceundead = simple("essenceundead");
    public static final DeferredItem<MoCItem> essencelight = simple("essencelight");

    public static final DeferredItem<MoCItemHorseAmulet> amuletbone = register("amuletbone", MoCItemHorseAmulet::new, props().stacksTo(1));
    public static final DeferredItem<MoCItemHorseAmulet> amuletbonefull = register("amuletbonefull", MoCItemHorseAmulet::new, props().stacksTo(1));
    public static final DeferredItem<MoCItemHorseAmulet> amuletghost = register("amuletghost", MoCItemHorseAmulet::new, props().stacksTo(1));
    public static final DeferredItem<MoCItemHorseAmulet> amuletghostfull = register("amuletghostfull", MoCItemHorseAmulet::new, props().stacksTo(1));
    public static final DeferredItem<MoCItemHorseAmulet> amuletfairy = register("amuletfairy", MoCItemHorseAmulet::new, props().stacksTo(1));
    public static final DeferredItem<MoCItemHorseAmulet> amuletfairyfull = register("amuletfairyfull", MoCItemHorseAmulet::new, props().stacksTo(1));
    public static final DeferredItem<MoCItemHorseAmulet> amuletpegasus = register("amuletpegasus", MoCItemHorseAmulet::new, props().stacksTo(1));
    public static final DeferredItem<MoCItemHorseAmulet> amuletpegasusfull = register("amuletpegasusfull", MoCItemHorseAmulet::new, props().stacksTo(1));
    public static final DeferredItem<MoCItemPetAmulet> fishnet = register("fishnet", MoCItemPetAmulet::new, props().stacksTo(1));
    public static final DeferredItem<MoCItemPetAmulet> fishnetfull = register("fishnetfull", MoCItemPetAmulet::new, props().stacksTo(1));
    public static final DeferredItem<MoCItemPetAmulet> petamulet = register("petamulet", p -> new MoCItemPetAmulet(1, p), props().stacksTo(1));
    public static final DeferredItem<MoCItemPetAmulet> petamuletfull = register("petamuletfull", p -> new MoCItemPetAmulet(1, p), props().stacksTo(1));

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
    public static final DeferredItem<MoCItemSword> nunchaku = sword("nunchaku", Tiers.IRON, 0);
    public static final DeferredItem<MoCItemSword> sai = sword("sai", Tiers.IRON, 0);
    public static final DeferredItem<MoCItemSword> bo = sword("bo", Tiers.IRON, 0);
    public static final DeferredItem<MoCItemSword> katana = sword("katana", Tiers.IRON, 0);
    public static final DeferredItem<MoCItemSword> sharksword = sword("sharksword", Tiers.IRON, 0);
    public static final DeferredItem<MoCItemSword> silversword = sword("silversword", SILVER, 0);

    public static final DeferredItem<MoCItemSword> scorpSwordCave = sword("scorpswordcave", Tiers.IRON, 4);
    public static final DeferredItem<MoCItemSword> scorpSwordFrost = sword("scorpswordfrost", Tiers.IRON, 2);
    public static final DeferredItem<MoCItemSword> scorpSwordNether = sword("scorpswordnether", Tiers.IRON, 3);
    public static final DeferredItem<MoCItemSword> scorpSwordDirt = sword("scorpsworddirt", Tiers.IRON, 1);
    public static final DeferredItem<MoCItemWeapon> scorpStingCave =
            register("scorpstingcave", p -> new MoCItemWeapon(Tiers.GOLD, 4, true, p), props());
    public static final DeferredItem<MoCItemWeapon> scorpStingFrost =
            register("scorpstingfrost", p -> new MoCItemWeapon(Tiers.GOLD, 2, true, p), props());
    public static final DeferredItem<MoCItemWeapon> scorpStingNether =
            register("scorpstingnether", p -> new MoCItemWeapon(Tiers.GOLD, 3, true, p), props());
    public static final DeferredItem<MoCItemWeapon> scorpStingDirt =
            register("scorpstingdirt", p -> new MoCItemWeapon(Tiers.GOLD, 1, true, p), props());

    public static final DeferredItem<MoCItemWeapon> tusksWood =
            register("tuskswood", p -> new MoCItemWeapon(Tiers.WOOD, p), props());
    public static final DeferredItem<MoCItemWeapon> tusksIron =
            register("tusksiron", p -> new MoCItemWeapon(Tiers.IRON, p), props());
    public static final DeferredItem<MoCItemWeapon> tusksDiamond =
            register("tusksdiamond", p -> new MoCItemWeapon(Tiers.DIAMOND, p), props());

    // Armaduras
    public static final DeferredItem<MoCItemArmor> plateCroc =
            armor("reptileplate", MoCArmorMaterials.SCORP, ArmorItem.Type.CHESTPLATE, "croc");
    public static final DeferredItem<MoCItemArmor> helmetCroc =
            armor("reptilehelmet", MoCArmorMaterials.SCORP, ArmorItem.Type.HELMET, "croc");
    public static final DeferredItem<MoCItemArmor> legsCroc =
            armor("reptilelegs", MoCArmorMaterials.SCORP, ArmorItem.Type.LEGGINGS, "croc");
    public static final DeferredItem<MoCItemArmor> bootsCroc =
            armor("reptileboots", MoCArmorMaterials.SCORP, ArmorItem.Type.BOOTS, "croc");

    public static final DeferredItem<MoCItemArmor> chestFur =
            armor("furchest", MoCArmorMaterials.FUR, ArmorItem.Type.CHESTPLATE, "fur");
    public static final DeferredItem<MoCItemArmor> helmetFur =
            armor("furhelmet", MoCArmorMaterials.FUR, ArmorItem.Type.HELMET, "fur");
    public static final DeferredItem<MoCItemArmor> legsFur =
            armor("furlegs", MoCArmorMaterials.FUR, ArmorItem.Type.LEGGINGS, "fur");
    public static final DeferredItem<MoCItemArmor> bootsFur =
            armor("furboots", MoCArmorMaterials.FUR, ArmorItem.Type.BOOTS, "fur");

    public static final DeferredItem<MoCItemArmor> chestHide =
            armor("hidechest", MoCArmorMaterials.HIDE, ArmorItem.Type.CHESTPLATE, "hide");
    public static final DeferredItem<MoCItemArmor> helmetHide =
            armor("hidehelmet", MoCArmorMaterials.HIDE, ArmorItem.Type.HELMET, "hide");
    public static final DeferredItem<MoCItemArmor> legsHide =
            armor("hidelegs", MoCArmorMaterials.HIDE, ArmorItem.Type.LEGGINGS, "hide");
    public static final DeferredItem<MoCItemArmor> bootsHide =
            armor("hideboots", MoCArmorMaterials.HIDE, ArmorItem.Type.BOOTS, "hide");

    public static final DeferredItem<MoCItemArmor> scorpPlateDirt =
            armor("scorpplatedirt", MoCArmorMaterials.SCORP, ArmorItem.Type.CHESTPLATE, "scorpd");
    public static final DeferredItem<MoCItemArmor> scorpHelmetDirt =
            armor("scorphelmetdirt", MoCArmorMaterials.SCORP, ArmorItem.Type.HELMET, "scorpd");
    public static final DeferredItem<MoCItemArmor> scorpLegsDirt =
            armor("scorplegsdirt", MoCArmorMaterials.SCORP, ArmorItem.Type.LEGGINGS, "scorpd");
    public static final DeferredItem<MoCItemArmor> scorpBootsDirt =
            armor("scorpbootsdirt", MoCArmorMaterials.SCORP, ArmorItem.Type.BOOTS, "scorpd");

    public static final DeferredItem<MoCItemArmor> scorpPlateFrost =
            armor("scorpplatefrost", MoCArmorMaterials.SCORP, ArmorItem.Type.CHESTPLATE, "scorpf");
    public static final DeferredItem<MoCItemArmor> scorpHelmetFrost =
            armor("scorphelmetfrost", MoCArmorMaterials.SCORP, ArmorItem.Type.HELMET, "scorpf");
    public static final DeferredItem<MoCItemArmor> scorpLegsFrost =
            armor("scorplegsfrost", MoCArmorMaterials.SCORP, ArmorItem.Type.LEGGINGS, "scorpf");
    public static final DeferredItem<MoCItemArmor> scorpBootsFrost =
            armor("scorpbootsfrost", MoCArmorMaterials.SCORP, ArmorItem.Type.BOOTS, "scorpf");

    public static final DeferredItem<MoCItemArmor> scorpPlateCave =
            armor("scorpplatecave", MoCArmorMaterials.SCORP, ArmorItem.Type.CHESTPLATE, "scorpc");
    public static final DeferredItem<MoCItemArmor> scorpHelmetCave =
            armor("scorphelmetcave", MoCArmorMaterials.SCORP, ArmorItem.Type.HELMET, "scorpc");
    public static final DeferredItem<MoCItemArmor> scorpLegsCave =
            armor("scorplegscave", MoCArmorMaterials.SCORP, ArmorItem.Type.LEGGINGS, "scorpc");
    public static final DeferredItem<MoCItemArmor> scorpBootsCave =
            armor("scorpbootscave", MoCArmorMaterials.SCORP, ArmorItem.Type.BOOTS, "scorpc");

    public static final DeferredItem<MoCItemArmor> scorpPlateNether =
            armor("scorpplatenether", MoCArmorMaterials.SCORP, ArmorItem.Type.CHESTPLATE, "scorpn");
    public static final DeferredItem<MoCItemArmor> scorpHelmetNether =
            armor("scorphelmetnether", MoCArmorMaterials.SCORP, ArmorItem.Type.HELMET, "scorpn");
    public static final DeferredItem<MoCItemArmor> scorpLegsNether =
            armor("scorplegsnether", MoCArmorMaterials.SCORP, ArmorItem.Type.LEGGINGS, "scorpn");
    public static final DeferredItem<MoCItemArmor> scorpBootsNether =
            armor("scorpbootsnether", MoCArmorMaterials.SCORP, ArmorItem.Type.BOOTS, "scorpn");

    public static final DeferredItem<MoCItem> elephantHarness = simple("elephantharness");
    public static final DeferredItem<MoCItem> elephantChest = simple("elephantchest");
    public static final DeferredItem<MoCItem> elephantGarment = simple("elephantgarment");
    public static final DeferredItem<MoCItem> elephantHowdah = simple("elephanthowdah");
    public static final DeferredItem<MoCItem> mammothPlatform = simple("mammothplatform");
    public static final DeferredItem<MoCItem> scrollFreedom = simple("scrolloffreedom");
    public static final DeferredItem<MoCItem> scrollOfSale = simple("scrollofsale");
    public static final DeferredItem<MoCItem> scrollOfOwner = simple("scrollofowner");

    // Comida
    public static final DeferredItem<MoCItemFood> cookedTurkey = register("turkeycooked", MoCItemFood::new, props().food(food(8, 0.6F)));
    public static final DeferredItem<MoCItemFood> crabraw = register("crabraw", MoCItemFood::new, props().food(rawMeat(2, 0.3F)));
    public static final DeferredItem<MoCItemFood> crabcooked = register("crabcooked", MoCItemFood::new, props().food(food(6, 0.6F)));
    public static final DeferredItem<MoCItemFood> omelet = register("omelet", MoCItemFood::new, props().food(food(4, 0.6F)));
    public static final DeferredItem<MoCItemFood> ostrichraw = register("ostrichraw", MoCItemFood::new, props().food(rawMeat(2, 0.3F)));
    public static final DeferredItem<MoCItemFood> ostrichcooked = register("ostrichcooked", MoCItemFood::new, props().food(food(6, 0.6F)));
    public static final DeferredItem<MoCItemFood> ratBurger = register("ratburger", MoCItemFood::new, props().food(food(8, 0.6F)));
    public static final DeferredItem<MoCItemFood> ratCooked = register("ratcooked", MoCItemFood::new, props().food(food(4, 0.6F)));
    public static final DeferredItem<MoCItemFood> ratRaw = register("ratraw", MoCItemFood::new, props().food(rawMeat(2, 0.3F)));
    public static final DeferredItem<MoCItemFood> rawTurkey = register("turkeyraw", MoCItemFood::new, props().food(rawMeat(3, 0.3F)));
    public static final DeferredItem<MoCItemFood> turtleraw = register("turtleraw", MoCItemFood::new, props().food(food(2, 0.3F)));
    public static final DeferredItem<MoCItemTurtleSoup> turtlesoup = register("turtlesoup", MoCItemTurtleSoup::new,
            props().stacksTo(1).food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F)
                    .usingConvertsTo(Items.BOWL).build()));

    static {
        for (int i = 0; i < 16; i++) {
            DyeColor color = DyeColor.byId(i);
            // en 1.12 el gris claro se llamaba "silver"
            String name = color == DyeColor.LIGHT_GRAY ? "silver" : color.getName();
            int sheet = i;
            kittybed[i] = register("kittybed_" + name, p -> new MoCItemKittyBed(sheet, p), props());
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

    private static Item.Properties props() {
        return new Item.Properties();
    }

    private static <T extends Item> DeferredItem<T> register(String name, Function<Item.Properties, T> factory, Item.Properties properties) {
        return ITEMS.register(name, () -> factory.apply(properties));
    }

    private static DeferredItem<MoCItem> simple(String name) {
        return register(name, MoCItem::new, props());
    }

    private static DeferredItem<MoCItemSword> sword(String name, Tier tier, int damageType) {
        return register(name, p -> new MoCItemSword(tier, damageType, false, p), props());
    }

    private static DeferredItem<MoCItemArmor> armor(String name, DeferredHolder<ArmorMaterial, ArmorMaterial> material,
            ArmorItem.Type type, String textureName) {
        return register(name, p -> new MoCItemArmor(material, type, textureName, p),
                props().durability(type.getDurability(MoCArmorMaterials.DURABILITY_FACTOR)));
    }

    private static FoodProperties food(int nutrition, float saturation) {
        return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build();
    }

    private static FoodProperties rawMeat(int nutrition, float saturation) {
        return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation)
                .effect(() -> new MobEffectInstance(MobEffects.HUNGER, 30, 0), 0.8F).build();
    }

    private static <T extends Mob> DeferredItem<DeferredSpawnEggItem> spawnEgg(String entity,
            DeferredHolder<EntityType<?>, EntityType<T>> type, int primaryColor, int secondaryColor) {
        DeferredItem<DeferredSpawnEggItem> egg = ITEMS.register(entity + "_spawn_egg",
                () -> new DeferredSpawnEggItem(type, primaryColor, secondaryColor, props()));
        SPAWN_EGGS.add(egg);
        return egg;
    }
}
