package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * 斩首：抢夺书 + 任意斧 转化而来。
 * 斧子击杀生物时按等级有概率直接掉出它的头，只认原版真有头物品的那几种
 * （僵尸/骷髅/苦力怕/凋灵骷髅/末影龙/猪灵/玩家），没头的生物不参与判定。
 */
public class BeheadingEnchantment extends EFEnchantment {

    public BeheadingEnchantment() {
        super(Rarity.RARE, TimberEnchantment.AXE, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }

    @Override
    public int getMinCost(int level) {
        return 14 + (level - 1) * 12;
    }

    @Override
    public int getMaxCost(int level) {
        return getMinCost(level) + 20;
    }
}