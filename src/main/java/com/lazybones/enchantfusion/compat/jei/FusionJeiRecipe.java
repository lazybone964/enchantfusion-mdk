package com.lazybones.enchantfusion.compat.jei;

import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * JEI 里展示的一条"铁砧融合"配方：左槽附魔书 + 右槽材料 → 产物附魔书。
 * 左槽恒为一本书、右槽可以是一组候选（标签匹配出来的所有物品），产物恒为一本书。
 *
 * @param cost 需要的经验等级，0 表示不显示
 */
public record FusionJeiRecipe(ItemStack input, List<ItemStack> catalysts, ItemStack output, int cost) {
}