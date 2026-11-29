package com.lazybones.enchantfusion.recipe;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;
import java.util.Map;

public record FusionRecipe(
        ResourceLocation catalystId,
        EnchantSetKey inputKey,
        Map<Enchantment, Integer> outputEnchants,
        int outputCount,
        int cost,
        int costPerLevel,
        LevelMode levelMode
) {
    /**
     * 输出附魔等级的取值方式
     */
    public enum LevelMode {
        /** 使用 output_enchants 里写死的等级 */
        FIXED,
        /** 取原料附魔中的最高等级（等级不参与配方匹配，所以只能在这里补上） */
        MAX_INPUT
    }
}
