package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.Enchantments;

/**
 * 反伤之甲：荆棘书 + 仙人掌（转化介质）→ 反伤之甲。
 * 按"敌人造成的伤害"的百分比反弹回去，百分比由附魔等级决定（每级 20%，III 级 60%）。
 */
public class ReflectiveArmorEnchantment extends EFEnchantment {

    public ReflectiveArmorEnchantment() {
        super(Rarity.VERY_RARE, EnchantmentCategory.ARMOR,
                new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET});
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }

    @Override
    public int getMinCost(int level) {
        return 15 + (level - 1) * 15;
    }

    @Override
    public int getMaxCost(int level) {
        return 55 + (level - 1) * 15;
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
