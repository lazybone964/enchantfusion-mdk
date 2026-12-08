package com.lazybones.enchantfusion.compat.jei;

import com.lazybones.enchantfusion.EnchantFusion;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * JEI 插件入口。只注册一个"附魔融合"分类，配方全部从模组自己的数据和代码分支里整理。
 *
 * <p>因为这里只用到 JEI 的 API，所以 build.gradle 里是 compileOnly：
 * 玩家没装 JEI 时这个类根本不会被加载，模组照常工作。
 */
@JeiPlugin
public class EnchantFusionJeiPlugin implements IModPlugin {

    private static final ResourceLocation UID = ResourceLocation.parse(EnchantFusion.MOD_ID + ":jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(
                new FusionRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        try {
            registration.addRecipes(FusionRecipeCategory.TYPE, FusionJeiRecipes.build());
        } catch (Exception e) {
            // 配方整理出问题就只是不显示，不要把 JEI 整个拖崩
            EnchantFusion.LOGGER.error("Failed to build JEI fusion recipes", e);
        }
        registerMediumInfo(registration);
    }

    /**
     * 三个介质在 JEI 里右键能查到用法。
     * 文案直接复用物品 tooltip 的键，只维护一份，不会出现"工具提示和 JEI 说的不一样"。
     */
    private void registerMediumInfo(IRecipeRegistration registration) {
        try {
            registration.addIngredientInfo(new ItemStack(EnchantFusion.FUSION_MEDIUM.get()),
                    VanillaTypes.ITEM_STACK, mediumInfo("fusion_medium"));
            registration.addIngredientInfo(new ItemStack(EnchantFusion.COPY_MEDIUM.get()),
                    VanillaTypes.ITEM_STACK, mediumInfo("copy_medium"));
            registration.addIngredientInfo(new ItemStack(EnchantFusion.DECOMPOSE_MEDIUM.get()),
                    VanillaTypes.ITEM_STACK, mediumInfo("decompose_medium"));
        } catch (Exception e) {
            EnchantFusion.LOGGER.error("Failed to register JEI medium info", e);
        }
    }

    private static Component[] mediumInfo(String id) {
        return new Component[]{
                Component.translatable("tooltip.enchantfusion." + id)
                        .withStyle(ChatFormatting.GRAY),
                Component.translatable("tooltip.enchantfusion." + id + ".hint")
                        .withStyle(ChatFormatting.DARK_GRAY),
                Component.translatable("jei.enchantfusion.info.common")
                        .withStyle(ChatFormatting.DARK_GRAY)
        };
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(Items.ANVIL), FusionRecipeCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(Items.CHIPPED_ANVIL), FusionRecipeCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(Items.DAMAGED_ANVIL), FusionRecipeCategory.TYPE);
    }
}