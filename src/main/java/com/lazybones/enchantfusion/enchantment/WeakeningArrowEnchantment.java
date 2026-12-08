package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * 弱化之矢：5 本之矢书（炎火/寒冰/蚀毒/虚弱/迟滞）+ 融合介质 融出来的弓版弱化之刃。
 * 效果和弱化之刃一模一样，只是结算点是箭：按目标身上的负面状态层数给增伤，
 * 每个有害效果按 (amplifier + 1) 算一层，着火 +1、冻结 +1。自己不施加任何状态。
 */
public class WeakeningArrowEnchantment extends EFEnchantment {

    public WeakeningArrowEnchantment() {
        super(Rarity.VERY_RARE, EnchantmentCategory.BOW,
                new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }

    @Override
    public int getMinCost(int level) {
        return 25 + (level - 1) * 25;
    }

    @Override
    public int getMaxCost(int level) {
        return 70 + (level - 1) * 25;
    }
}
