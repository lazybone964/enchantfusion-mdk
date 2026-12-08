package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * 收割：绑定诅咒书 + 剪刀 转化而来。
 * 作物成熟后手持锄头右键耕地，直接把作物收下来，
 * 同时把这一格的作物重置回刚种下的状态（age = 0），不需要重新补种。
 * 单级附魔：这个效果本身没有可叠加的强度。
 */
public class HarvestEnchantment extends EFEnchantment {

    public HarvestEnchantment() {
        super(Rarity.RARE, EnchantFusionCategories.HOE,
                new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMaxLevel() {
        return 1;
    }

    @Override
    public int getMinCost(int level) {
        return 15;
    }

    @Override
    public int getMaxCost(int level) {
        return 45;
    }
}