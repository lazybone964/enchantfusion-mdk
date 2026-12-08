package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.Enchantments;

/**
 * 裂化之矢：火矢 + 冰矢 + 毒矢 + 弱矢 + 滞矢 五本书 + 融合介质 融出来的弓版裂化之刃。
 * 箭命中实体时以目标为中心砸一圈范围伤害，并给范围内所有目标点上着火/冻结/中毒/虚弱/缓慢，
 * 等级决定范围、溅射倍率和状态时长（口径和裂化之刃一致）。
 */
public class FracturedArrowEnchantment extends EFEnchantment {

    public FracturedArrowEnchantment() {
        super(Rarity.VERY_RARE, EnchantmentCategory.BOW,
                new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMaxLevel() {
        return 2;
    }

    @Override
    public int getMinCost(int level) {
        return 15 + (level - 1) * 15;
    }

    @Override
    public int getMaxCost(int level) {
        return 50 + (level - 1) * 15;
    }

    @Override
    protected boolean checkCompatibility(Enchantment other) {
        // 成品已经自带全部五种效果，和它的五份原料、以及自己都互斥
        if (other instanceof FracturedArrowEnchantment
                || other instanceof ArrowAspectEnchantment
                || other instanceof ArrowEdgeEnchantment) {
            return false;
        }
        if (other == Enchantments.FLAMING_ARROWS) {
            return false;
        }
        return super.checkCompatibility(other);
    }
}
