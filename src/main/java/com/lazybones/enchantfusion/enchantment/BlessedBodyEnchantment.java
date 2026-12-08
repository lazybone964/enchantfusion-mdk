package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * 祝福之躯：8 本祝福书 + 融合介质 融出来的终极祝福附魔。
 * 一件护甲就顶掉前面 8 本单祝福，穿着时一次性挂上整套 8 个永久药水效果，
 * 等级 1~3 决定每个效果的强度（amplifier 0~2）。
 */
public class BlessedBodyEnchantment extends EFEnchantment {

    public BlessedBodyEnchantment() {
        super(Rarity.VERY_RARE, EnchantmentCategory.ARMOR,
                new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET});
    }

    @Override
    public int getMaxLevel() {
        return PotionBlessingEnchantment.MAX_LEVEL;
    }

    @Override
    public int getMinCost(int level) {
        return 1 + (level - 1) * 15;
    }

    @Override
    public int getMaxCost(int level) {
        return getMinCost(level) + 10;
    }
}
