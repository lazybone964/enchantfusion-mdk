package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * 过量治疗：由 锋利附魔书 + 再生药水（转化介质）转换而来。
 * 效果：命中时按伤害的一定比例治疗自己，溢出最大生命值的部分变成"黄心"（伤害吸收），
 * 黄心总量封顶为最大生命值的百分比，百分比由等级决定。
 */
public class OverhealEnchantment extends EFEnchantment {

    public OverhealEnchantment() {
        super(Rarity.RARE, EnchantmentCategory.WEAPON, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMaxLevel() {
        return 3;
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
