package velrondevs.mocreaturesrevived.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.datamap.MoCDropData;
import velrondevs.mocreaturesrevived.item.MoCItemEgg;
import velrondevs.mocreaturesrevived.registry.MoCDataMaps;
import velrondevs.mocreaturesrevived.registry.MoCItems;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Integración opcional con JEI: solo se carga si JEI está instalado. */
@JeiPlugin
public class MoCJeiPlugin implements IModPlugin {

    private static final String PREFIX = "jei." + MoCreaturesRevived.MOD_ID + ".";

    @Override
    public ResourceLocation getPluginUid() {
        return MoCreaturesRevived.id("jei");
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        // cada variante de huevo es un ingrediente distinto
        registration.registerSubtypeInterpreter(MoCItems.mocegg.get(), new ISubtypeInterpreter<ItemStack>() {
            @Override
            public Object getSubtypeData(ItemStack stack, UidContext context) {
                return MoCItemEgg.getEggType(stack);
            }

            @Override
            public String getLegacyStringSubtypeInfo(ItemStack stack, UidContext context) {
                return String.valueOf(MoCItemEgg.getEggType(stack));
            }
        });
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(
                new MoCSpawnCategory(registration.getJeiHelpers().getGuiHelper()),
                new MoCDropCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        registration.addRecipes(MoCSpawnCategory.TYPE, MoCSpawnInfo.recipes(level));
        registration.addRecipes(MoCDropCategory.TYPE, drops());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalysts(MoCSpawnCategory.TYPE, MoCItems.whip.get(), MoCItems.staffPortal.get());
        registration.addRecipeCatalysts(MoCDropCategory.TYPE, MoCItems.petfood.get(), MoCItems.sugarlump.get());
    }

    /** Páginas de botín a partir del data map sincronizado. */
    private static List<MoCDropRecipe> drops() {
        List<MoCDropRecipe> recipes = new ArrayList<>();
        for (EntityType<?> type : MoCJeiEggs.creatures()) {
            MoCDropData data = BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(type).getData(MoCDataMaps.DROPS);
            if (data == null) {
                continue;
            }
            ItemStack egg = MoCJeiEggs.spawnEgg(type);
            if (egg.isEmpty()) {
                List<ItemStack> hatch = MoCJeiEggs.hatchEggs(type);
                egg = hatch.isEmpty() ? ItemStack.EMPTY : hatch.getFirst();
            }
            for (MoCDropData.Drop drop : data.drops()) {
                recipes.add(recipe(type, egg, drop));
            }
        }
        // juntas las páginas de un mismo objeto
        recipes.sort(Comparator.comparing((MoCDropRecipe recipe) -> BuiltInRegistries.ITEM.getKey(recipe.item().getItem()))
                .thenComparingInt(recipe -> MoCItemEgg.getEggType(recipe.item())));
        return recipes;
    }

    private static MoCDropRecipe recipe(EntityType<?> type, ItemStack egg, MoCDropData.Drop drop) {
        String count = drop.min() == drop.max() ? String.valueOf(drop.min()) : drop.min() + "-" + drop.max();
        List<FormattedText> conditions = new ArrayList<>();
        for (String condition : drop.conditions()) {
            conditions.add(Component.translatable(PREFIX + "condition." + condition));
        }
        return new MoCDropRecipe(type.getDescription(), egg, drop.stack(),
                Component.translatable(PREFIX + "drop.count", count),
                Component.translatable(PREFIX + "drop.chance", percent(drop.effectiveChance())),
                conditions);
    }

    private static String percent(float chance) {
        float value = chance * 100.0F;
        return value == Math.round(value) ? Math.round(value) + "%" : String.format(Locale.ROOT, "%.1f%%", value);
    }
}
