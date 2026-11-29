package com.lazybones.enchantfusion.data.providers;

import com.lazybones.enchantfusion.EnchantFusion;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

public class EFRecipeProvider extends RecipeProvider {
    public EFRecipeProvider(DataGenerator gen, ExistingFileHelper helper) {
        super(gen.getPackOutput());
    }

    @Override
    protected void buildRecipes(@NotNull Consumer<FinishedRecipe> writer) {
        // ========== 融合介质 ==========
        // R=红石 L=青金石 D=钻石
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, EnchantFusion.FUSION_MEDIUM.get())
                .pattern("RLR")
                .pattern("LDL")
                .pattern("RLR")
                .define('R', Items.REDSTONE)
                .define('L', Items.LAPIS_LAZULI)
                .define('D', Items.DIAMOND)
                .unlockedBy("has_diamond", has(Items.DIAMOND))
                .save(writer);

        // ========== 复制介质 ==========
        // 四角为空，上下左右青金石，中间绿宝石
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, EnchantFusion.COPY_MEDIUM.get())
                .pattern(" L ")
                .pattern("LEL")
                .pattern(" L ")
                .define('L', Items.LAPIS_LAZULI)
                .define('E', Items.EMERALD)
                .unlockedBy("has_emerald", has(Items.EMERALD))
                .save(writer);
        // ========== 拆解介质 合成配方 ==========
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, EnchantFusion.DECOMPOSE_MEDIUM.get())
                .pattern(" A ")
                .pattern("ABA")
                .pattern(" A ")
                .define('A', Items.AMETHYST_SHARD)
                .define('B', Items.BOOK)
                .unlockedBy("has_book", has(Items.BOOK))
                .save(writer);
    }
}