package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * 丰毛：绑定诅咒书 + 羊毛 转化而来，剪刀专用，对应"时运"的位置。
 * 剪刀在原版吃不到时运，这本自己把"剪刀会出产的东西"按等级加成：
 * 剪羊毛多掉同色羊毛，剪树叶更容易出树苗（原版只有 5%，丛林 2.5%）。
 */
public class WoolBountyEnchantment extends EFEnchantment {

    public WoolBountyEnchantment() {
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