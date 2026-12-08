package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * 连锁收割：收割书 + 南瓜 转化而来，是"收割"的下一阶。
 * 和收割的区别在触发方式上——收割是右键点耕地（收一格），
 * 连锁收割是左键把一格作物打掉时，顺手把周围一圈成熟的同类作物一起收走（收一片，仍是收完留植株）。
 * 两者不互斥，可以同时贴在同一把锄头上。
 */
public class ChainHarvestEnchantment extends EFEnchantment {

    public ChainHarvestEnchantment() {
        super(Rarity.RARE, EnchantFusionCategories.HOE,
                new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }

    @Override
    public int getMinCost(int level) {
        return 16 + (level - 1) * 12;
    }

    @Override
    public int getMaxCost(int level) {
        return getMinCost(level) + 20;
    }
}