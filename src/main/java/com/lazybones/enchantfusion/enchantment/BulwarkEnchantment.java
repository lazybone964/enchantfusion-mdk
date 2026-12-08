package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;

/**
 * 坚壁：格挡成功时按等级概率免掉这一次盾牌耐久损耗（50% / 75% / 100%）。
 *
 * <p>纯 QoL。实现就是 ShieldBlockEvent 的 setShieldTakesDamage(false)，
 * 不改伤害、不改格挡判定，所以不会和任何战斗附魔打架。
 */
public class BulwarkEnchantment extends EFEnchantment {

    public BulwarkEnchantment() {
        super(Rarity.RARE, EnchantFusionCategories.SHIELD,
                new EquipmentSlot[]{EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND});
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }

    @Override
    public int getMinCost(int level) {
        return 8 + (level - 1) * 10;
    }

    @Override
    public int getMaxCost(int level) {
        return getMinCost(level) + 20;
    }
}