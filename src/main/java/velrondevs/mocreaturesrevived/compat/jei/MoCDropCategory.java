package velrondevs.mocreaturesrevived.compat.jei;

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
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import velrondevs.mocreaturesrevived.MoCreaturesRevived;
import velrondevs.mocreaturesrevived.registry.MoCItems;

/** Qué criatura suelta cada objeto, cuánto y con qué condiciones. */
class MoCDropCategory implements IRecipeCategory<MoCDropRecipe> {

    static final RecipeType<MoCDropRecipe> TYPE = RecipeType.create(MoCreaturesRevived.MOD_ID, "drops", MoCDropRecipe.class);

    private static final int WIDTH = 170;
    private static final int HEIGHT = 62;
    private static final int TEXT_X = 24;

    private final IDrawable icon;

    MoCDropCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(MoCItems.bigcatclaw.get()));
    }

    @Override
    public RecipeType<MoCDropRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei." + MoCreaturesRevived.MOD_ID + ".drops.title");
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
    public void setRecipe(IRecipeLayoutBuilder builder, MoCDropRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.OUTPUT, 2, 2).setStandardSlotBackground().addItemStack(recipe.item());
        // para que "usos" (U) sobre el objeto también encuentre la página
        builder.addInvisibleIngredients(RecipeIngredientRole.INPUT).addItemStack(recipe.item());
        if (!recipe.mobEgg().isEmpty()) {
            builder.addSlot(RecipeIngredientRole.INPUT, 2, 24).setStandardSlotBackground().addItemStack(recipe.mobEgg());
        }
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, MoCDropRecipe recipe, IFocusGroup focuses) {
        builder.addScrollBoxWidget(WIDTH - TEXT_X, HEIGHT - 23, TEXT_X, 23).setContents(recipe.conditions());
    }

    @Override
    public void draw(MoCDropRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        Font font = Minecraft.getInstance().font;
        graphics.drawString(font, recipe.mobName(), TEXT_X, 2, 0xFF202020, false);
        graphics.drawString(font, recipe.count(), TEXT_X, 12, 0xFF404040, false);
        graphics.drawString(font, recipe.chance(), TEXT_X + font.width(recipe.count()) + 8, 12, 0xFF404040, false);
    }
}
