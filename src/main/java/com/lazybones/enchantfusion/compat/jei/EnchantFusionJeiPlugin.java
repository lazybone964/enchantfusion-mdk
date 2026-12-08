package com.lazybones.enchantfusion.compat.jei;

import com.lazybones.enchantfusion.EnchantFusion;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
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
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(Items.ANVIL), FusionRecipeCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(Items.CHIPPED_ANVIL), FusionRecipeCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(Items.DAMAGED_ANVIL), FusionRecipeCategory.TYPE);
    }
}