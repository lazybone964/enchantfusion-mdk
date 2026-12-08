package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * 吸血：由 锋利附魔书 + 治疗药水（转化介质）转换而来。
 * 效果：按实际造成的伤害百分比回复自身生命，百分比随等级提升。
 */
public class LifestealEnchantment extends EFEnchantment {

    public LifestealEnchantment() {
        super(Rarity.RARE, EnchantmentCategory.WEAPON, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMaxLevel() {
        return 5;
    }

    @Override
    public int getMinCost(int level) {
        return 20 + (level - 1) * 20;
    }

    @Override
    public int getMaxCost(int level) {
        return 60 + (level - 1) * 20;
    }
}
