package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * 满舱：时运书 + 钓鱼竿 转化而来，对应"时运"在钓鱼上的位置。
 * 每次钓上东西，照时运那条 ore_drops 公式再补 0~等级 份同样的东西。
 * 注意是"同样的东西"——抽到的是附魔书，就会多出一本一模一样的书。
 */
public class BountifulCatchEnchantment extends EFEnchantment {

    public BountifulCatchEnchantment() {
        super(Rarity.RARE, EnchantmentCategory.FISHING_ROD,
                new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }

    @Override
    public int getMinCost(int level) {
        return 12 + (level - 1) * 12;
    }

    @Override
    public int getMaxCost(int level) {
        return getMinCost(level) + 20;
    }
}