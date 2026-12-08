package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * 净水：消失诅咒书 + 睡莲 转化而来。
 * 钓上垃圾时按等级有概率把它换成一条鱼，等级越高越干净。
 * 跟海之眷顾不冲突：那个是提高"抽到宝藏池"的权重，这个是事后把已经抽到的垃圾换掉。
 */
public class ClearWaterEnchantment extends EFEnchantment {

    public ClearWaterEnchantment() {
        super(Rarity.RARE, EnchantmentCategory.FISHING_ROD,
                new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }

    @Override
    public int getMinCost(int level) {
        return 10 + (level - 1) * 10;
    }

    @Override
    public int getMaxCost(int level) {
        return getMinCost(level) + 20;
    }
}