package velrondevs.mocreaturesrevived.datamap;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import velrondevs.mocreaturesrevived.datamap.MoCDropData.Drop;
import velrondevs.mocreaturesrevived.datamap.MoCDropData.Factor;
import velrondevs.mocreaturesrevived.registry.MoCEntityTypes;
import velrondevs.mocreaturesrevived.registry.MoCItems;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Contenido del data map de botín para el datagen. Refleja {@code MoCEntityLootProvider} y el botín hecho en
 * código ({@code dropCustomDeathLoot}, {@code dropMyStuff}, huevos, amuletos e interacciones): si se cambia
 * alguno de ellos hay que cambiar también esto.
 */
public final class MoCDropDefaults {

    private static final String LOOTING = "looting";

    private final Map<EntityType<?>, List<Drop>> drops = new LinkedHashMap<>();

    private MoCDropDefaults() {
    }

    public static Map<EntityType<?>, List<Drop>> build() {
        MoCDropDefaults table = new MoCDropDefaults();
        table.lootTables();
        table.fish();
        table.monsters();
        table.mounts();
        table.reptiles();
        table.equipment();
        table.amulets();
        table.interactions();
        return table.drops;
    }

    private void add(EntityType<?> type, ItemLike item, int min, int max, float chance, List<Factor> factors,
                     Optional<Integer> eggType, String... conditions) {
        this.drops.computeIfAbsent(type, key -> new ArrayList<>())
                .add(new Drop(item.asItem(), min, max, chance, factors, eggType, List.of(conditions)));
    }

    private void add(EntityType<?> type, ItemLike item, int min, int max, float chance, String... conditions) {
        add(type, item, min, max, chance, List.of(), Optional.empty(), conditions);
    }

    private void factor(EntityType<?> type, ItemLike item, int min, int max, List<Factor> factors, String... conditions) {
        add(type, item, min, max, 1.0F, factors, Optional.empty(), conditions);
    }

    private void egg(EntityType<?> type, int eggType, int min, int max, float chance, List<Factor> factors,
                     String... conditions) {
        add(type, MoCItems.mocegg.get(), min, max, chance, factors, Optional.of(eggType), conditions);
    }

    /** De 0 a 2 unidades más el saqueo (loot tables). */
    private void table(ItemLike item, EntityType<?>... types) {
        for (EntityType<?> type : types) {
            add(type, item, 0, 2, 1.0F, LOOTING);
        }
    }

    private void lootTables() {
        table(MoCItems.animalHide.get(), MoCEntityTypes.BEAR.get(), MoCEntityTypes.GRIZZLY_BEAR.get(),
                MoCEntityTypes.POLAR_BEAR.get(), MoCEntityTypes.PANDA_BEAR.get(), MoCEntityTypes.ELEPHANT.get());
        table(MoCItems.bigcatclaw.get(), MoCEntityTypes.LION.get(), MoCEntityTypes.TIGER.get(),
                MoCEntityTypes.PANTHER.get(), MoCEntityTypes.LEOPARD.get(), MoCEntityTypes.LIGER.get(),
                MoCEntityTypes.LEOGER.get(), MoCEntityTypes.LIARD.get(), MoCEntityTypes.LITHER.get(),
                MoCEntityTypes.PANTHARD.get(), MoCEntityTypes.PANTHGER.get(), MoCEntityTypes.MANTICORE_PET.get());
        table(Items.FEATHER, MoCEntityTypes.BIRD.get(), MoCEntityTypes.DUCK.get());
        table(MoCItems.hideCroc.get(), MoCEntityTypes.CROCODILE.get());
        table(MoCItems.fur.get(), MoCEntityTypes.DEER.get(), MoCEntityTypes.FOX.get(), MoCEntityTypes.MOLE.get(),
                MoCEntityTypes.RACCOON.get(), MoCEntityTypes.WWOLF.get());
        table(Items.LEATHER, MoCEntityTypes.GOAT.get());
        table(Items.WHEAT_SEEDS, MoCEntityTypes.MOUSE.get());
        table(MoCItems.ratRaw.get(), MoCEntityTypes.RAT.get());
        table(Items.GUNPOWDER, MoCEntityTypes.WRAITH.get());
        table(Items.REDSTONE, MoCEntityTypes.FLAME_WRAITH.get());
        table(Items.DIAMOND, MoCEntityTypes.CAVE_OGRE.get());
        table(Items.OBSIDIAN, MoCEntityTypes.GREEN_OGRE.get());
        table(MoCItems.crabraw.get(), MoCEntityTypes.CRAB.get());
        table(Items.SLIME_BALL, MoCEntityTypes.MAGGOT.get(), MoCEntityTypes.SNAIL.get());
        table(Items.COD, MoCEntityTypes.DOLPHIN.get());

        add(MoCEntityTypes.BOAR.get(), Items.PORKCHOP, 0, 2, 0.5F, LOOTING);
        add(MoCEntityTypes.BOAR.get(), MoCItems.animalHide.get(), 0, 2, 0.5F, LOOTING);
        add(MoCEntityTypes.TURKEY.get(), MoCItems.rawTurkey.get(), 0, 2, 0.5F, LOOTING);
        add(MoCEntityTypes.TURKEY.get(), Items.FEATHER, 0, 2, 0.5F, LOOTING);
        add(MoCEntityTypes.SILVER_SKELETON.get(), MoCItems.silversword.get(), 0, 2, 0.1F, LOOTING);
        add(MoCEntityTypes.SILVER_SKELETON.get(), Items.BONE, 0, 2, 0.9F, LOOTING);
        add(MoCEntityTypes.JELLYFISH.get(), Items.SLIME_BALL, 0, 2, 0.5F, LOOTING);
    }

