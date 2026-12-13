package velrondevs.mocreaturesrevived.datagen.providers;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.data.LanguageProvider;
import velrondevs.custommobspawner.configuration.CMSConfiguration;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.config.MoCConfig;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Idiomas en_us, ru_ru, es_es, es_mx y es_ar (las claves del original más las nuevas del port).
 * Inglés y ruso van en cada llamada; el español sale de {@link MoCSpanishTexts} y el datagen falla si
 * le falta o le sobra alguna clave.
 */
public class MoCLangProvider extends LanguageProvider {

    private static final String ID = MoCreaturesRevived.MOD_ID;

    private final boolean russian;
    /** Solo en los locales es_*. */
    private final MoCSpanishTexts spanish;
    private final List<String> missing = new ArrayList<>();
    private final Set<String> added = new HashSet<>();

    public MoCLangProvider(PackOutput output, String locale) {
        super(output, ID, locale);
        this.russian = locale.equals("ru_ru");
        this.spanish = locale.startsWith("es_") ? new MoCSpanishTexts(locale) : null;
    }

    @Override
    protected void addTranslations() {
        both("itemGroup." + ID, "Mo'Creatures", "MoCreatures");
        blocks();
        items();
        eggs();
        entities();
        interfaceTexts();
        commands();
        jei();
        if (!this.russian) {
            // en ruso las pantallas de config caen al inglés
            config();
        }
        checkSpanish();
    }

    private void both(String key, String english, String russianText) {
        if (!this.added.add(key)) {
            return;
        }
        if (this.spanish == null) {
            add(key, this.russian ? russianText : english);
            return;
        }
        String text = this.spanish.texts().get(key);
        if (text == null) {
            this.missing.add(key);
        } else {
            add(key, text);
        }
    }

    /** Opciones y secciones de config: en español van por el último tramo de la clave. */
    private void configOption(String key, String leaf) {
        if (this.spanish == null) {
            both(key, humanize(leaf), "");
        } else if (this.added.add(key)) {
            String text = this.spanish.configName(leaf);
            if (text == null) {
                this.missing.add(key);
            } else {
                add(key, text);
            }
        }
    }

    private void checkSpanish() {
        if (this.spanish == null) {
            return;
        }
        List<String> unused = this.spanish.texts().keySet().stream().filter(key -> !this.added.contains(key)).toList();
        if (!this.missing.isEmpty() || !unused.isEmpty()) {
            throw new IllegalStateException("MoCSpanishTexts: faltan " + this.missing + "; sobran " + unused);
        }
    }

    private void block(String name, String english, String russianText) {
        both("block." + ID + "." + name, english, russianText);
    }

    private void item(String name, String english, String russianText) {
        both("item." + ID + "." + name, english, russianText);
    }

    private void blocks() {
        block("mocgrass_wyvern_lair", "WyvernLair Grass", "Трава логова виверны");
        block("mocgrass_ogre_lair", "OgreLair Grass", "Трава логова огра");
        block("mocstone_wyvern_lair", "WyvernLair Stone", "Камень логова виверны");
        block("mocstone_ogre_lair", "OgreLair Stone", "Камень логова огра");
        block("mocdirt_wyvern_lair", "WyvernLair Dirt", "Земля логова виверны");
        block("mocdirt_ogre_lair", "OgreLair Dirt", "Земля логова огра");
        block("mocleaf_wyvern_lair", "WyvernLair Leaves", "Листва логова виверны");
        block("mocleaf_ogre_lair", "OgreLair Leaves", "Листва логова огра");
        block("moclog_wyvern_lair", "WyvernLair Log", "Древесина логова виверны");
        block("moclog_ogre_lair", "OgreLair Log", "Древесина логова огра");
        block("moctallgrass_wyvern_lair", "WyvernLair Tall Grass", "Высокая трава логова виверны");
        block("moctallgrass_ogre_lair", "OgreLair Tall Grass", "Высокая трава логова огра");
        block("mocplank_wyvern_lair", "WyvernLair Wood Plank", "Доски логова виверны");
        block("mocplank_ogre_lair", "OgreLair Wood Plank", "Доски логова огра");
    }

