package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

/**
 * 裂化之盾：裂化之甲的盾牌版（裂化之甲书 + 任意盾牌 转化而来），
 * 也就是五种棘盾融出来的那一本搬到盾上的成品。
 *
 * <p>格挡成功时以自己为中心炸一圈，范围里的敌人吃一份伤害并被点满五种状态，
 * 数值口径跟 {@link FracturedArmorEnchantment} 完全一致（范围 1.0/1.75 格、
 * 伤害倍率 0.5/1.0、状态 80 tick/级）。
 */
public class FracturedShieldEnchantment extends EFEnchantment {

    public FracturedShieldEnchantment() {
        super(Rarity.VERY_RARE, EnchantFusionCategories.SHIELD,
                new EquipmentSlot[]{EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND});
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
        // 与五种棘盾、反伤之盾互斥（一本就点满五种状态了，再叠单味没有意义）
        if (other instanceof ShieldThornsEnchantment
                || other instanceof ShieldReflectEnchantment
                || other instanceof FracturedShieldEnchantment) {
            return false;
        }
        if (other == Enchantments.THORNS) {
            return false;
        }
        return super.checkCompatibility(other);
    }
}