    private void fish() {
        // Fishy: el huevo es de su propia variante
        EntityType<?> fishy = MoCEntityTypes.FISHY.get();
        add(fishy, Items.COD, 1, 1, 0.7F);
        for (int variant = 1; variant <= 10; variant++) {
            egg(fishy, variant, 0, 1, 0.3F, List.of(), "egg_of_variant");
        }
        fishDrop(MoCEntityTypes.ANCHOVY.get(), 80);
        fishDrop(MoCEntityTypes.ANGELFISH.get(), 81);
        fishDrop(MoCEntityTypes.ANGLER.get(), 82);
        fishDrop(MoCEntityTypes.CLOWNFISH.get(), 83);
        fishDrop(MoCEntityTypes.GOLDFISH.get(), 84);
        fishDrop(MoCEntityTypes.HIPPOTANG.get(), 85);
        fishDrop(MoCEntityTypes.MANDERIN.get(), 86);
        fishDrop(MoCEntityTypes.SALMON.get(), 70);
        fishDrop(MoCEntityTypes.COD.get(), 71);
        fishDrop(MoCEntityTypes.BASS.get(), 72);
        fishDrop(MoCEntityTypes.PIRANHA.get(), 90);

        EntityType<?> shark = MoCEntityTypes.SHARK.get();
        add(shark, MoCItems.sharkteeth.get(), 1, 3, 0.9F);
        egg(shark, 11, 0, 2, 0.1F, List.of(), "not_peaceful", "age_over_150");
    }

    private void fishDrop(EntityType<?> type, int eggType) {
        add(type, Items.COD, 1, 1, 0.7F);
        egg(type, eggType, 0, 1, 0.3F, List.of());
    }