    private void items() {
        item("amuletbone", "Bone Amulet", "Костный амулет");
        item("amuletbonefull", "Bone Amulet", "Костный амулет");
        item("amuletfairy", "Fairy Amulet", "Волшебный амулет");
        item("amuletfairyfull", "Fairy Amulet", "Волшебный амулет");
        item("amuletghost", "Ghost Amulet", "Призрачный амулет");
        item("amuletghostfull", "Ghost Amulet", "Призрачный амулет");
        item("amuletpegasus", "Sky Amulet", "Небесный амулет");
        item("amuletpegasusfull", "Sky Amulet", "Небесный амулет");
        item("bigcatclaw", "BigCat Claw", "Коготь льва");
        item("bo", "Bo", "Бо");
        item("builderhammer", "Builder Hammer", "Молот строителя");
        item("chitin", "Chitin", "Хитин");
        item("chitinblack", "Chitin Black", "Чёрный хитин");
        item("chitinfrost", "Chitin Frost", "Морозный хитин");
        item("chitinnether", "Chitin Nether", "Хитин Нижнего мира");
        item("crabraw", "Raw Crab", "Сырой краб");
        item("crabcooked", "Cooked Crab", "Приготовленный краб");
        item("elephantchest", "Elephant Chest", "Сундук слона");
        item("elephantgarment", "Elephant Garment", "Одеяние слона");
        item("elephantharness", "Elephant Harness", "Упряжь слона");
        item("elephanthowdah", "Elephant Howdah", "Паланкин слона");
        item("mammothplatform", "Mammoth Platform", "Платформа для мамонта");
        item("essencedarkness", "Essence of Darkness", "Эссенция тьмы");
        item("essencefire", "Essence of Fire", "Эссенция огня");
        item("essencelight", "Essence of Light", "Эссенция света");
        item("essenceundead", "Essence of Undead", "Эссенция нежити");
        item("fishnet", "Fish Net", "Рыболовная сеть");
        item("fishnetfull", "Fish Net", "Рыболовная сеть");
        item("fur", "Fur", "Мех");
        item("furboots", "Fur Boots", "Меховые ботинки");
        item("furhelmet", "Fur Helmet", "Меховой шлем");
        item("furlegs", "Fur Legs", "Меховые поножи");
        item("furchest", "Fur Chest", "Меховая кираса");
        item("haystack", "Hay Stack", "Стог сена");
        item("heartdarkness", "Heart of Darkness", "Сердце тьмы");
        item("heartfire", "Heart of Fire", "Сердце огня");
        item("heartundead", "Heart of Undead", "Сердце нежити");
        item("hide", "Hide", "Шкура");
        item("hideboots", "Hide Boots", "Ботинки из шкуры");
        item("hidehelmet", "Hide Helmet", "Шлем из шкуры");
        item("hidelegs", "Hide Legs", "Поножи из шкуры");
        item("hidechest", "Hide Chest", "Кираса из шкуры");
        item("horsearmorcrystal", "Crystal Mount Armor", "Кристальная горная броня");
        item("horsesaddle", "Crafted Saddle", "Сделанное седло");
        item("katana", "Katana", "Катана");
        kittyBed("white", "White", "Белая");
        kittyBed("orange", "Orange", "Оранжевая");
        kittyBed("magenta", "Magenta", "Пурпурная");
        kittyBed("light_blue", "Light Blue", "Голубая");
        kittyBed("yellow", "Yellow", "Жёлтая");
        kittyBed("lime", "Lime", "Лаймовая");
        kittyBed("pink", "Pink", "Розовая");
        kittyBed("gray", "Gray", "Серая");
        kittyBed("silver", "Silver", "Светло-серая");
        kittyBed("cyan", "Cyan", "Бирюзовая");
        kittyBed("purple", "Purple", "Фиолетовая");
        kittyBed("blue", "Blue", "Синяя");
        kittyBed("brown", "Brown", "Коричневая");
        kittyBed("green", "Green", "Зелёная");
        kittyBed("red", "Red", "Красная");
        kittyBed("black", "Black", "Чёрная");
        item("kittylitter", "Litter Box", "Кошачий туалет");
        item("medallion", "Medallion", "Медальон");
        item("mocegg", "Spoiled Egg", "Испорченное яйцо");
        item("nunchaku", "Nunchaku", "Нунчаки");
        item("omelet", "Omelet", "Омлет");
        item("ostrichcooked", "Cooked Ostrich", "Приготовленный страус");
        item("ostrichraw", "Raw Ostrich", "Сырой страус");
        item("petamulet", "Pet Amulet", "Амулет питомца");
        item("petamuletfull", "Pet Amulet", "Амулет питомца");
        item("petfood", "Pet Food", "Еда питомца");
        item("ratburger", "Rat Burger", "Крысбургер");
        item("ratcooked", "Cooked Rat", "Приготовленная крыса");
        item("ratraw", "Raw Rat", "Сырая крыса");
        item("recordshuffle", "Zebra Record", "Пластинка зебры");
        both("jukebox_song." + ID + ".shuffling", "Shuffling", "Шарканье");
        item("reptileboots", "Reptile Boots", "Ботинки из кожи рептилии");
        item("reptilehelmet", "Reptile Helmet", "Шлем из кожи рептилии");
        item("reptilehide", "Reptile Hide", "Кожа рептилии");
        item("reptilelegs", "Reptile Legs", "Поножи из кожи рептилии");
        item("reptileplate", "Reptile Plate", "Кираса из кожи рептилии");
        item("sai", "Sai", "Сай");
        scorpion("dirt", "Dirt", "земляного скорпиона");
        scorpion("cave", "Cave", "пещерного скорпиона");
        scorpion("frost", "Frost", "морозного скорпиона");
        scorpion("nether", "Nether", "скорпиона Нижнего мира");
        item("scrolloffreedom", "Scroll of Freedom", "Свиток свободы");
        item("scrollofowner", "Scroll of Reset Owner", "Свиток сброса владельца");
        item("scrollofsale", "Scroll of Sale", "Свиток продажи");
        item("sharksword", "Shark Sword", "Акулий меч");
        item("sharkteeth", "Shark Teeth", "Акулий зуб");
        item("staffportal", "Wyvern Portal Staff", "Посох портала виверны");
        item("staffteleport", "Staff Teleport", "Посох телепортации");
        item("sugarlump", "Sugar Lump", "Кубик сахара");
        item("silversword", "Silver Sword", "Серебряный меч");
        item("turkeycooked", "Cooked Turkey", "Приготовленный индюк");
        item("turkeyraw", "Raw Turkey", "Сырой индюк");
        item("turtleraw", "Raw Turtle", "Сырая черепаха");
        item("turtlesoup", "Turtle Soup", "Суп из черепахи");
        item("tusksdiamond", "Diamond Tusks", "Алмазные бивни");
        item("tusksiron", "Iron Tusks", "Железные бивни");
        item("tuskswood", "Wood Tusks", "Деревянные бивни");
        item("unicornhorn", "Unicorn Horn", "Рог единорога");
        item("whip", "Whip", "Кнут");
        item("woolball", "Wool Ball", "Клубок шерсти");
    }

