package velrondevs.mocreaturesrevived.datagen.providers;

import velrondevs.mocreaturesrevived.MoCreaturesRevived;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Textos en español (es_es, es_mx y es_ar) para las claves de {@link MoCLangProvider}.
 * <p>
 * No se puede olvidar una clave: el datagen falla con la lista de claves que {@code en_us} tiene y
 * aquí no, y también con las que sobran aquí (mal escritas o ya eliminadas). Para los nombres de
 * las pantallas de config se usa el último tramo de la clave ({@link #configName}).
 */
final class MoCSpanishTexts {

    private static final String ID = MoCreaturesRevived.MOD_ID;

    private final String locale;
    private final Map<String, String> texts = new LinkedHashMap<>();
    private final Map<String, String> configNames = new LinkedHashMap<>();

    MoCSpanishTexts(String locale) {
        this.locale = locale;
        general();
        blocks();
        items();
        eggs();
        entities();
        commands();
        jei();
        config();
    }

    /** Textos por clave completa. */
    Map<String, String> texts() {
        return this.texts;
    }

    /** Nombre de una opción o sección de config; null si falta. */
    String configName(String leaf) {
        return this.configNames.get(leaf);
    }

    // ---- regionalismos

    /** España, México y Argentina. */
    private String pick(String spain, String mexico, String argentina) {
        return switch (this.locale) {
            case "es_mx" -> mexico;
            case "es_ar" -> argentina;
            default -> spain;
        };
    }

    /** España frente a Hispanoamérica. */
    private String latin(String spain, String america) {
        return pick(spain, america, america);
    }

    /** Imperativos: Argentina usa voseo. */
    private String voseo(String tuteo, String argentina) {
        return pick(tuteo, tuteo, argentina);
    }

    private String nether() {
        return latin("Inframundo", "Nether");
    }

    private String grass() {
        return latin("hierba", "pasto");
    }

    private String use() {
        return voseo("Usa", "Usá");
    }

    // ----

    private void put(String key, String value) {
        if (this.texts.put(key, value) != null) {
            throw new IllegalStateException("Clave en español repetida: " + key);
        }
    }

    private void block(String name, String value) {
        put("block." + ID + "." + name, value);
    }

    private void item(String name, String value) {
        put("item." + ID + "." + name, value);
    }

    private void egg(int type, String value) {
        item("mocegg." + type, value);
    }

    /** Nombre de la criatura, de su huevo generador y de su sección de config. */
    private void mob(String id, String name) {
        put("entity." + ID + "." + id, name);
        item(id + "_spawn_egg", "Huevo generador de " + name.toLowerCase(Locale.ROOT));
        this.configNames.put(id, name);
    }

    private void command(String key, String value) {
        put("command." + ID + "." + key, value);
    }

    private void jeiText(String key, String value) {
        put("jei." + ID + "." + key, value);
    }

    private void condition(String key, String value) {
        jeiText("condition." + key, value);
    }

    private void option(String leaf, String value) {
        this.configNames.put(leaf, value);
    }

    private void general() {
        put("itemGroup." + ID, "Mo'Creatures");
        put("jukebox_song." + ID + ".shuffling", "Shuffling");
        put("biome." + ID + ".wyvernbiome", "Guarida de guivernos");
        put("key." + ID + ".dive", "Bucear");
        put("key." + ID + ".gui", "Menú de Mo' Creatures");
        put("gui." + ID + ".name_pet", voseo("Elige el nombre de tu mascota:", "Elegí el nombre de tu mascota:"));
        put("gui." + ID + ".menu", "Mo' Creatures");
        put("gui." + ID + ".settings", "Ajustes");
        put("gui." + ID + ".instaspawner", "Generador instantáneo");
        put("gui." + ID + ".number_to_spawn", "Cantidad a generar");
        put("gui." + ID + ".perform_spawn", "Generar");
        put("msg." + ID + ".egg_hatching", voseo(
                "¡El huevo está por eclosionar! ¡NO TE ALEJES! La criatura que nazca en %s, %s, %s se perderá si abandonas la zona",
                "¡El huevo está por eclosionar! ¡NO TE ALEJES! La criatura que nazca en %s, %s, %s se va a perder si abandonás la zona"));
        put("msg." + ID + ".staff_illegal_enchantment",
                " ¡Se detectaron encantamientos no permitidos «%s» en el bastón portal!\nEl objeto se ha eliminado de tu inventario.");
        put("tooltip." + ID + ".owned_by", "Dueño: %s");
    }

    private void blocks() {
        String grassBlock = latin("Hierba", "Pasto");
        String wyvern = " de la guarida de guivernos";
        String ogre = " de la guarida de ogros";
        block("mocgrass_wyvern_lair", grassBlock + wyvern);
        block("mocgrass_ogre_lair", grassBlock + ogre);
        block("mocstone_wyvern_lair", "Piedra" + wyvern);
        block("mocstone_ogre_lair", "Piedra" + ogre);
        block("mocdirt_wyvern_lair", "Tierra" + wyvern);
        block("mocdirt_ogre_lair", "Tierra" + ogre);
        block("mocleaf_wyvern_lair", "Hojas" + wyvern);
        block("mocleaf_ogre_lair", "Hojas" + ogre);
        block("moclog_wyvern_lair", "Tronco" + wyvern);
        block("moclog_ogre_lair", "Tronco" + ogre);
        block("moctallgrass_wyvern_lair", latin("Hierba alta", "Pasto alto") + wyvern);
        block("moctallgrass_ogre_lair", latin("Hierba alta", "Pasto alto") + ogre);
        block("mocplank_wyvern_lair", "Tablones" + wyvern);
        block("mocplank_ogre_lair", "Tablones" + ogre);
    }

    private void items() {
        item("amuletbone", "Amuleto de hueso");
        item("amuletbonefull", "Amuleto de hueso");
        item("amuletfairy", "Amuleto de hada");
        item("amuletfairyfull", "Amuleto de hada");
        item("amuletghost", "Amuleto fantasmal");
        item("amuletghostfull", "Amuleto fantasmal");
        item("amuletpegasus", "Amuleto celestial");
        item("amuletpegasusfull", "Amuleto celestial");
        item("bigcatclaw", "Garra de felino");
        item("bo", "Bo");
        item("builderhammer", "Martillo de constructor");
        item("chitin", "Quitina");
        item("chitinblack", "Quitina negra");
        item("chitinfrost", "Quitina de escarcha");
        item("chitinnether", "Quitina del " + nether());
        item("crabraw", "Cangrejo crudo");
        item("crabcooked", "Cangrejo cocinado");
        item("elephantchest", "Cofre de elefante");
        item("elephantgarment", "Atavío de elefante");
        item("elephantharness", "Arnés de elefante");
        item("elephanthowdah", "Palanquín de elefante");
        item("mammothplatform", "Plataforma de mamut");
        item("essencedarkness", "Esencia de oscuridad");
        item("essencefire", "Esencia de fuego");
        item("essencelight", "Esencia de luz");
        item("essenceundead", "Esencia de no muerto");
        item("fishnet", "Red de pesca");
        item("fishnetfull", "Red de pesca");
        item("fur", "Pelaje");
        item("furboots", "Botas de pelaje");
        item("furhelmet", "Casco de pelaje");
        item("furlegs", "Grebas de pelaje");
        item("furchest", "Peto de pelaje");
        item("haystack", "Fardo de heno");
        item("heartdarkness", "Corazón de oscuridad");
        item("heartfire", "Corazón de fuego");
        item("heartundead", "Corazón de no muerto");
        item("hide", "Piel");
        item("hideboots", "Botas de piel");
        item("hidehelmet", "Casco de piel");
        item("hidelegs", "Grebas de piel");
        item("hidechest", "Peto de piel");
        item("horsearmorcrystal", "Armadura de montura de cristal");
        item("horsesaddle", latin("Silla de montar artesanal", "Montura artesanal"));
        item("katana", "Katana");
        kittyBed("white", "blanca");
        kittyBed("orange", "naranja");
        kittyBed("magenta", "magenta");
        kittyBed("light_blue", latin("azul claro", "celeste"));
        kittyBed("yellow", "amarilla");
        kittyBed("lime", "verde lima");
        kittyBed("pink", "rosa");
        kittyBed("gray", "gris");
        kittyBed("silver", "gris claro");
        kittyBed("cyan", "cian");
        kittyBed("purple", pick("morada", "morada", "violeta"));
        kittyBed("blue", "azul");
        kittyBed("brown", pick("marrón", "café", "marrón"));
        kittyBed("green", "verde");
        kittyBed("red", "roja");
        kittyBed("black", "negra");
        item("kittylitter", "Arenero");
        item("medallion", "Medallón");
        item("mocegg", "Huevo estropeado");
        item("nunchaku", "Nunchaku");
        item("omelet", latin("Tortilla francesa", "Omelet"));
        item("ostrichcooked", "Avestruz cocinado");
        item("ostrichraw", "Avestruz crudo");
        item("petamulet", "Amuleto de mascota");
        item("petamuletfull", "Amuleto de mascota");
        item("petfood", "Comida para mascotas");
        item("ratburger", "Hamburguesa de rata");
        item("ratcooked", "Rata cocinada");
        item("ratraw", "Rata cruda");
        item("recordshuffle", "Disco de cebra");
        item("reptileboots", "Botas de reptil");
        item("reptilehelmet", "Casco de reptil");
        item("reptilehide", "Piel de reptil");
        item("reptilelegs", "Grebas de reptil");
        item("reptileplate", "Peto de reptil");
        item("sai", "Sai");
        scorpion("dirt", "de tierra");
        scorpion("cave", "de cueva");
        scorpion("frost", "de escarcha");
        scorpion("nether", "del " + nether());
        item("scrolloffreedom", "Pergamino de libertad");
        item("scrollofowner", "Pergamino de restablecer dueño");
        item("scrollofsale", "Pergamino de venta");
        item("sharksword", "Espada de tiburón");
        item("sharkteeth", "Dientes de tiburón");
        item("staffportal", "Bastón portal de guiverno");
        item("staffteleport", "Bastón de teletransporte");
        item("sugarlump", "Terrón de azúcar");
        item("silversword", "Espada de plata");
        item("turkeycooked", "Pavo cocinado");
        item("turkeyraw", "Pavo crudo");
        item("turtleraw", "Tortuga cruda");
        item("turtlesoup", "Sopa de tortuga");
        item("tusksdiamond", "Colmillos de diamante");
        item("tusksiron", "Colmillos de hierro");
        item("tuskswood", "Colmillos de madera");
        item("unicornhorn", "Cuerno de unicornio");
        item("whip", "Látigo");
        item("woolball", "Ovillo de lana");
    }

    private void kittyBed(String color, String spanish) {
        item("kittybed_" + color, "Cama para gato " + spanish);
    }

    private void scorpion(String kind, String of) {
        item("scorpboots" + kind, "Botas de escorpión " + of);
        item("scorphelmet" + kind, "Casco de escorpión " + of);
        item("scorplegs" + kind, "Grebas de escorpión " + of);
        item("scorpplate" + kind, "Peto de escorpión " + of);
        item("scorpsting" + kind, "Aguijón de escorpión " + of);
        item("scorpsword" + kind, "Espada de escorpión " + of);
    }

    private void eggs() {
        egg(0, "Huevo de pez azul");
        egg(1, "Huevo de pez azul real");
        egg(2, "Huevo de pez de rayas naranjas y blancas");
        egg(3, "Huevo de pez " + latin("azul claro", "celeste"));
        egg(4, "Huevo de pez verde y amarillo");
        egg(5, "Huevo de pez verde");
        egg(6, "Huevo de pez " + pick("morado", "morado", "violeta"));
        egg(7, "Huevo de pez amarillo");
        egg(8, "Huevo de pez de rayas naranjas y azules");
        egg(9, "Huevo de pez blanco y negro");
        egg(10, "Huevo de pez rojo");
        egg(11, "Huevo de tiburón");
        egg(21, "Huevo de serpiente oscura");
        egg(22, "Huevo de serpiente moteada");
        egg(23, "Huevo de serpiente naranja");
        egg(24, "Huevo de serpiente verde");
        egg(25, "Huevo de serpiente coral");
        egg(26, "Huevo de cobra");
        egg(27, "Huevo de serpiente de cascabel");
        egg(28, "Huevo de pitón");
        egg(30, "Huevo de avestruz");
        egg(31, "Huevo de avestruz");
        egg(33, "Huevo de dragón de Komodo");
        egg(41, "Huevo de escorpión de tierra");
        egg(42, "Huevo de escorpión de cueva");
        egg(43, "Huevo de escorpión del " + nether());
        egg(44, "Huevo de escorpión de escarcha");
        egg(45, "Huevo de escorpión no muerto");
        egg(50, "Huevo de guiverno de la jungla");
        egg(51, "Huevo de guiverno del pantano");
        egg(52, "Huevo de guiverno de la sabana");
        egg(53, "Huevo de guiverno de arena");
        egg(54, "Huevo de guiverno madre");
        egg(55, "Huevo de guiverno no muerto");
        egg(56, "Huevo de guiverno de luz");
        egg(57, "Huevo de guiverno oscuro");
        egg(58, "Huevo de guiverno ártico");
        egg(59, "Huevo de guiverno de cueva");
        egg(60, "Huevo de guiverno de montaña");
        egg(61, "Huevo de guiverno marino");
        egg(62, "Huevo de mantícora de fuego");
        egg(63, "Huevo de mantícora oscura");
        egg(64, "Huevo de mantícora de las nieves");
        egg(65, "Huevo de mantícora");
        egg(70, "Huevo de salmón");
        egg(71, "Huevo de bacalao");
        egg(72, "Huevo de " + pick("lubina", "róbalo", "lubina"));
        egg(80, "Huevo de anchoa");
        egg(81, "Huevo de pez ángel");
        egg(82, "Huevo de pez abisal");
        egg(83, "Huevo de pez payaso");
        egg(84, "Huevo de pez dorado");
        egg(85, "Huevo de pez cirujano azul");
        egg(86, "Huevo de pez mandarín");
        egg(90, "Huevo de piraña");
    }

    private void entities() {
        put("entity." + ID + ".egg", "Huevo");
        put("entity." + ID + ".kittybed", "Cama para gato");
        put("entity." + ID + ".litterbox", "Arenero");
        put("entity." + ID + ".trock", "Roca lanzada");
        put("entity.minecraft.villager." + ID + ".pet_keeper", "Cuidador de mascotas");
        mob("anchovy", "Anchoa");
        mob("angelfish", "Pez ángel");
        mob("angler", "Pez abisal");
        mob("ant", "Hormiga");
        mob("bass", pick("Lubina", "Róbalo", "Lubina"));
        mob("bee", "Abeja");
        mob("biggolem", "Gólem grande");
        mob("bird", "Pájaro");
        mob("blackbear", "Oso negro");
        mob("boar", "Jabalí");
        mob("bunny", "Conejo");
        mob("butterfly", "Mariposa");
        mob("caveogre", "Ogro de las cavernas");
        mob("clownfish", "Pez payaso");
        mob("cod", "Bacalao");
        mob("crab", "Cangrejo");
        mob("cricket", "Grillo");
        mob("crocodile", "Cocodrilo");
        mob("deer", pick("Ciervo", "Venado", "Ciervo"));
        mob("dolphin", "Delfín");
        mob("dragonfly", "Libélula");
        mob("duck", "Pato");
        mob("eggvendor", "Vendedor de huevos");
        mob("elephant", "Elefante");
        mob("ent", "Ent");
        mob("firefly", "Luciérnaga");
        mob("fireogre", "Ogro de fuego");
        mob("fishy", "Pececito");
        mob("flamewraith", "Espectro ígneo");
        mob("fly", "Mosca");
        mob("fox", "Zorro");
        mob("goldfish", "Pez dorado");
        mob("goat", "Cabra");
        mob("greenogre", "Ogro verde");
        mob("grizzlybear", "Oso grizzly");
        mob("hellrat", "Rata infernal");
        mob("hippotang", "Pez cirujano azul");
        mob("horsemob", "Caballo monstruoso");
        mob("jellyfish", "Medusa");
        mob("kitty", "Gatito");
        mob("komododragon", "Dragón de Komodo");
        mob("leoger", "Leoger");
        mob("leopard", "Leopardo");
        mob("liard", "Liard");
        mob("liger", "Ligre");
        mob("lion", "León");
        mob("lither", "Lither");
        mob("maggot", "Gusano");
        mob("manderin", "Pez mandarín");
        mob("mantaray", "Mantarraya");
        mob("manticore", "Mantícora");
        mob("manticorepet", "Mantícora mascota");
        mob("minigolem", "Minigólem");
        mob("mole", "Topo");
        mob("mouse", "Ratón");
        mob("ostrich", "Avestruz");
        mob("pandabear", "Oso panda");
        mob("panthard", "Panthard");
        mob("panther", "Pantera");
        mob("panthger", "Panthger");
        mob("petscorpion", "Escorpión mascota");
        mob("piranha", "Piraña");
        mob("raccoon", "Mapache");
        mob("rat", "Rata");
        mob("roach", "Cucaracha");
        mob("salmon", "Salmón");
        mob("scorpion", "Escorpión");
        mob("shark", "Tiburón");
        mob("silverskeleton", "Esqueleto plateado");
        mob("snail", "Caracol");
        mob("snake", "Serpiente");
        mob("stingray", "Raya");
        mob("tiger", "Tigre");
        mob("turkey", "Pavo");
        mob("turtle", "Tortuga");
        mob("werewolf", "Hombre lobo");
        mob("wildhorse", "Caballo salvaje");
        mob("wildpolarbear", "Oso polar");
        mob("wraith", "Espectro");
        mob("wwolf", "Lobo salvaje");
        mob("wyvern", "Guiverno");
    }

    private void commands() {
        command("help.title", "--- Ayuda de Mo' Creatures, página %s de %s (/moc help <page>) ---");
        command("pet", "Mascota encontrada. Tipo: %s, nombre: %s, dueño: %s, PetId: %s, dimensión: %s, posición: %s");
        command("pet_unloaded",
                "Mascota no cargada encontrada. Tipo: %s, nombre: %s, dueño: %s, PetId: %s, dimensión: %s, posición: %s");
        command("pet_amulet", "Mascota no cargada encontrada en %s. Tipo: %s, nombre: %s, dueño: %s, PetId: %s");
        command("amulet", "AMULETO");
        command("tamed_title", "Lista de mascotas domesticadas (pág. %s/%s)");
        command("pets_title", "--- Tus mascotas de Mo' Creatures, página %s de %s (/mocpets <page>) ---");
        command("count", "Domesticadas cargadas: %s, no cargadas: %s, total: %s");
        command("no_tamed", "El jugador %s no tiene animales domesticados.");
        command("tamed_count", "Domesticadas registradas de %s: %s");
        command("player_not_found", voseo(
                "No se encontró al jugador %s. Comprueba que esté conectado y que el nombre esté bien escrito.",
                "No se encontró al jugador %s. Verificá que esté conectado y que el nombre esté bien escrito."));
        command("pet_not_found", "No se pudo localizar la mascota.");
        command("tp_unloaded", "Mascota no cargada encontrada: %s, de nombre %s, en %s, con Pet ID %s");
        command("tp_failed", "No se pudo trasladar la entidad con ID %s. Solo se puede trasladar hacia %s");
        command("tp_done", "%s se teletransportó a %s en la dimensión %s");
        command("value", "%s está en %s");
        command("value_set", "%s cambiado a %s.");
        command("entity_value", "%s: %s es %s.");
        command("entity_value_set", "%s: %s cambiado a %s.");
        command("unknown_entity", "Criatura desconocida: %s.");
        command("invalid_value", "El valor introducido no es válido.");
        command("spawn_invalid_type", "ERROR: el tipo de aparición %s no es válido.");
    }

    private void jei() {
        String lair = "Guarida de guivernos";
        jeiText("spawn.title", "Mo' Creatures: apariciones");
        jeiText("drops.title", "Mo' Creatures: botín");
        jeiText("drop.count", "Cantidad: %s");
        jeiText("drop.chance", "Probabilidad: %s");

        jeiText("label.dimension", "Dimensión:");
        jeiText("label.biomes", "Biomas:");
        jeiText("label.time", "Momento:");
        jeiText("label.light", "Luz y suelo:");
        jeiText("label.frequency", "Aparición:");
        jeiText("label.lair", "En la guarida de guivernos:");
        jeiText("label.biome_list", "Lista de biomas:");
        jeiText("frequency", "peso %s, grupos de %s-%s");

        jeiText("dim.overworld", "Superficie");
        jeiText("dim.nether", nether());
        jeiText("dim.end", "El End");
        jeiText("dim.lair", lair);

        jeiText("group.beach", "Playas");
        jeiText("group.dead", "Muertos");
        jeiText("group.forest", "Bosques y taiga");
        jeiText("group.hills", "Colinas");
        jeiText("group.jungle", latin("Junglas", "Selvas"));
        jeiText("group.mesa", "Tierras baldías");
        jeiText("group.mountain", "Montañas");
        jeiText("group.nether", nether());
        jeiText("group.ocean", "Océanos");
        jeiText("group.plains", "Llanuras y sabanas");
        jeiText("group.river", "Ríos");
        jeiText("group.sandy", "Desiertos y tierras baldías");
        jeiText("group.snowy", "Nevados");
        jeiText("group.spooky", "Tenebrosos");
        jeiText("group.swamp", "Pantanos");
        jeiText("group.wasteland", "Páramos");
        jeiText("group.water", "Acuáticos");

        jeiText("time.water", "De día y de noche");
        jeiText("light.water", "Dentro del agua y con agua debajo. Cualquier luz.");
        jeiText("time.monster", "De noche; también de día en cuevas y lugares oscuros");
        jeiText("light.monster",
                "Oscuridad como cualquier monstruo (luz 7 o menos; en la Superficie sin luz de bloques)");
        jeiText("time.golem", "De noche o con tormenta");
        jeiText("light.golem", "Oscuridad, cielo abierto, por encima de Y 50");
        jeiText("time.sky_monster", "De noche o con tormenta");
        jeiText("light.sky_monster", "Oscuridad bajo cielo abierto");
        jeiText("time.cave_ogre", "De día y de noche, bajo tierra");
        jeiText("light.cave_ogre", "Oscuridad, por debajo de Y 50, sin cielo encima");
        jeiText("time.open", "De día y de noche sobre " + grass() + "; en otro suelo solo de día");
        jeiText("light.open",
                "Sobre bloque de " + grass() + " con cualquier luz; en otro suelo (arena...) luz 12 o más");
        jeiText("time.mouse", "De día y de noche");
        jeiText("light.mouse",
                "Sobre piedra, roca, tablones, tierra, podsol o " + grass() + ". Cualquier luz.");
        jeiText("time.insect", "De día (de noche solo junto a fuentes de luz)");
        jeiText("light.insect", "Sobre bloque de " + grass() + ", luz 9 o más");
        jeiText("time.ambient", "De día (de noche solo junto a fuentes de luz)");
        jeiText("light.ambient", "Sobre bloque de " + grass() + ", luz 9 o más. En el bioma de "
                + latin("jungla", "selva") + " normal: Y 63 o más, " + grass() + " u hojas, cualquier luz");
        jeiText("time.animal", "De día y de noche (a cielo abierto o en lugares iluminados)");
        jeiText("light.animal", "Sobre bloque de " + grass() + ", luz de cielo o de bloques 9 o más. En biomas de "
                + latin("jungla", "selva") + ": sin requisitos de suelo ni luz");

        jeiText("disabled", "La aparición natural está desactivada en la configuración.");
        jeiText("no_natural", "No aparece de forma natural.");
        jeiText("source.egg", "Solo de huevos.");
        jeiText("source.liger", "Cría de una leona y un tigre.");
        jeiText("source.liard", "Cría de una leona y un leopardo.");
        jeiText("source.lither", "Cría de una leona y una pantera.");
        jeiText("source.panthger", "Cría de un tigre y una pantera.");
        jeiText("source.panthard", "Cría de un leopardo y una pantera.");
        jeiText("source.leoger", "Cría de un tigre y un leopardo.");
        jeiText("source.petscorpion",
                "Crías que dejan algunos escorpiones al morir, o huevos que pone un escorpión domesticado al que se le da esencia de oscuridad.");
        jeiText("source.manticorepet", "Nace de un huevo de mantícora, que sueltan las mantícoras.");

        jeiText("note.config_light", "Luz de bloques configurada: %s-%s");
        jeiText("note.min_height", "Altura mínima: Y %s");
        jeiText("note.max_height", "Altura máxima: Y %s");
        jeiText("note.peaceful", "No aparece en dificultad Pacífico.");
        jeiText("note.golem",
                "Forma su cuerpo con bloques cercanos y los suelta al ser destruido (si se permite romper bloques).");
        jeiText("note.horsemob",
                "En el " + nether() + " es una pesadilla; en otros lugares, bajo Y 50, es un caballo murciélago.");
        jeiText("note.scorpion",
                "Variante: del " + nether() + ", de escarcha (biomas nevados), de cueva (bajo Y 50 sin cielo) o de tierra.");
        jeiText("note.elephant",
                "En biomas nevados hay mamuts, en desiertos elefantes asiáticos y en "
                        + latin("junglas", "selvas") + " africanos.");
        jeiText("note.wyvern",
                "Vive en la guarida de guivernos (se entra con el bastón portal) o nace de huevos.");
        jeiText("note.lair_animal",
                "Guarida: Y 50 o más, sobre tierra, " + grass() + " de la guarida u hojas; cualquier luz.");
        jeiText("note.lair_insect",
                "Guarida: sigue necesitando un bloque de " + grass() + " vanilla, así que en la práctica no aparece ahí.");
        jeiText("note.lair_open",
                "Guarida: " + latin("la hierba", "el pasto") + " de la guarida no cuenta como " + grass()
                        + ", así que necesita luz 12 o más.");
        jeiText("note.hatch", "También nace de huevos.");
        jeiText("note.integration",
                "Las dimensiones de Twilight Forest y Allthemodium se pueden activar en la configuración del generador.");

        condition("looting", "Botín aumenta la cantidad.");
        condition("egg_of_variant", "Huevo de la variante de la propia criatura.");
        condition("not_peaceful", "No en dificultad Pacífico.");
        condition("age_over_150", "Solo tiburones bastante crecidos.");
        condition("young", "Solo crías.");
        condition("adult", "Solo adultos.");
        condition("killed_by_player", "Solo si lo golpeó un jugador.");
        condition("human_form", "Hombre lobo en forma humana.");
        condition("wolf_form", "Hombre lobo en forma de lobo.");
        condition("two_rolls", "Dos tiradas, cada una con esta probabilidad.");
        condition("in_nether", "Solo en el " + nether() + ".");
        condition("variant_oak", "Ent de roble.");
        condition("variant_birch", "Ent de abedul.");
        condition("variant_skeleton", "Caballo esqueleto.");
        condition("variant_undead", "Variante no muerta.");
        condition("variant_bat", "Caballo murciélago.");
        condition("variant_nightmare", "Pesadilla.");
        condition("variant_pegasus", "Pegaso.");
        condition("variant_ghost", "Caballo fantasma.");
        condition("variant_unicorn_fairy", "Caballo unicornio o hada.");
        condition("horse_leather",
                "Caballos sin botín especial (unicornios, hadas, murciélagos y pesadillas cuando no cae el objeto raro).");
        condition("variant_unicorn", "Avestruz unicornio.");
        condition("variant_nether", "Variante del " + nether() + ".");
        condition("variant_dark", "Avestruz oscuro.");
        condition("variant_cave", "Variante de cueva.");
        condition("variant_frost", "Variante de escarcha.");
        condition("variant_dirt", "Variante de tierra.");
        condition("ostrich_meat",
                "Cualquier avestruz salvo los no muertos; los especiales la sueltan cuando no cae el objeto raro.");
        condition("laid_egg", "Probabilidad por intento de puesta: hembra con un macho y un jugador cerca. "
                + voseo("Recoge el huevo.", "Juntá el huevo."));
        condition("turtle_unnamed", "Tortuga sin nombre ninja.");
        condition("named_donatello", "Tortuga llamada Donatello.");
        condition("named_leonardo", "Tortuga llamada Leonardo.");
        condition("named_rafael", "Tortuga llamada Rafael.");
        condition("named_michelangelo", "Tortuga llamada Michelangelo.");
        condition("komodo_adult", "Solo dragones de Komodo adultos.");
        condition("komodo_hide", "Siempre que no suelte huevos (100% si es joven).");
        condition("snake_adult", "Solo serpientes adultas.");
        condition("returns_equipment", "Devuelve lo que le hayas puesto, al morir o al esquilarlo.");
        condition("returns_medallion", "Devuelve el medallón que le hayas puesto, al morir.");
        condition("capture_pet_amulet", use() + " un amuleto de mascota vacío en tu criatura domesticada.");
        condition("capture_fish_net", use() + " una red de pesca vacía sobre la criatura.");
        condition("capture_fish_net_tamed", use() + " una red de pesca vacía en tu criatura domesticada.");
        condition("capture_ghost", use() + " un amuleto fantasmal vacío en tu fantasma domesticado.");
        condition("capture_horse_ghost", use() + " un amuleto fantasmal vacío en tu caballo fantasma domesticado.");
        condition("capture_horse_bone",
                use() + " un amuleto de hueso vacío en tu caballo esqueleto domesticado (variantes 26-28).");
        condition("capture_horse_fairy", use() + " un amuleto de hada vacío en tu caballo hada domesticado.");
        condition("capture_horse_pegasus", use() + " un amuleto celestial vacío en tu pegaso domesticado.");
        condition("milking", use() + " " + pick("un cubo vacío", "una cubeta vacía", "un balde vacío")
                + " en una cabra hembra.");
        condition("zebra_record", "Dale un disco de música vanilla a una cebra.");
        condition("essence_light", use() + " esencia de luz en tu guiverno adulto que no sea madre.");
        condition("essence_darkness", use() + " esencia de oscuridad en tu escorpión mascota domesticado.");
    }

    private void config() {
        put(ID + ".configuration.title", "Configuración de Mo' Creatures");
        configFile(ID + ".common.toml", "Ajustes generales");
        configFile(ID + ".client.toml", "Ajustes del cliente");
        configFile(ID + ".spawner.toml", "Ajustes del generador de criaturas");

        // secciones
        option("global-settings", "Ajustes globales");
        option("creature-general-settings", "Ajustes de criaturas");
        option("water-mob-general-settings", "Ajustes de criaturas acuáticas");
        option("monster-general-settings", "Ajustes de monstruos");
        option("ownership-settings", "Ajustes de propiedad");
        option("egg-vendor-settings", "Ajustes del vendedor de huevos");
        option("entities", "Criaturas");
        option("integrations", "Integraciones");
        option("twilightforest", "Twilight Forest");
        option("allthemodium", "Allthemodium");
        option("overworld", "Superficie");
        option("nether", nether());
        option("end", "El End");
        option("wyvern_lair", "Guarida de guivernos");
        option("other", "Otras dimensiones");
        option("creature", "Animales");
        option("ambient", "Fauna ambiental");
        option("water_creature", "Criaturas acuáticas");
        option("monster", "Monstruos");
        option("underground", "Subterráneos");

        // cliente
        option("displayPetHealth", "Mostrar la salud de las mascotas");
        option("displayPetName", "Mostrar el nombre de las mascotas");
        option("displayPetIcons", "Mostrar los emoticonos de las mascotas");
        option("animateTextures", "Animar texturas");
        option("particleFX", "Densidad de partículas");

        // generales
        option("allowInstaSpawn", "Permitir la generación instantánea");
        option("debug", "Modo de depuración");
        option("forceDespawns", "Forzar la desaparición");
        option("minDespawnLightLevel", "Luz mínima para desaparecer");
        option("maxDespawnLightLevel", "Luz máxima para desaparecer");
        option("EasyBreeding", "Cría sencilla");
        option("ElephantBulldozer", "Los elefantes rompen bloques");
        option("ZebraChance", "Probabilidad de cebra");
        option("OstrichEggDropChance", "Probabilidad de huevo de avestruz");
        option("StaticBed", "Camas de gato fijas");
        option("StaticLitter", "Areneros fijos");
        option("AttackHorses", "Atacar caballos");
        option("AttackWolves", "Atacar lobos");
        option("EnableHunters", "Activar cazadores");
        option("DestroyDrops", "Destruir el botín de las presas");
        option("KillAllVillagers", "Las criaturas pueden matar aldeanos");
        option("RareItemDropChance", "Probabilidad de objeto raro");
        option("WyvernEggDropChance", "Probabilidad de huevo de guiverno");
        option("MotherWyvernEggDropChance", "Probabilidad de huevo de guiverno madre");
        option("AttackDolphins", "Atacar delfines");
        option("OgreStrength", "Fuerza de los ogros verdes");
        option("CaveOgreStrength", "Fuerza de los ogros de las cavernas");
        option("FireOgreStrength", "Fuerza de los ogros de fuego");
        option("OgreAttackRange", "Alcance de detección de los ogros");
        option("FireOgreChance", "Probabilidad de ogro de fuego");
        option("CaveOgreChance", "Probabilidad de ogro de las cavernas");
        option("golemDestroyBlocks", "Los gólems rompen bloques");
        option("maxTamedPerPlayer", "Máximo de mascotas por jugador");
        option("maxTamedPerOP", "Máximo de mascotas por operador");
        option("enableOwnership", "Activar la propiedad de mascotas");
        option("enableResetOwnerScroll", "Activar el pergamino de restablecer dueño");
        option("enableEggVendor", "Activar el vendedor de huevos");
        option("eggVendorSpawnDelay", "Intervalo de aparición del vendedor");
        option("eggVendorSpawnChance", "Probabilidad de aparición del vendedor");
        option("eggVendorDespawnDelay", "Permanencia del vendedor");

        // apariciones
        option("canspawn", "Puede aparecer");
        option("canSpawn", "Puede aparecer");
        option("frequency", "Frecuencia");
        option("minspawn", "Grupo mínimo");
        option("minSpawn", "Grupo mínimo");
        option("maxspawn", "Grupo máximo");
        option("maxSpawn", "Grupo máximo");
        option("maxchunk", "Máximo por chunk");
        option("maxChunk", "Máximo por chunk");
        option("type", "Tipo de aparición");
        option("biomes", "Biomas");
        option("minSpawnHeight", "Altura mínima");
        option("maxSpawnHeight", "Altura máxima");
        option("minLightLevel", "Luz mínima");
        option("maxLightLevel", "Luz máxima");
        option("opaqueBlock", "Bloque opaco debajo");
        option("spawnBlockBlacklist", "Bloques prohibidos");
        option("useCustomSpawner", "Usar el generador propio");
        option("replaceVanillaSpawner", "Reemplazar el generador vanilla");
        option("otherEntities", "Otras criaturas");
        option("worldGenCreatureSpawning", "Aparición al generar el mundo");
        option("killallUseLightLevel", "killall respeta el nivel de luz");
        option("killAllVillagers", "killall también mata aldeanos");
        option("enforceMaxSpawnLimits", "Imponer límites máximos");
        option("entityOverrides", "Cambios por criatura");
        option("netherFortressSpawns", "Apariciones en fortalezas del " + nether());
        option("witchHutSpawns", "Apariciones en cabañas de bruja");
        option("spawnTickRate", "Ticks entre intentos");
        option("spawnCap", "Límite de criaturas");
        option("mobSpawnRange", "Radio de aparición en chunks");
        option("chunkGenSpawnChance", "Probabilidad al generar chunks");
        option("shouldSeeSky", "Cielo visible");
        option("spawnAnimals", "Aparición de animales");
        option("spawnMonsters", "Aparición de monstruos");
    }

    private void configFile(String file, String name) {
        String key = ID + ".configuration.section." + file;
        put(key, name);
        put(key + ".title", name);
    }
}
