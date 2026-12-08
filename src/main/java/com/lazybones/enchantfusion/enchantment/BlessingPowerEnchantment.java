package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * 祝福之力：祝福之躯书 + 任意剑（转化介质）→ 这本剑附魔书。
 * 效果不看目标，只看自己：身上每有 1 个正面药水效果，每级 +5% 伤害（封顶 +150%）。
 */
public class BlessingPowerEnchantment extends EFEnchantment {

    public static final int MAX_LEVEL = 5;

    public BlessingPowerEnchantment() {
        super(Rarity.VERY_RARE, EnchantmentCategory.WEAPON,
                new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMaxLevel() {
        return MAX_LEVEL;
    }

    @Override
    public int getMinCost(int level) {
        return 1 + (level - 1) * 10;
    }

    @Override
    public int getMaxCost(int level) {
        return getMinCost(level) + 10;
    }
}