    private void kittyBed(String color, String english, String russianColor) {
        item("kittybed_" + color, english + " Kitty Bed", russianColor + " кошачья кровать");
    }

    private void scorpion(String kind, String english, String russianKind) {
        item("scorpboots" + kind, english + " Scorpion Boots", "Ботинки " + russianKind);
        item("scorphelmet" + kind, english + " Scorpion Helmet", "Шлем " + russianKind);
        item("scorplegs" + kind, english + " Scorpion Legs", "Поножи " + russianKind);
        item("scorpplate" + kind, english + " Scorpion Plate Chest", "Кираса " + russianKind);
        item("scorpsting" + kind, english + " Scorpion Sting", "Жало " + russianKind);
        item("scorpsword" + kind, english + " Scorpion Sword", "Меч " + russianKind);
    }

    private void egg(int type, String english, String russianText) {
        item("mocegg." + type, english, russianText);
    }

    private void eggs() {
        egg(0, "Blue Fish Egg", "Синяя рыбья икра");
        egg(1, "Regal Blue Fish Egg", "Оранжевая рыбья икра");
        egg(2, "Orange White Stripe Fish Egg", "Бирюзовая рыбья икра");
        egg(3, "Light Blue Fish Egg", "Лаймовая рыбья икра");
        egg(4, "Green Yellow Fish Egg", "Зелёная рыбья икра");
        egg(5, "Green Fish Egg", "Фиолетовая рыбья икра");
        egg(6, "Purple Fish Egg", "Жёлтая рыбья икра");
        egg(7, "Yellow Fish Egg", "Полосатая рыбья икра");
        egg(8, "Orange Blue Stripe Fish Egg", "Желтоватая рыбья икра");
        egg(9, "Black White Fish Egg", "Чёрная рыбья икра");
        egg(10, "Red Fish Egg", "Красная рыбья икра");
        egg(11, "Shark Egg", "Яйцо акулы");
        egg(21, "Dark Snake Egg", "Тёмное змеиное яйцо");
        egg(22, "Spotted Snake Egg", "Пятнистое змеиное яйцо");
        egg(23, "Orange Snake Egg", "Оранжевое змеиное яйцо");
        egg(24, "Green Snake Egg", "Зелёное змеиное яйцо");
        egg(25, "Coral Snake Egg", "Коралловое змеиное яйцо");
        egg(26, "Cobra Snake Egg", "Яйцо кобры");
        egg(27, "Rattle Snake Egg", "Яйцо гремучей змеи");
        egg(28, "Python Snake Egg", "Яйцо питона");
        egg(30, "Ostrich Egg", "Яйцо страуса");
        egg(31, "Ostrich Egg", "Яйцо страуса");
        egg(33, "Komodo Egg", "Яйцо комодского варана");
        egg(41, "Dirt Scorpion Egg", "Яйцо земляного скорпиона");
        egg(42, "Cave Scorpion Egg", "Яйцо пещерного скорпиона");
        egg(43, "Nether Scorpion Egg", "Яйцо скорпиона Нижнего мира");
        egg(44, "Frost Scorpion Egg", "Яйцо морозного скорпиона");
        egg(45, "Undead Scorpion Egg", "Яйцо скорпиона-нежити");
        egg(50, "Jungle Wyvern Egg", "Яйцо тропической виверны");
        egg(51, "Swamp Wyvern Egg", "Яйцо болотной виверны");
        egg(52, "Savanna Wyvern Egg", "Яйцо виверны саванны");
        egg(53, "Sand Wyvern Egg", "Яйцо песчаной виверны");
        egg(54, "Mother Wyvern Egg", "Яйцо виверны-матери");
        egg(55, "Undead Wyvern Egg", "Яйцо виверны-нежити");
        egg(56, "Light Wyvern Egg", "Яйцо светлой виверны");
        egg(57, "Dark Wyvern Egg", "Яйцо тёмной виверны");
        egg(58, "Arctic Wyvern Egg", "Яйцо арктической виверны");
        egg(59, "Cave Wyvern Egg", "Яйцо пещерной виверны");
        egg(60, "Mountain Wyvern Egg", "Яйцо горной виверны");
        egg(61, "Sea Wyvern Egg", "Яйцо морской виверны");
        egg(62, "Fire Manticore Egg", "Яйцо огненной мантикоры");
        egg(63, "Dark Manticore Egg", "Яйцо тёмной мантикоры");
        egg(64, "Snow Manticore Egg", "Яйцо снежной мантикоры");
        egg(65, "Manticore Egg", "Яйцо мантикоры");
        egg(70, "Salmon Egg", "Икра лосося");
        egg(71, "Cod Egg", "Икра трески");
        egg(72, "Bass Egg", "Икра басса");
        egg(80, "Anchovy Egg", "Икра анчоуса");
        egg(81, "Angelfish Egg", "Икра скалярии");
        egg(82, "Angler Egg", "Икра морского чёрта");
        egg(83, "Clownfish Egg", "Икра рыбы клоуна");
        egg(84, "Goldfish Egg", "Икра золотой рыбы");
        egg(85, "Hippotang Egg", "Икра голубого хирурга");
        egg(86, "Manderin Egg", "Икра окуня-ауха");
        egg(90, "Piranha Egg", "Икра пираньи");
    }

