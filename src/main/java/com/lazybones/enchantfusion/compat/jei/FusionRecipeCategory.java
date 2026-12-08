package com.lazybones.enchantfusion.compat.jei;

import com.lazybones.enchantfusion.EnchantFusion;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * JEI 里的"附魔融合"页：左槽一本书、右槽材料、右边产物，底下写要几级经验。
 */
public class FusionRecipeCategory implements IRecipeCategory<FusionJeiRecipe> {

    public static final RecipeType<FusionJeiRecipe> TYPE =
            RecipeType.create(EnchantFusion.MOD_ID, "fusion", FusionJeiRecipe.class);

    private static final int WIDTH = 96;
    private static final int HEIGHT = 40;

    private final IDrawable background;
    private final IDrawable icon;

    public FusionRecipeCategory(IGuiHelper guiHelper) {
        this.background = guiHelper.createBlankDrawable(WIDTH, HEIGHT);
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(EnchantFusion.FUSION_MEDIUM.get()));
    }

    @Override
    public RecipeType<FusionJeiRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.enchantfusion.fusion");
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, FusionJeiRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 1, 1).addItemStack(recipe.input());
        builder.addSlot(RecipeIngredientRole.INPUT, 21, 1).addItemStacks(recipe.catalysts());
        builder.addSlot(RecipeIngredientRole.OUTPUT, 65, 1).addItemStack(recipe.output());
    }

    @Override
    public void draw(FusionJeiRecipe recipe, IRecipeSlotsView slots, GuiGraphics guiGraphics,
                    double mouseX, double mouseY) {
        if (recipe.cost() > 0) {
            guiGraphics.drawString(Minecraft.getInstance().font,
                    Component.translatable("jei.enchantfusion.cost", recipe.cost()),
                    1, 25, 0x404040, false);
        }
    }
}