    private void monsters() {
        factor(MoCEntityTypes.FIRE_OGRE.get(), MoCItems.heartfire.get(), 0, 2, List.of(Factor.RARE), LOOTING);
        factor(MoCEntityTypes.HELLRAT.get(), Items.REDSTONE, 0, 2, List.of(Factor.NOT_RARE), LOOTING);

        EntityType<?> horse = MoCEntityTypes.HORSEMOB.get();
        add(horse, Items.BONE, 0, 2, 1.0F, "variant_skeleton", LOOTING);
        factor(horse, Items.ROTTEN_FLESH, 0, 2, List.of(Factor.NOT_RARE), "variant_undead", LOOTING);
        factor(horse, MoCItems.heartundead.get(), 0, 2, List.of(Factor.RARE), "variant_undead", LOOTING);
        factor(horse, MoCItems.heartdarkness.get(), 0, 2, List.of(Factor.BAT_RARE), "variant_bat", LOOTING);
        factor(horse, Items.LEATHER, 0, 2, List.of(Factor.NOT_BAT_RARE), "variant_bat", LOOTING);
        factor(horse, MoCItems.heartfire.get(), 0, 2, List.of(Factor.RARE), "variant_nightmare", "in_nether", LOOTING);
        factor(horse, Items.LEATHER, 0, 2, List.of(Factor.NOT_RARE), "variant_nightmare", LOOTING);

        // Mantícora: o huevo (raro) o quitina/aguijón de su variante
        EntityType<?> manticore = MoCEntityTypes.MANTICORE.get();
        String[] variants = {"variant_nether", "variant_cave", "variant_frost", "variant_dirt"};
        Item[] stings = {MoCItems.scorpStingNether.get(), MoCItems.scorpStingCave.get(), MoCItems.scorpStingFrost.get(),
                MoCItems.scorpStingDirt.get()};
        Item[] chitins = {MoCItems.chitinNether.get(), MoCItems.chitinCave.get(), MoCItems.chitinFrost.get(),
                MoCItems.chitin.get()};
        for (int i = 0; i < variants.length; i++) {
            egg(manticore, 62 + i, 1, 1, 1.0F, List.of(Factor.RARE), variants[i]);
            factor(manticore, stings[i], 0, 2, List.of(Factor.NOT_RARE, Factor.RARE), variants[i], LOOTING);
            factor(manticore, chitins[i], 0, 2, List.of(Factor.NOT_RARE, Factor.NOT_RARE), variants[i], LOOTING);
        }

        // Escorpión: solo si lo mata un jugador, 1 de cada 3 veces
        EntityType<?> scorpion = MoCEntityTypes.SCORPION.get();
        add(scorpion, Items.STRING, 1, 1, 1.0F / 3.0F, "young", "killed_by_player");
        scorpionDrop(scorpion, 1, MoCItems.scorpStingDirt.get(), MoCItems.chitin.get(), "variant_dirt");
        scorpionDrop(scorpion, 2, MoCItems.scorpStingCave.get(), MoCItems.chitinCave.get(), "variant_cave");
        scorpionDrop(scorpion, 3, MoCItems.scorpStingNether.get(), MoCItems.chitinNether.get(), "variant_nether");
        scorpionDrop(scorpion, 4, MoCItems.scorpStingFrost.get(), MoCItems.chitinFrost.get(), "variant_frost");

        // Hombre lobo: dos objetos, cada uno con su tirada de 12
        EntityType<?> werewolf = MoCEntityTypes.WEREWOLF.get();
        float one = 1.0F / 12.0F;
        for (Item tool : new Item[] {Items.WOODEN_SHOVEL, Items.WOODEN_AXE, Items.WOODEN_SWORD, Items.WOODEN_HOE,
                Items.WOODEN_PICKAXE}) {
            add(werewolf, tool, 1, 1, one, "human_form", "two_rolls");
        }
        add(werewolf, Items.STICK, 1, 1, 7.0F / 12.0F, "human_form", "two_rolls");
        for (Item tool : new Item[] {Items.IRON_HOE, Items.IRON_SHOVEL, Items.IRON_AXE, Items.IRON_PICKAXE,
                Items.IRON_SWORD, Items.STONE_HOE, Items.STONE_SHOVEL, Items.STONE_AXE, Items.STONE_PICKAXE,
                Items.STONE_SWORD}) {
            add(werewolf, tool, 1, 1, one, "wolf_form", "two_rolls");
        }
        add(werewolf, Items.GOLDEN_APPLE, 1, 1, 2.0F / 12.0F, "wolf_form", "two_rolls");

        // Ent: una sola cosa, de 4 a 15
        EntityType<?> ent = MoCEntityTypes.ENT.get();
        float third = 1.0F / 3.0F;
        add(ent, Items.OAK_LOG, 4, 15, third, "variant_oak");
        add(ent, Items.BIRCH_LOG, 4, 15, third, "variant_birch");
        add(ent, Items.STICK, 4, 15, third);
        add(ent, Items.OAK_SAPLING, 4, 15, third, "variant_oak");
        add(ent, Items.BIRCH_SAPLING, 4, 15, third, "variant_birch");
    }

    private void scorpionDrop(EntityType<?> type, int variant, Item sting, Item chitin, String variantKey) {
        float third = 1.0F / 3.0F;
        add(type, sting, 1, 1, third, List.of(Factor.RARE), Optional.empty(), variantKey, "adult", "killed_by_player");
        add(type, chitin, 1, 1, third, List.of(Factor.NOT_RARE), Optional.empty(), variantKey, "adult", "killed_by_player");
    }

