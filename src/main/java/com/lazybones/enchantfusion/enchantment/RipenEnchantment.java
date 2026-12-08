package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * 催熟：绑定诅咒书 + 骨粉 转化而来。
 * 手持锄头右键耕地时，对耕地上方的作物相当于直接撒一次骨粉（不消耗真骨粉）。
 * 等级决定一次右键连撒几次，主要照顾生长阶段多的模组作物。
 */
public class RipenEnchantment extends EFEnchantment {

    public RipenEnchantment() {
        super(Rarity.RARE, EnchantFusionCategories.HOE,
                new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }

    @Override
    public int getMinCost(int level) {
        return 10 + (level - 1) * 12;
    }

    @Override
    public int getMaxCost(int level) {
        return getMinCost(level) + 20;
    }
}