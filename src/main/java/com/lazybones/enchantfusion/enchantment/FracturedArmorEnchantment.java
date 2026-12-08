package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.Enchantments;

/**
 * 裂化之甲：5 本荆棘书（火焰/霜冻/毒液/虚弱/迟滞）+ 融合介质 融出来的护甲版裂化之刃。
 * 被近战命中时以自己为中心炸一圈，范围内敌人吃一份伤害并被点满五种状态。
 */
public class FracturedArmorEnchantment extends EFEnchantment {

    public FracturedArmorEnchantment() {
        super(Rarity.VERY_RARE, EnchantmentCategory.ARMOR,
                new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET});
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
        if (other instanceof ThornsAspectEnchantment
                || other instanceof FracturedArmorEnchantment
                || other instanceof ReflectiveArmorEnchantment) {
            return false;
        }
        if (other == Enchantments.THORNS) {
            return false;
        }
        return super.checkCompatibility(other);
    }
}
