package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * 弱化之刃：由 5 本刃书（炎刃/冰刃/毒刃/虚刃/迟刃）融合而成。
 *
 * 效果：按目标身上已有的负面状态结算额外伤害——
 *  · 每个负面效果的"层数"（amplifier + 1）各算一份
 *  · 着火再算一份、冻结再算一份
 * 本身不施加任何状态，状态由其他附魔（附加/刃）、药水、环境提供。
 */
public class WeakeningEdgeEnchantment extends EFEnchantment {

    public WeakeningEdgeEnchantment() {
        super(Rarity.VERY_RARE, EnchantmentCategory.WEAPON, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMaxLevel() {
        return 3;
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