    /** Nombre de la criatura y de su huevo generador. */
    private void mob(String id, String english, String russianText) {
        both("entity." + ID + "." + id, english, russianText);
        item(id + "_spawn_egg", english + " Spawn Egg", "Яйцо призыва: " + russianText);
    }

    private void entities() {
        both("entity." + ID + ".egg", "Egg", "Яйцо");
        both("entity." + ID + ".kittybed", "Kitty Bed", "Кошачья кровать");
        both("entity." + ID + ".litterbox", "Litter Box", "Кошачий туалет");
        both("entity." + ID + ".trock", "Thrown Rock", "Брошенный камень");
        mob("anchovy", "Anchovy", "Анчоус");
        mob("angelfish", "AngelFish", "Скалярия");
        mob("angler", "Angler", "Морской чёрт");
        mob("ant", "Ant", "Муравей");
        mob("bass", "Bass", "Басс");
        mob("bee", "Bee", "Пчела");
        mob("biggolem", "BigGolem", "Большой голем");
        mob("bird", "Bird", "Птица");
        mob("blackbear", "BlackBear", "Чёрный медведь");
        mob("boar", "Boar", "Кабан");
        mob("bunny", "Bunny", "Кролик");
        mob("butterfly", "ButterFly", "Бабочка");
        mob("caveogre", "CaveOgre", "Пещерный огр");
        mob("clownfish", "ClownFish", "Рыба-клоун");
        mob("cod", "Cod", "Треска");
        mob("crab", "Crab", "Краб");
        mob("cricket", "Cricket", "Сверчок");
        mob("crocodile", "Crocodile", "Крокодил");
        mob("deer", "Deer", "Олень");
        mob("dolphin", "Dolphin", "Дельфин");
        mob("dragonfly", "DragonFly", "Стрекоза");
        mob("duck", "Duck", "Утка");
        mob("eggvendor", "Egg Vendor", "Торговец яйцами");
        both("entity.minecraft.villager." + ID + ".pet_keeper", "Pet Keeper", "Смотритель питомцев");
        mob("elephant", "Elephant", "Слон");
        mob("ent", "Ent", "Энт");
        mob("firefly", "Firefly", "Светлячок");
        mob("fireogre", "FireOgre", "Огненный огр");
        mob("fishy", "Fishy", "Рыбка");
        mob("flamewraith", "FlameWraith", "Пламенный призрак");
        mob("fly", "Fly", "Муха");
        mob("fox", "Fox", "Лиса");
        mob("goldfish", "GoldFish", "Золотая рыбка");
        mob("goat", "Goat", "Козёл");
        mob("greenogre", "GreenOgre", "Зелёный огр");
        mob("grizzlybear", "GrizzlyBear", "Медведь гризли");
        mob("hellrat", "HellRat", "Адская крыса");
        mob("hippotang", "HippoTang", "Голубой хирург");
        mob("horsemob", "HorseMob", "Лошадь-монстр");
        mob("jellyfish", "JellyFish", "Медуза");
        mob("kitty", "Kitty", "Кошка");
        mob("komododragon", "KomodoDragon", "Комодский варан");
        mob("leoger", "Leoger", "Леогр");
        mob("leopard", "Leopard", "Леопард");
        mob("liard", "Liard", "Лиард");
        mob("liger", "Liger", "Лигр");
        mob("lion", "Lion", "Лев");
        mob("lither", "Lither", "Литер");
        mob("maggot", "Maggot", "Личинка");
        mob("manderin", "Manderin", "Мандаринка");
        mob("mantaray", "MantaRay", "Манта");
        mob("manticore", "Manticore", "Мантикора");
        mob("manticorepet", "Manticore Pet", "Мантикора-питомец");
        mob("minigolem", "MiniGolem", "Мини-голем");
        mob("mole", "Mole", "Крот");
        mob("mouse", "Mouse", "Мышь");
        mob("ostrich", "Ostrich", "Страус");
        mob("pandabear", "PandaBear", "Панда");
        mob("panthard", "Panthard", "Пантард");
        mob("panther", "Panther", "Пантера");
        mob("panthger", "Panthger", "Пантгер");
        mob("petscorpion", "PetScorpion", "Скорпион-питомец");
        mob("piranha", "Piranha", "Пиранья");
        mob("raccoon", "Raccoon", "Енот");
        mob("rat", "Rat", "Крыса");
        mob("roach", "Roach", "Таракан");
        mob("salmon", "Salmon", "Лосось");
        mob("scorpion", "Scorpion", "Скорпион");
        mob("shark", "Shark", "Акула");
        mob("silverskeleton", "SilverSkeleton", "Серебряный скелет");
        mob("snail", "Snail", "Улитка");
        mob("snake", "Snake", "Змея");
        mob("stingray", "StingRay", "Скат-хвостокол");
        mob("tiger", "Tiger", "Тигр");
        mob("turkey", "Turkey", "Индюк");
        mob("turtle", "Turtle", "Черепаха");
        mob("werewolf", "Werewolf", "Оборотень");
        mob("wildhorse", "WildHorse", "Дикая лошадь");
        mob("wildpolarbear", "WildPolarBear", "Белый медведь");
        mob("wraith", "Wraith", "Призрак");
        mob("wwolf", "WWolf", "Волк-оборотень");
        mob("wyvern", "Wyvern", "Виверна");
    }

