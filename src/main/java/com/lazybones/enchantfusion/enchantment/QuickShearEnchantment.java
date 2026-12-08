package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * 巧剪：绑定诅咒书 + 铁锭 转化而来，剪刀专用，对应"效率"的位置。
 * 剪刀在原版吃不到效率（效率的类别是 DIGGER，剪刀不是 DiggerItem），
 * 所以这本直接用 BreakSpeed 事件把剪刀挖"剪刀擅长那几个方块"的速度乘上去。
 */
public class QuickShearEnchantment extends EFEnchantment {

    public QuickShearEnchantment() {
        super(Rarity.RARE, EnchantFusionCategories.SHEARS,
                new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }

    @Override
    public int getMinCost(int level) {
        return 8 + (level - 1) * 10;
    }

    @Override
    public int getMaxCost(int level) {
        return getMinCost(level) + 20;
    }
}