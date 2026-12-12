package velrondevs.mocreaturesrevived.compat.jei;

import com.mojang.math.Axis;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.registry.MoCItems;

import java.util.ArrayList;
import java.util.List;

/** Dónde y cuándo aparece cada criatura. */
class MoCSpawnCategory implements IRecipeCategory<MoCSpawnRecipe> {

    static final RecipeType<MoCSpawnRecipe> TYPE = RecipeType.create(MoCreaturesRevived.MOD_ID, "spawn", MoCSpawnRecipe.class);

    private static final int WIDTH = 176;
    private static final int HEIGHT = 130;
    private static final int TEXT_X = 50;
    private static final int TEXT_Y = 12;

    private final IDrawable icon;

    MoCSpawnCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(MoCItems.whip.get()));
    }

    @Override
    public RecipeType<MoCSpawnRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei." + MoCreaturesRevived.MOD_ID + ".spawn.title");
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public IDrawable getIcon() {
        return this.icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, MoCSpawnRecipe recipe, IFocusGroup focuses) {
        // los huevos son "resultado" (R) e ingrediente oculto (U) de la página
        List<ItemStack> all = new ArrayList<>(recipe.hatchEggs());
        int x = 4;
        if (!recipe.spawnEgg().isEmpty()) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, x, 66).setStandardSlotBackground().addItemStack(recipe.spawnEgg());
            all.add(recipe.spawnEgg());
            x += 20;
        }
        if (!recipe.hatchEggs().isEmpty()) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, x, 66).setStandardSlotBackground().addItemStacks(recipe.hatchEggs());
        }
        builder.addInvisibleIngredients(RecipeIngredientRole.INPUT).addItemStacks(all);
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, MoCSpawnRecipe recipe, IFocusGroup focuses) {
        builder.addScrollBoxWidget(WIDTH - TEXT_X, HEIGHT - TEXT_Y, TEXT_X, TEXT_Y).setContents(recipe.text());
    }

    @Override
    public void draw(MoCSpawnRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        graphics.drawString(Minecraft.getInstance().font, recipe.name(), 2, 1, 0xFF202020, false);
        LivingEntity entity = recipe.entity();
        if (entity != null) {
            float size = Math.max(entity.getBbHeight(), entity.getBbWidth() * 1.5F);
            float scale = Math.min(32.0F, 40.0F / size);
            Quaternionf pose = Axis.ZP.rotationDegrees(180.0F).mul(Axis.XP.rotationDegrees(-10.0F));
            InventoryScreen.renderEntityInInventory(graphics, 24.0F, 37.0F, scale,
                    new Vector3f(0.0F, entity.getBbHeight() / 2.0F, 0.0F), pose, null, entity);
        }
    }

    @Override
    public ResourceLocation getRegistryName(MoCSpawnRecipe recipe) {
        return recipe.id();
    }
}