    private void interfaceTexts() {
        both("biome." + ID + ".wyvernbiome", "Wyvern Lair", "Логово виверны");
        both("key." + ID + ".dive", "Dive", "Нырять");
        both("key." + ID + ".gui", "Mo' Creatures Menu", "Меню Mo' Creatures");
        both("gui." + ID + ".name_pet", "Choose your Pet's name:", "Выберите имя питомца:");
        both("gui." + ID + ".menu", "Mo' Creatures", "Mo' Creatures");
        both("gui." + ID + ".settings", "Settings", "Настройки");
        both("gui." + ID + ".instaspawner", "Insta-Spawner", "Мгновенный спавнер");
        both("gui." + ID + ".number_to_spawn", "Number to spawn", "Количество");
        both("gui." + ID + ".perform_spawn", "Spawn", "Призвать");
        both("msg." + ID + ".egg_hatching",
                "Egg hatching soon! KEEP WATCH! The hatched creature located @ %s, %s, %s will be lost if you leave area",
                "Яйцо скоро вылупится! НЕ УХОДИТЕ! Существо в точке %s, %s, %s пропадёт, если вы покинете это место");
        both("msg." + ID + ".staff_illegal_enchantment",
                " Detected illegal enchantment(s) '%s' on Staff Portal!\nThe item has been removed from your inventory.",
                " На посохе портала обнаружены запрещённые чары «%s»!\nПредмет удалён из инвентаря.");
        both("tooltip." + ID + ".owned_by", "Owner: %s", "Владелец: %s");
    }

    private void command(String key, String english, String russianText) {
        both("command." + ID + "." + key, english, russianText);
    }

    private void commands() {
        command("help.title", "--- Showing Mo' Creatures help page %s of %s (/moc help <page>) ---",
                "--- Справка Mo' Creatures, страница %s из %s (/moc help <page>) ---");
        command("pet", "Found pet with Type: %s, Name: %s, Owner: %s, PetId: %s, Dimension: %s, Pos: %s",
                "Найден питомец. Вид: %s, имя: %s, владелец: %s, PetId: %s, измерение: %s, позиция: %s");
        command("pet_unloaded", "Found unloaded pet with Type: %s, Name: %s, Owner: %s, PetId: %s, Dimension: %s, Pos: %s",
                "Найден выгруженный питомец. Вид: %s, имя: %s, владелец: %s, PetId: %s, измерение: %s, позиция: %s");
        command("pet_amulet", "Found unloaded pet in %s with Type: %s, Name: %s, Owner: %s, PetId: %s",
                "Найден питомец в: %s. Вид: %s, имя: %s, владелец: %s, PetId: %s");
        command("amulet", "AMULET", "АМУЛЕТ");
        command("tamed_title", "Listing tamed pets (pg %s/%s)", "Список прирученных питомцев (стр. %s/%s)");
        command("pets_title", "--- Showing your Mo' Creatures pets %s of %s (/mocpets <page>) ---",
                "--- Ваши питомцы Mo' Creatures, страница %s из %s (/mocpets <page>) ---");
        command("count", "Loaded tamed count: %s, Unloaded count: %s, Total count: %s",
                "Загружено питомцев: %s, выгружено: %s, всего: %s");
        command("no_tamed", "Player %s does not have any tamed animals.", "У игрока %s нет прирученных животных.");
        command("tamed_count", "%s's recorded tamed count is %s", "Записано прирученных у %s: %s");
        command("player_not_found",
                "Could not find player %s. Please verify the player is online and/or name was entered correctly.",
                "Игрок %s не найден. Проверьте, что он в сети и имя введено правильно.");
        command("pet_not_found", "Tamed entity could not be located.", "Питомец не найден.");
        command("tp_unloaded", "Found unloaded pet %s with name %s at location %s with Pet ID %s",
                "Найден выгруженный питомец %s по имени %s в точке %s, Pet ID %s");
        command("tp_failed", "Unable to transfer entity ID %s. It may only be transferred to %s",
                "Не удалось переместить существо с ID %s. Переместить его можно только к %s");
        command("tp_done", "%s has been tp'd to location %s in dimension %s",
                "%s перемещён в точку %s, измерение %s");
        command("value", "%s is %s", "%s: %s");
        command("value_set", "Set %s to %s.", "Значение %s изменено на %s.");
        command("entity_value", "%s %s is %s.", "%s, %s: %s.");
        command("entity_value_set", "Set %s %s to %s.", "%s, %s изменено на %s.");
        command("unknown_entity", "Unknown entity %s.", "Неизвестное существо %s.");
        command("invalid_value", "Invalid value entered.", "Введено недопустимое значение.");
        command("spawn_invalid_type", "ERROR: The spawn type %s is not a valid type.",
                "ОШИБКА: тип %s недопустим.");
    }

    // ---- categorías de JEI

    private void jeiText(String key, String english, String russianText) {
        both("jei." + ID + "." + key, english, russianText);
    }

    private void jeiCondition(String key, String english, String russianText) {
        jeiText("condition." + key, english, russianText);
    }

