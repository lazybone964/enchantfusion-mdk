package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * 饱食：绑定诅咒书 + 面包 转化而来（用诅咒换便利，和药水祝福同一支）。
 * 饥饿值低于阈值时按固定间隔直接 +1，只补饥饿值、不补饱和度，
 * 所以不会变成"站着不动就无限自然回血"的永动机。
 */
public class SatietyEnchantment extends EFEnchantment {

    public SatietyEnchantment() {
        super(Rarity.RARE, EnchantmentCategory.ARMOR,
                new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET});
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }

    @Override
    public int getMinCost(int level) {
        return 8 + (level - 1) * 12;
    }

    @Override
    public int getMaxCost(int level) {
        return getMinCost(level) + 20;
    }
}