    private void mounts() {
        EntityType<?> horse = MoCEntityTypes.WILDHORSE.get();
        add(horse, Items.LEATHER, 0, 2, 1.0F, "horse_leather", LOOTING);
        add(horse, Items.FEATHER, 0, 2, 1.0F, "variant_pegasus", LOOTING);
        add(horse, Items.BONE, 0, 2, 1.0F, "variant_skeleton", LOOTING);
        add(horse, Items.GHAST_TEAR, 0, 2, 1.0F, "variant_ghost", LOOTING);
        factor(horse, MoCItems.unicornhorn.get(), 0, 2, List.of(Factor.RARE), "variant_unicorn_fairy", LOOTING);
        factor(horse, MoCItems.heartfire.get(), 0, 2, List.of(Factor.RARE), "variant_nightmare", "in_nether", LOOTING);
        factor(horse, MoCItems.heartdarkness.get(), 0, 2, List.of(Factor.RARE), "variant_bat", LOOTING);
        factor(horse, MoCItems.heartundead.get(), 0, 2, List.of(Factor.RARE), "variant_undead", LOOTING);
        factor(horse, Items.ROTTEN_FLESH, 0, 2, List.of(Factor.NOT_RARE), "variant_undead", LOOTING);

        EntityType<?> ostrich = MoCEntityTypes.OSTRICH.get();
        add(ostrich, MoCItems.ostrichraw.get(), 0, 2, 1.0F, "ostrich_meat", LOOTING);
        factor(ostrich, MoCItems.unicornhorn.get(), 0, 2, List.of(Factor.RARE), "variant_unicorn", LOOTING);
        factor(ostrich, MoCItems.heartfire.get(), 0, 2, List.of(Factor.RARE), "variant_nether", LOOTING);
        factor(ostrich, MoCItems.heartdarkness.get(), 0, 2, List.of(Factor.RARE), "variant_dark", LOOTING);
        factor(ostrich, MoCItems.heartundead.get(), 0, 2, List.of(Factor.RARE), "variant_undead", LOOTING);
        factor(ostrich, Items.ROTTEN_FLESH, 0, 2, List.of(Factor.NOT_RARE), "variant_undead", LOOTING);
        // huevo puesto: se recoge del suelo convertido en huevo robado
        egg(ostrich, 31, 1, 1, 1.0F, List.of(Factor.OSTRICH_EGG), "laid_egg");

        // wyverns 1..12: la madre (5) usa su propia probabilidad
        EntityType<?> wyvern = MoCEntityTypes.WYVERN.get();
        for (int variant = 1; variant <= 12; variant++) {
            egg(wyvern, variant + 49, 1, 1, 1.0F,
                    List.of(variant == 5 ? Factor.MOTHER_WYVERN_EGG : Factor.WYVERN_EGG), "egg_of_variant");
        }
    }

    private void reptiles() {
        EntityType<?> turtle = MoCEntityTypes.TURTLE.get();
        add(turtle, MoCItems.turtleraw.get(), 0, 2, 1.0F, "turtle_unnamed", LOOTING);
        add(turtle, MoCItems.bo.get(), 0, 2, 1.0F, "named_donatello", LOOTING);
        add(turtle, MoCItems.katana.get(), 0, 2, 1.0F, "named_leonardo", LOOTING);
        add(turtle, MoCItems.sai.get(), 0, 2, 1.0F, "named_rafael", LOOTING);
        add(turtle, MoCItems.nunchaku.get(), 0, 2, 1.0F, "named_michelangelo", LOOTING);

        EntityType<?> komodo = MoCEntityTypes.KOMODO_DRAGON.get();
        egg(komodo, 33, 1, 2, 0.2F, List.of(), "komodo_adult");
        add(komodo, MoCItems.hideCroc.get(), 1, 1, 0.8F, "komodo_hide");

        EntityType<?> snake = MoCEntityTypes.SNAKE.get();
        for (int variant = 1; variant <= 8; variant++) {
            egg(snake, variant + 20, 0, 2, 1.0F, List.of(), "snake_adult", "egg_of_variant");
        }

        EntityType<?> pet = MoCEntityTypes.PET_SCORPION.get();
        add(pet, Items.STRING, 0, 2, 1.0F, "young", LOOTING);
        petScorpionDrop(pet, MoCItems.scorpStingDirt.get(), MoCItems.chitin.get(), "variant_dirt");
        petScorpionDrop(pet, MoCItems.scorpStingCave.get(), MoCItems.chitinCave.get(), "variant_cave");
        petScorpionDrop(pet, MoCItems.scorpStingNether.get(), MoCItems.chitinNether.get(), "variant_nether");
        petScorpionDrop(pet, MoCItems.scorpStingFrost.get(), MoCItems.chitinFrost.get(), "variant_frost");
        add(pet, Items.ROTTEN_FLESH, 0, 2, 1.0F, "variant_undead", "adult", LOOTING);
    }