    private void jei() {
        jeiText("spawn.title", "Mo' Creatures: Spawning", "Mo' Creatures: появление");
        jeiText("drops.title", "Mo' Creatures: Drops", "Mo' Creatures: добыча");
        jeiText("drop.count", "Amount: %s", "Количество: %s");
        jeiText("drop.chance", "Chance: %s", "Шанс: %s");

        jeiText("label.dimension", "Dimension:", "Измерение:");
        jeiText("label.biomes", "Biomes:", "Биомы:");
        jeiText("label.time", "Time:", "Время:");
        jeiText("label.light", "Light and ground:", "Свет и поверхность:");
        jeiText("label.frequency", "Spawning:", "Появление:");
        jeiText("label.lair", "In the Wyvern Lair:", "В логове виверны:");
        jeiText("label.biome_list", "Biome list:", "Список биомов:");
        jeiText("frequency", "weight %s, groups of %s-%s", "вес %s, группы по %s-%s");

        jeiText("dim.overworld", "Overworld", "Верхний мир");
        jeiText("dim.nether", "Nether", "Нижний мир");
        jeiText("dim.end", "The End", "Край");
        jeiText("dim.lair", "Wyvern Lair", "Логово виверны");

        jeiText("group.beach", "Beach", "Пляжи");
        jeiText("group.dead", "Dead", "Мёртвые");
        jeiText("group.forest", "Forest and taiga", "Леса и тайга");
        jeiText("group.hills", "Hills", "Холмы");
        jeiText("group.jungle", "Jungle", "Джунгли");
        jeiText("group.mesa", "Badlands", "Бесплодные земли");
        jeiText("group.mountain", "Mountains", "Горы");
        jeiText("group.nether", "Nether", "Нижний мир");
        jeiText("group.ocean", "Ocean", "Океан");
        jeiText("group.plains", "Plains and savanna", "Равнины и саванны");
        jeiText("group.river", "River", "Реки");
        jeiText("group.sandy", "Desert and badlands", "Пустыни и бесплодные земли");
        jeiText("group.snowy", "Snowy", "Снежные");
        jeiText("group.spooky", "Spooky", "Жуткие");
        jeiText("group.swamp", "Swamp", "Болота");
        jeiText("group.wasteland", "Wasteland", "Пустоши");
        jeiText("group.water", "Water", "Водные");

        jeiText("time.water", "Day and night", "Днём и ночью");
        jeiText("light.water", "Inside water, with water below. Any light.", "В воде, под ним тоже вода. Любой свет.");
        jeiText("time.monster", "Night; also by day in caves and dark places", "Ночью; днём в пещерах и темноте");
        jeiText("light.monster", "Darkness like any monster (light 7 or less; in the Overworld no block light)",
                "Темнота, как для любого монстра (свет 7 или меньше; в Верхнем мире без света от блоков)");
        jeiText("time.golem", "Night or thunderstorm", "Ночью или в грозу");
        jeiText("light.golem", "Darkness, open sky, above Y 50", "Темнота, открытое небо, выше Y 50");
        jeiText("time.sky_monster", "Night or thunderstorm", "Ночью или в грозу");
        jeiText("light.sky_monster", "Darkness under the open sky", "Темнота под открытым небом");
        jeiText("time.cave_ogre", "Day and night, underground", "Днём и ночью, под землёй");
        jeiText("light.cave_ogre", "Darkness, below Y 50, without sky above", "Темнота, ниже Y 50, без неба над головой");
        jeiText("time.open", "Day and night on grass; on other ground only by day", "Днём и ночью на траве; иначе только днём");
        jeiText("light.open", "On grass block with any light; on other ground (sand...) light 12 or more",
                "На дёрне при любом свете; на другой земле (песок...) свет 12 и выше");
        jeiText("time.mouse", "Day and night", "Днём и ночью");
        jeiText("light.mouse", "On stone, cobblestone, planks, dirt, podzol or grass. Any light.",
                "На камне, булыжнике, досках, земле, подзоле или дёрне. Любой свет.");
        jeiText("time.insect", "Day (at night only next to light sources)", "Днём (ночью только у источников света)");
        jeiText("light.insect", "On grass block, light 9 or more", "На дёрне, свет 9 и выше");
        jeiText("time.ambient", "Day (at night only next to light sources)", "Днём (ночью только у источников света)");
        jeiText("light.ambient", "On grass block, light 9 or more. In the plain Jungle biome: Y 63 or higher, grass or leaves, any light",
                "На дёрне, свет 9 и выше. В биоме джунглей: Y 63 и выше, дёрн или листва, любой свет");
        jeiText("time.animal", "Day and night (open sky or lit places)", "Днём и ночью (под небом или при свете)");
        jeiText("light.animal", "On grass block, sky or block light 9 or more. In jungle biomes: no ground or light requirement",
                "На дёрне, свет неба или блоков 9 и выше. В джунглях: без требований к земле и свету");

        jeiText("disabled", "Natural spawning is disabled in the config.", "Естественное появление отключено в настройках.");
        jeiText("no_natural", "Does not spawn naturally.", "Не появляется естественным путём.");
        jeiText("source.egg", "Only from eggs.", "Только из яиц.");
        jeiText("source.liger", "Bred from a lioness and a tiger.", "Потомство львицы и тигра.");
        jeiText("source.liard", "Bred from a lioness and a leopard.", "Потомство львицы и леопарда.");
        jeiText("source.lither", "Bred from a lioness and a panther.", "Потомство львицы и пантеры.");
        jeiText("source.panthger", "Bred from a tiger and a panther.", "Потомство тигра и пантеры.");
        jeiText("source.panthard", "Bred from a leopard and a panther.", "Потомство леопарда и пантеры.");
        jeiText("source.leoger", "Bred from a tiger and a leopard.", "Потомство тигра и леопарда.");
        jeiText("source.petscorpion",
                "Babies left by some scorpions when they die, or eggs laid by a tamed pet scorpion given Essence of Darkness.",
                "Детёныши некоторых скорпионов после их смерти или яйца ручного скорпиона, получившего эссенцию тьмы.");
        jeiText("source.manticorepet", "Hatched from a manticore egg, dropped by manticores.",
                "Вылупляется из яйца мантикоры, которое роняют мантикоры.");

        jeiText("note.config_light", "Configured block light: %s-%s", "Свет от блоков по настройкам: %s-%s");
        jeiText("note.min_height", "Minimum height: Y %s", "Минимальная высота: Y %s");
        jeiText("note.max_height", "Maximum height: Y %s", "Максимальная высота: Y %s");
        jeiText("note.peaceful", "Not in Peaceful difficulty.", "Не появляется на мирной сложности.");
        jeiText("note.golem", "Builds its body from nearby blocks and drops them when destroyed (if griefing is allowed).",
                "Собирает тело из блоков вокруг и роняет их при разрушении (если разрешено гриферство).");
        jeiText("note.horsemob", "In the Nether it is a nightmare; below Y 50 elsewhere it is a bat horse.",
                "В Нижнем мире это кошмар; в других местах ниже Y 50 это конь-летучая мышь.");
        jeiText("note.scorpion", "Variant: Nether, frost (snowy biomes), cave (below Y 50 without sky) or dirt.",
                "Вид: адский, морозный (снежные биомы), пещерный (ниже Y 50 без неба) или земляной.");
        jeiText("note.elephant", "Snowy biomes give mammoths, deserts Asian and jungles African elephants.",
                "В снежных биомах мамонты, в пустынях азиатские, в джунглях африканские слоны.");
        jeiText("note.wyvern", "Found in the Wyvern Lair (reached with the Staff Portal) or hatched from eggs.",
                "Водится в логове виверны (вход посохом портала) или вылупляется из яиц.");
        jeiText("note.lair_animal", "Lair: Y 50 or higher, on lair dirt, lair grass or leaves; any light.",
                "Логово: Y 50 и выше, на земле, траве логова или листве; любой свет.");
        jeiText("note.lair_insect", "Lair: it still needs a vanilla grass block, so in practice it does not appear there.",
                "Логово: всё равно нужен обычный дёрн, поэтому на практике там не появляется.");
        jeiText("note.lair_open", "Lair: the lair grass does not count as grass, so it needs light 12 or more.",
                "Логово: трава логова не считается дёрном, поэтому нужен свет 12 и выше.");
        jeiText("note.hatch", "Also hatches from eggs.", "Также вылупляется из яиц.");
        jeiText("note.integration", "Twilight Forest and Allthemodium dimensions can be enabled in the spawner config.",
                "Измерения Twilight Forest и Allthemodium можно включить в настройках спавнера.");

        jeiCondition("looting", "Looting adds more.", "«Добыча» увеличивает количество.");
        jeiCondition("egg_of_variant", "Egg of that creature's own variant.", "Яйцо того же вида, что и существо.");
        jeiCondition("not_peaceful", "Not in Peaceful difficulty.", "Не на мирной сложности.");
        jeiCondition("age_over_150", "Only well grown sharks.", "Только достаточно взрослые акулы.");
        jeiCondition("young", "Only young ones.", "Только детёныши.");
        jeiCondition("adult", "Only adults.", "Только взрослые.");
        jeiCondition("killed_by_player", "Only if a player hit it.", "Только если бил игрок.");
        jeiCondition("human_form", "Werewolf in human form.", "Оборотень в облике человека.");
        jeiCondition("wolf_form", "Werewolf in wolf form.", "Оборотень в облике волка.");
        jeiCondition("two_rolls", "Two rolls, each with this chance.", "Два броска, каждый с этим шансом.");
        jeiCondition("in_nether", "Only in the Nether.", "Только в Нижнем мире.");
        jeiCondition("variant_oak", "Oak Ent.", "Дубовый энт.");
        jeiCondition("variant_birch", "Birch Ent.", "Берёзовый энт.");
        jeiCondition("variant_skeleton", "Skeleton horse.", "Конь-скелет.");
        jeiCondition("variant_undead", "Undead variant.", "Вид-нежить.");
        jeiCondition("variant_bat", "Bat horse.", "Конь-летучая мышь.");
        jeiCondition("variant_nightmare", "Nightmare.", "Кошмар.");
        jeiCondition("variant_pegasus", "Pegasus.", "Пегас.");
        jeiCondition("variant_ghost", "Ghost horse.", "Конь-призрак.");
        jeiCondition("variant_unicorn_fairy", "Unicorn or fairy horse.", "Единорог или конь-фея.");
        jeiCondition("horse_leather", "Horses without a special drop (unicorns, fairies, bats and nightmares when the rare item does not drop).",
                "Лошади без особой добычи (единороги, феи, летучие мыши и кошмары, когда редкий предмет не выпал).");
        jeiCondition("variant_unicorn", "Unicorn ostrich.", "Страус-единорог.");
        jeiCondition("variant_nether", "Nether variant.", "Адский вид.");
        jeiCondition("variant_dark", "Dark ostrich.", "Тёмный страус.");
        jeiCondition("variant_cave", "Cave variant.", "Пещерный вид.");
        jeiCondition("variant_frost", "Frost variant.", "Морозный вид.");
        jeiCondition("variant_dirt", "Dirt variant.", "Земляной вид.");
        jeiCondition("ostrich_meat", "Any ostrich except undead ones; special ones drop it when the rare item does not.",
                "Любой страус, кроме нежити; особые роняют его, когда редкий предмет не выпал.");
        jeiCondition("laid_egg", "Chance per laying attempt: female with a male and a player close by. Pick the egg up.",
                "Шанс за попытку кладки: самка рядом с самцом и игроком. Подберите яйцо.");
        jeiCondition("turtle_unnamed", "Turtle without a ninja name.", "Черепаха без имени ниндзя.");
        jeiCondition("named_donatello", "Turtle named Donatello.", "Черепаха по имени Donatello.");
        jeiCondition("named_leonardo", "Turtle named Leonardo.", "Черепаха по имени Leonardo.");
        jeiCondition("named_rafael", "Turtle named Rafael.", "Черепаха по имени Rafael.");
        jeiCondition("named_michelangelo", "Turtle named Michelangelo.", "Черепаха по имени Michelangelo.");
        jeiCondition("komodo_adult", "Grown komodo dragons only.", "Только взрослые вараны.");
        jeiCondition("komodo_hide", "Always when it does not drop eggs (100% if young).",
                "Всегда, когда не выпали яйца (100% у молодых).");
        jeiCondition("snake_adult", "Grown snakes only.", "Только взрослые змеи.");
        jeiCondition("returns_equipment", "Gives back what you put on it, when it dies or is sheared.",
                "Возвращает надетое вами после смерти или стрижки ножницами.");
        jeiCondition("returns_medallion", "Gives back the medallion you put on it, when it dies.",
                "Возвращает надетый вами медальон после смерти.");
        jeiCondition("capture_pet_amulet", "Use an empty Pet Amulet on your tamed creature.",
                "Используйте пустой амулет питомца на прирученном существе.");
        jeiCondition("capture_fish_net", "Use an empty Fish Net on it.", "Используйте пустую рыболовную сеть.");
        jeiCondition("capture_fish_net_tamed", "Use an empty Fish Net on your tamed creature.",
                "Используйте пустую рыболовную сеть на прирученном существе.");
        jeiCondition("capture_ghost", "Use an empty Ghost Amulet on your tamed ghost.",
                "Используйте пустой призрачный амулет на своём ручном призраке.");
        jeiCondition("capture_horse_ghost", "Use an empty Ghost Amulet on your tamed ghost horse.",
                "Пустой призрачный амулет на своём коне-призраке.");
        jeiCondition("capture_horse_bone", "Use an empty Bone Amulet on your tamed skeleton horse (variants 26-28).",
                "Пустой костный амулет на своём коне-скелете (виды 26-28).");
        jeiCondition("capture_horse_fairy", "Use an empty Fairy Amulet on your tamed fairy horse.",
                "Пустой волшебный амулет на своём коне-фее.");
        jeiCondition("capture_horse_pegasus", "Use an empty Sky Amulet on your tamed pegasus.",
                "Пустой небесный амулет на своём пегасе.");
        jeiCondition("milking", "Use an empty bucket on a female goat.", "Используйте пустое ведро на козе.");
        jeiCondition("zebra_record", "Give a vanilla music disc to a zebra.", "Дайте зебре обычную пластинку.");
        jeiCondition("essence_light", "Use Essence of Light on your grown, non-mother wyvern.",
                "Эссенция света на своей взрослой виверне (не матери).");
        jeiCondition("essence_darkness", "Use Essence of Darkness on your tamed pet scorpion.",
                "Эссенция тьмы на своём ручном скорпионе.");
    }

