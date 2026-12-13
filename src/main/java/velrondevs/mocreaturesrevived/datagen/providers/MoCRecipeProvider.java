package velrondevs.mocreaturesrevived.datagen.providers;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.registry.MoCBlocks;
import velrondevs.mocreaturesrevived.registry.MoCItems;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/** Recetas originales; cada una conserva el nombre de su archivo en 1.12.2. */
public class MoCRecipeProvider extends RecipeProvider {

    private MoCRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }

    @Override
    protected void buildRecipes() {
        amulets(this.output);
        armors(this.output);
        elephant(this.output);
        misc(this.output);
        weapons(this.output);
        smelting(this.output);
    }

    private static ResourceKey<Recipe<?>> key(String name) {
        return ResourceKey.create(Registries.RECIPE, MoCreaturesRevived.id(name));
    }

    /** Proveedor que entrega las recetas al datagen. */
    public static final class Runner extends RecipeProvider.Runner {

        public Runner(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, registries);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
            return new MoCRecipeProvider(registries, output);
        }

        @Override
        public String getName() {
            return "Mo' Creatures Recipes";
        }
    }

    private void amulets(RecipeOutput out) {
        amulet(out, "amulet_bone", "", MoCItems.amuletbone.get(), Items.BONE, Items.ENDER_PEARL);
        amulet(out, "amulet_ghost", "", MoCItems.amuletghost.get(), Items.BONE, Items.GHAST_TEAR);
        amulet(out, "amulet_fairy", "amuletfairy", MoCItems.amuletfairy.get(), Items.BLAZE_POWDER, MoCItems.unicornhorn.get());
        amulet(out, "amulet_fairy_1", "amuletfairy", MoCItems.amuletfairy.get(), Items.BLAZE_POWDER, MoCItems.unicornhorn.get());
        amulet(out, "amulet_pegasus", "", MoCItems.amuletpegasus.get(), Items.BLAZE_POWDER, Items.DIAMOND);
        shaped(out, "pet_amulet", "", MoCItems.petamulet.get(), 1, new String[] {"X X", " # ", "X X"},
                'X', Items.GOLD_NUGGET, '#', Items.DIAMOND);
        shaped(out, "fishnet", "", MoCItems.fishnet.get(), 1, new String[] {" # ", "X#X", "#X#"},
                'X', MoCItems.sharkteeth.get(), '#', Items.STRING);
    }

    private void amulet(RecipeOutput out, String name, String group, Item result, ItemLike corner, ItemLike center) {
        shaped(out, name, group, result, 1, new String[] {"#X#", "XZX", "#X#"},
                'X', Items.GOLD_NUGGET, '#', corner, 'Z', center);
    }

    private void armors(RecipeOutput out) {
        armorSet(out, "chainmail", "", MoCItems.sharkteeth.get(), Items.CHAINMAIL_HELMET, Items.CHAINMAIL_CHESTPLATE,
                Items.CHAINMAIL_LEGGINGS, Items.CHAINMAIL_BOOTS);
        armorSet(out, "fur", "", MoCItems.fur.get(), MoCItems.helmetFur.get(), MoCItems.chestFur.get(),
                MoCItems.legsFur.get(), MoCItems.bootsFur.get());
        armorSet(out, "hide", "", MoCItems.animalHide.get(), MoCItems.helmetHide.get(), MoCItems.chestHide.get(),
                MoCItems.legsHide.get(), MoCItems.bootsHide.get());
        armorSet(out, "reptile", "", MoCItems.hideCroc.get(), MoCItems.helmetCroc.get(), MoCItems.plateCroc.get(),
                MoCItems.legsCroc.get(), MoCItems.bootsCroc.get());
        armorSet(out, "scorp", "_dirt", MoCItems.chitin.get(), MoCItems.scorpHelmetDirt.get(),
                MoCItems.scorpPlateDirt.get(), MoCItems.scorpLegsDirt.get(), MoCItems.scorpBootsDirt.get());
        armorSet(out, "scorp", "_cave", MoCItems.chitinCave.get(), MoCItems.scorpHelmetCave.get(),
                MoCItems.scorpPlateCave.get(), MoCItems.scorpLegsCave.get(), MoCItems.scorpBootsCave.get());
        armorSet(out, "scorp", "_frost", MoCItems.chitinFrost.get(), MoCItems.scorpHelmetFrost.get(),
                MoCItems.scorpPlateFrost.get(), MoCItems.scorpLegsFrost.get(), MoCItems.scorpBootsFrost.get());
        armorSet(out, "scorp", "_nether", MoCItems.chitinNether.get(), MoCItems.scorpHelmetNether.get(),
                MoCItems.scorpPlateNether.get(), MoCItems.scorpLegsNether.get(), MoCItems.scorpBootsNether.get());
    }

    /**
     * Las cuatro piezas de una armadura. Los nombres siguen los del original:
     * {@code fur_chest}, {@code reptile_chest} o {@code scorp_plate_dirt}.
     */
    private void armorSet(RecipeOutput out, String set, String suffix, ItemLike material, Item helmet, Item chest,
                          Item legs, Item boots) {
        boolean scorpion = !suffix.isEmpty();
        shaped(out, set + "_helmet" + suffix, "", helmet, 1, new String[] {"XXX", "X X"}, 'X', material);
        shaped(out, set + (scorpion ? "_plate" : "_chest") + suffix, "", chest, 1, new String[] {"X X", "XXX", "XXX"},
                'X', material);
        shaped(out, set + "_legs" + suffix, "", legs, 1, new String[] {"XXX", "X X", "X X"}, 'X', material);
        shaped(out, set + "_boots" + suffix, "", boots, 1, new String[] {"X X", "X X"}, 'X', material);
    }

    private void elephant(RecipeOutput out) {
        shaped(out, "elephant_chest", "", MoCItems.elephantChest.get(), 1, new String[] {" X ", "#R#", " X "},
                'X', Items.WOOL.white(), '#', Items.CHEST, 'R', MoCItems.animalHide.get());
        shaped(out, "elephant_garment", "", MoCItems.elephantGarment.get(), 1, new String[] {"PYS", "RMR", "X#X"},
                'X', Items.WOOL.blue(), '#', Items.WOOL.yellow(), 'R', Items.WOOL.red(), 'M', MoCItems.medallion.get(),
                'P', Items.DYE.pink(), 'Y', Items.DYE.yellow(), 'S', Items.DYE.lime());
        shaped(out, "elephant_harness", "", MoCItems.elephantHarness.get(), 1, new String[] {"X#X", "R#R", "X#X"},
                'X', MoCItems.animalHide.get(), '#', Items.WOOL.white(), 'R', Items.IRON_INGOT);
        shaped(out, "elephant_howdah", "", MoCItems.elephantHowdah.get(), 1, new String[] {"XRX", "R#R", "XRX"},
                'X', Items.STICK, '#', Items.WOOL.yellow(), 'R', Items.WOOL.red());
        shaped(out, "mammoth_platform", "", MoCItems.mammothPlatform.get(), 1, new String[] {"XRX", "###", "XRX"},
                'X', Items.OAK_LOG, '#', Items.LEAD, 'R', Items.OAK_PLANKS);
    }

    private void misc(RecipeOutput out) {
        essence(out, "essence_of_darkness", MoCItems.essencedarkness.get(), Items.ENDER_PEARL,
                MoCItems.heartdarkness.get(), Items.GLASS_BOTTLE);
        essence(out, "essence_of_fire", MoCItems.essencefire.get(), Items.BLAZE_POWDER, MoCItems.heartfire.get(),
                Items.GLASS_BOTTLE);
        essence(out, "essence_of_light", MoCItems.essencelight.get(), MoCItems.essenceundead.get(),
                MoCItems.essencefire.get(), MoCItems.essencedarkness.get());
        essence(out, "essence_of_undead", MoCItems.essenceundead.get(), Items.ROTTEN_FLESH,
                MoCItems.heartundead.get(), Items.GLASS_BOTTLE);
        shaped(out, "haystack", "", MoCItems.haystack.get(), 1, new String[] {"XXX", "XXX"}, 'X', Items.WHEAT);
        shaped(out, "horse_armor_crystal", "", MoCItems.horsearmorcrystal.get(), 1, new String[] {"  X", "#X#", "X#X"},
                'X', Items.DIAMOND, '#', Items.GLASS);
        shaped(out, "horse_saddle", "saddle", MoCItems.horsesaddle.get(), 1, new String[] {"XXX", "X#X", "# #"},
                'X', Items.LEATHER, '#', Items.IRON_INGOT);
        shaped(out, "horse_saddle_1", "saddle", MoCItems.horsesaddle.get(), 1, new String[] {" X ", " # "},
                'X', Items.SADDLE, '#', Items.IRON_INGOT);
        for (int i = 0; i < 16; i++) {
            DyeColor color = DyeColor.byId(i);
            String name = color == DyeColor.LIGHT_GRAY ? "silver" : color.getName();
            Item wool = BuiltInRegistries.ITEM.getValue(
                    Identifier.withDefaultNamespace(color.getName() + "_wool"));
            shaped(out, "kittybed_" + name, "kittybed", MoCItems.kittybed[i].get(), 1, new String[] {"#X#", "X X", "# Z"},
                    'X', Items.OAK_PLANKS, '#', wool, 'Z', Items.IRON_INGOT);
        }
        shaped(out, "kittylitter", "", MoCItems.litterbox.get(), 1, new String[] {"XXX", "X#X", "XXX"},
                'X', Items.OAK_PLANKS, '#', Items.SAND);
        shaped(out, "medallion", "", MoCItems.medallion.get(), 1, new String[] {"# #", " X "},
                '#', Items.LEATHER, 'X', Items.GOLD_INGOT);
        shaped(out, "rat_burger", "", MoCItems.ratBurger.get(), 1, new String[] {"SX ", "R#R", " X "},
                'X', Items.BREAD, '#', MoCItems.ratCooked.get(), 'R', Items.WHEAT_SEEDS, 'S', Items.PUMPKIN_SEEDS);
        shaped(out, "staff_portal", "", MoCItems.staffPortal.get(), 1, new String[] {"  X", " # ", "Z  "},
                'X', Items.ENDER_EYE, '#', MoCItems.unicornhorn.get(), 'Z', Items.BLAZE_ROD);
        shaped(out, "staff_portal_1", "", MoCItems.staffPortal.get(), 1, new String[] {"  X", " # ", "Z  "},
                'X', Items.ENDER_EYE, '#', MoCItems.essencelight.get(), 'Z', Items.BLAZE_ROD);
        shaped(out, "sugar_lump", "", MoCItems.sugarlump.get(), 1, new String[] {"XX", "XX"}, 'X', Items.SUGAR);
        shaped(out, "woolball", "", MoCItems.woolball.get(), 1, new String[] {" X ", "X X", " X "}, 'X', Items.STRING);

        shapeless(out, "pet_food", "", MoCItems.petfood.get(), 4, Items.COD, Items.PORKCHOP);
        shapeless(out, "turtle_soup", "", MoCItems.turtlesoup.get(), 1, MoCItems.turtleraw.get(), Items.BOWL);
        shapeless(out, "scroll_of_freedom", "scrolloffreedom", MoCItems.scrollFreedom.get(), 1,
                Items.PAPER, Items.FEATHER, Items.REDSTONE);
        shapeless(out, "scroll_of_freedom_1", "scrolloffreedom", MoCItems.scrollFreedom.get(), 1,
                MoCItems.scrollOfSale.get(), Items.REDSTONE);
        shapeless(out, "scroll_of_sale", "", MoCItems.scrollOfSale.get(), 1, Items.PAPER, Items.FEATHER);
        shapeless(out, "ogre_lair_planks", "", MoCBlocks.mocPlankOgre.get(), 4, MoCBlocks.mocLogOgre.get());
        shapeless(out, "wyvern_lair_planks", "", MoCBlocks.mocPlank.get(), 4, MoCBlocks.mocLog.get());
        shapeless(out, "vanilla_bone_meal", "", Items.BONE_MEAL, 1, MoCItems.sharkteeth.get());
        shapeless(out, "vanilla_leather", "", Items.LEATHER, 1, MoCItems.animalHide.get());
        shapeless(out, "vanilla_wheat", "", Items.WHEAT, 6, MoCItems.haystack.get());
        shapeless(out, "vanilla_wool", "", Items.WOOL.white(), 1, MoCItems.fur.get());
    }

    private void essence(RecipeOutput out, String name, Item result, ItemLike top, ItemLike middle, ItemLike bottom) {
        shaped(out, name, "", result, 1, new String[] {" X ", " Y ", " Z "}, 'X', top, 'Y', middle, 'Z', bottom);
    }

    private void weapons(RecipeOutput out) {
        sting(out, "scorp_sword_cave", MoCItems.scorpSwordCave.get(), MoCItems.scorpStingCave.get());
        sting(out, "scorp_sword_dirt", MoCItems.scorpSwordDirt.get(), MoCItems.scorpStingDirt.get());
        sting(out, "scorp_sword_frost", MoCItems.scorpSwordFrost.get(), MoCItems.scorpStingFrost.get());
        sting(out, "scorp_sword_nether", MoCItems.scorpSwordNether.get(), MoCItems.scorpStingNether.get());
        shaped(out, "shark_sword", "", MoCItems.sharksword.get(), 1, new String[] {"#X#", "#X#", " X "},
                'X', Items.STICK, '#', MoCItems.sharkteeth.get());
        tusks(out, "tusk_wood", MoCItems.tusksWood.get(), Items.OAK_PLANKS);
        tusks(out, "tusk_iron", MoCItems.tusksIron.get(), Items.IRON_INGOT);
        tusks(out, "tusk_diamond", MoCItems.tusksDiamond.get(), Items.DIAMOND);
        shaped(out, "whip", "", MoCItems.whip.get(), 1, new String[] {"#X#", "X X", "# Z"},
                'X', Items.LEATHER, '#', MoCItems.bigcatclaw.get(), 'Z', Items.IRON_INGOT);
    }

    private void sting(RecipeOutput out, String name, Item sword, Item sting) {
        shapeless(out, name, "", sword, 1, Items.DIAMOND_SWORD, sting, sting, sting);
    }

    private void tusks(RecipeOutput out, String name, Item result, ItemLike material) {
        shaped(out, name, "", result, 1, new String[] {"X  ", "X# ", "XXX"}, 'X', material, '#', Items.LEAD);
    }

    private void smelting(RecipeOutput out) {
        smelt(out, "crabcooked", MoCItems.crabraw.get(), MoCItems.crabcooked.get());
        smelt(out, "ratcooked", MoCItems.ratRaw.get(), MoCItems.ratCooked.get());
        smelt(out, "ostrichcooked", MoCItems.ostrichraw.get(), MoCItems.ostrichcooked.get());
        smelt(out, "turkeycooked", MoCItems.rawTurkey.get(), MoCItems.cookedTurkey.get());
        smelt(out, "omelet_from_mocegg", MoCItems.mocegg.get(), MoCItems.omelet.get());
        smelt(out, "omelet_from_egg", Items.EGG, MoCItems.omelet.get());
    }

    private void smelt(RecipeOutput out, String name, ItemLike input, Item result) {
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(input), RecipeCategory.FOOD, CookingBookCategory.FOOD, result, 0.0F, 200)
                .unlockedBy("has_ingredient", has(input))
                .save(out, key(name));
    }

    /** {@code keys}: pares de carácter e ingrediente. */
    private void shaped(RecipeOutput out, String name, String group, ItemLike result, int count, String[] pattern,
                        Object... keys) {
        ShapedRecipeBuilder builder = shaped(RecipeCategory.MISC, result, count);
        for (String row : pattern) {
            builder.pattern(row);
        }
        List<ItemLike> ingredients = new ArrayList<>();
        for (int i = 0; i < keys.length; i += 2) {
            ItemLike ingredient = (ItemLike) keys[i + 1];
            builder.define((Character) keys[i], ingredient);
            ingredients.add(ingredient);
        }
        if (!group.isEmpty()) {
            builder.group(MoCreaturesRevived.MOD_ID + ":" + group);
        }
        ItemLike unlock = distinctive(ingredients);
        builder.unlockedBy("has_ingredient", has(unlock)).save(out, key(name));
    }

    private void shapeless(RecipeOutput out, String name, String group, ItemLike result, int count, ItemLike... inputs) {
        ShapelessRecipeBuilder builder = shapeless(RecipeCategory.MISC, result, count);
        for (ItemLike input : inputs) {
            builder.requires(input);
        }
        if (!group.isEmpty()) {
            builder.group(MoCreaturesRevived.MOD_ID + ":" + group);
        }
        builder.unlockedBy("has_ingredient", has(distinctive(List.of(inputs))))
                .save(out, key(name));
    }

    /** El primer ingrediente del mod (desbloquea la receta); si no hay, el primero. */
    private static ItemLike distinctive(List<ItemLike> ingredients) {
        for (ItemLike ingredient : ingredients) {
            if (BuiltInRegistries.ITEM.getKey(ingredient.asItem()).getNamespace().equals(MoCreaturesRevived.MOD_ID)) {
                return ingredient;
            }
        }
        return ingredients.get(0);
    }
}