    private void petScorpionDrop(EntityType<?> type, Item sting, Item chitin, String variantKey) {
        factor(type, sting, 0, 2, List.of(Factor.RARE), variantKey, "adult", LOOTING);
        factor(type, chitin, 0, 2, List.of(Factor.NOT_RARE), variantKey, "adult", LOOTING);
    }

    /** Lo que se le puso a la criatura y devuelve al morir o al usar tijeras. */
    private void equipment() {
        EntityType<?> horse = MoCEntityTypes.WILDHORSE.get();
        EntityType<?> wyvern = MoCEntityTypes.WYVERN.get();
        EntityType<?> elephant = MoCEntityTypes.ELEPHANT.get();
        EntityType<?> ostrich = MoCEntityTypes.OSTRICH.get();
        List<EntityType<?>> bears = List.of(MoCEntityTypes.BEAR.get(), MoCEntityTypes.GRIZZLY_BEAR.get(),
                MoCEntityTypes.POLAR_BEAR.get(), MoCEntityTypes.PANDA_BEAR.get());

        List<EntityType<?>> saddled = new ArrayList<>(bears);
        saddled.addAll(bigCats());
        saddled.addAll(List.of(MoCEntityTypes.KOMODO_DRAGON.get(), ostrich, wyvern, horse, MoCEntityTypes.PET_SCORPION.get()));
        for (EntityType<?> type : saddled) {
            returned(type, MoCItems.horsesaddle.get(), "returns_equipment");
        }

        List<EntityType<?>> chested = new ArrayList<>(bears);
        chested.addAll(bigCats());
        chested.addAll(List.of(ostrich, wyvern, horse));
        for (EntityType<?> type : chested) {
            returned(type, Items.CHEST, "returns_equipment");
        }

        for (EntityType<?> type : List.of(horse, wyvern)) {
            returned(type, Items.IRON_HORSE_ARMOR, "returns_equipment");
            returned(type, Items.GOLDEN_HORSE_ARMOR, "returns_equipment");
            returned(type, Items.DIAMOND_HORSE_ARMOR, "returns_equipment");
        }
        returned(horse, MoCItems.horsearmorcrystal.get(), "returns_equipment");

        returned(elephant, MoCItems.elephantHarness.get(), "returns_equipment");
        returned(elephant, MoCItems.elephantGarment.get(), "returns_equipment");
        returned(elephant, MoCItems.elephantHowdah.get(), "returns_equipment");
        returned(elephant, MoCItems.mammothPlatform.get(), "returns_equipment");
        returned(elephant, MoCItems.elephantChest.get(), "returns_equipment");
        returned(elephant, Items.CHEST, "returns_equipment");
        returned(elephant, MoCItems.tusksWood.get(), "returns_equipment");
        returned(elephant, MoCItems.tusksIron.get(), "returns_equipment");
        returned(elephant, MoCItems.tusksDiamond.get(), "returns_equipment");

        returned(MoCEntityTypes.KITTY.get(), MoCItems.medallion.get(), "returns_medallion");
        for (EntityType<?> type : bigCats()) {
            returned(type, MoCItems.medallion.get(), "returns_medallion");
        }
    }

    private void returned(EntityType<?> type, ItemLike item, String condition) {
        add(type, item, 1, 1, 1.0F, condition);
    }

    private static List<EntityType<?>> bigCats() {
        return List.of(MoCEntityTypes.LION.get(), MoCEntityTypes.TIGER.get(), MoCEntityTypes.PANTHER.get(),
                MoCEntityTypes.LEOPARD.get(), MoCEntityTypes.LIGER.get(), MoCEntityTypes.LEOGER.get(),
                MoCEntityTypes.LIARD.get(), MoCEntityTypes.LITHER.get(), MoCEntityTypes.PANTHARD.get(),
                MoCEntityTypes.PANTHGER.get(), MoCEntityTypes.MANTICORE_PET.get());
    }