    // ---- pantallas de configuración de NeoForge

    private void config() {
        both(ID + ".configuration.title", "Mo' Creatures Configuration", "");
        configFile(ID + "-common.toml", "General Settings");
        configFile(ID + "-client.toml", "Client Settings");
        configFile(CMSConfiguration.FILE_NAME, "Custom Spawner Settings");
        for (ModConfigSpec spec : new ModConfigSpec[] {MoCConfig.SPEC, MoCConfig.CLIENT_SPEC, CMSConfiguration.SPEC}) {
            configSection(spec.getSpec());
        }
    }

    private void configFile(String file, String name) {
        String key = ID + ".configuration.section." + file.replaceAll("[^a-zA-Z0-9]+", ".").toLowerCase(Locale.ROOT);
        both(key, name, "");
        both(key + ".title", name, "");
    }

    private void configSection(UnmodifiableConfig config) {
        for (Map.Entry<String, Object> entry : config.valueMap().entrySet()) {
            String translation = entry.getValue() instanceof ModConfigSpec.ValueSpec value ? value.getTranslationKey() : null;
            configOption(translation != null ? translation : ID + ".configuration." + entry.getKey(), entry.getKey());
            if (entry.getValue() instanceof UnmodifiableConfig child) {
                configSection(child);
            }
        }
    }

    /** "maxTamedPerPlayer" o "global-settings" convertido a texto legible. */
    private static String humanize(String key) {
        StringBuilder text = new StringBuilder();
        boolean upper = true;
        for (int i = 0; i < key.length(); i++) {
            char c = key.charAt(i);
            if (c == '-' || c == '_') {
                text.append(' ');
                upper = true;
                continue;
            }
            if (i > 0 && Character.isUpperCase(c) && Character.isLowerCase(key.charAt(i - 1))) {
                text.append(' ');
            }
            text.append(upper ? Character.toUpperCase(c) : c);
            upper = false;
        }
        return text.toString();
    }
}
