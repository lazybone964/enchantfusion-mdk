package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * 祝福之矢：弓版祝福之力。祝福之躯书 + 任意弓（转化介质）→ 这本附魔书。
 * 效果同样只看自己：射手身上每有 1 个正面药水效果，每级 +5% 箭伤（封顶 +150%）。
 */
public class BlessingShotEnchantment extends EFEnchantment {

    public static final int MAX_LEVEL = 5;

    public BlessingShotEnchantment() {
        super(Rarity.VERY_RARE, EnchantmentCategory.BOW,
                new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMaxLevel() {
        return MAX_LEVEL;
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
