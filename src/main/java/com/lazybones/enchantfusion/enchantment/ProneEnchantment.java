package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.Enchantments;

/**
 * 匍行：迅捷潜行书 + 羊毛 转化而来（原版迅捷潜行的替代形态）。
 * 原版潜行只有行走速度的 30%，迅捷潜行 III 也就 43.5%，还是慢得不能用；
 * 匍行直接把潜行速度按 55% / 75% / 100% 抬上去，III 级等于潜行不掉速。
 * 与迅捷潜行互斥，因为它是同一个功能位的替代品，不是叠加项。
 */
public class ProneEnchantment extends EFEnchantment {

    public ProneEnchantment() {
        super(Rarity.RARE, EnchantmentCategory.ARMOR_LEGS, new EquipmentSlot[]{EquipmentSlot.LEGS});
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

    @Override
    protected boolean checkCompatibility(Enchantment other) {
        if (other == Enchantments.SWIFT_SNEAK) {
            return false;
        }
        return super.checkCompatibility(other);
    }
}