    /** Amuletos y redes que se llenan al guardar a la criatura. */
    private void amulets() {
        List<EntityType<?>> pets = new ArrayList<>(bigCats());
        pets.addAll(List.of(MoCEntityTypes.BEAR.get(), MoCEntityTypes.GRIZZLY_BEAR.get(), MoCEntityTypes.POLAR_BEAR.get(),
                MoCEntityTypes.PANDA_BEAR.get(), MoCEntityTypes.BIRD.get(), MoCEntityTypes.BUNNY.get(),
                MoCEntityTypes.CROCODILE.get(), MoCEntityTypes.DEER.get(), MoCEntityTypes.ELEPHANT.get(),
                MoCEntityTypes.FOX.get(), MoCEntityTypes.GOAT.get(), MoCEntityTypes.KITTY.get(),
                MoCEntityTypes.KOMODO_DRAGON.get(), MoCEntityTypes.MOLE.get(), MoCEntityTypes.OSTRICH.get(),
                MoCEntityTypes.PET_SCORPION.get(), MoCEntityTypes.RACCOON.get(), MoCEntityTypes.SNAKE.get(),
                MoCEntityTypes.TURKEY.get(), MoCEntityTypes.TURTLE.get(), MoCEntityTypes.WYVERN.get(),
                MoCEntityTypes.WILDHORSE.get()));
        for (EntityType<?> type : pets) {
            returned(type, MoCItems.petamuletfull.get(), "capture_pet_amulet");
        }

        for (EntityType<?> type : List.of(MoCEntityTypes.CRAB.get(), MoCEntityTypes.FISHY.get(), MoCEntityTypes.ANCHOVY.get(),
                MoCEntityTypes.ANGELFISH.get(), MoCEntityTypes.ANGLER.get(), MoCEntityTypes.CLOWNFISH.get(),
                MoCEntityTypes.GOLDFISH.get(), MoCEntityTypes.HIPPOTANG.get(), MoCEntityTypes.MANDERIN.get(),
                MoCEntityTypes.PIRANHA.get(), MoCEntityTypes.SALMON.get(), MoCEntityTypes.COD.get(),
                MoCEntityTypes.BASS.get(), MoCEntityTypes.JELLYFISH.get(), MoCEntityTypes.MANTARAY.get(),
                MoCEntityTypes.STINGRAY.get())) {
            returned(type, MoCItems.fishnetfull.get(), "capture_fish_net");
        }
        for (EntityType<?> type : List.of(MoCEntityTypes.SHARK.get(), MoCEntityTypes.DOLPHIN.get())) {
            returned(type, MoCItems.fishnetfull.get(), "capture_fish_net_tamed");
        }

        for (EntityType<?> type : bigCats()) {
            returned(type, MoCItems.amuletghostfull.get(), "capture_ghost");
        }
        returned(MoCEntityTypes.WYVERN.get(), MoCItems.amuletghostfull.get(), "capture_ghost");

        EntityType<?> horse = MoCEntityTypes.WILDHORSE.get();
        returned(horse, MoCItems.amuletghostfull.get(), "capture_horse_ghost");
        returned(horse, MoCItems.amuletbonefull.get(), "capture_horse_bone");
        returned(horse, MoCItems.amuletfairyfull.get(), "capture_horse_fairy");
        returned(horse, MoCItems.amuletpegasusfull.get(), "capture_horse_pegasus");
    }

    /** Objetos que se consiguen interactuando. */
    private void interactions() {
        returned(MoCEntityTypes.GOAT.get(), Items.MILK_BUCKET, "milking");
        returned(MoCEntityTypes.WILDHORSE.get(), MoCItems.recordshuffle.get(), "zebra_record");
        EntityType<?> wyvern = MoCEntityTypes.WYVERN.get();
        for (int variant = 1; variant <= 4; variant++) {
            egg(wyvern, variant + 49, 1, 1, 1.0F, List.of(), "essence_light", "egg_of_variant");
        }
        EntityType<?> pet = MoCEntityTypes.PET_SCORPION.get();
        for (int variant = 1; variant <= 5; variant++) {
            egg(pet, variant + 40, 1, 1, 1.0F, List.of(), "essence_darkness", "egg_of_variant");
        }
    }
}
