package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * 经验之力：由 锋利附魔书 + 附魔之瓶（经验瓶，转化介质）转换而来。
 * 效果：按玩家自身的经验等级提升攻击伤害，加成比例同时受附魔等级影响。
 */
public class ExperiencePowerEnchantment extends EFEnchantment {

    public ExperiencePowerEnchantment() {
        super(Rarity.RARE, EnchantmentCategory.WEAPON, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMaxLevel() {
        return 5;
    }

    @Override
    public int getMinCost(int level) {
        return 25 + (level - 1) * 25;
    }

    @Override
    public int getMaxCost(int level) {
        return 70 + (level - 1) * 25;
    }
}
