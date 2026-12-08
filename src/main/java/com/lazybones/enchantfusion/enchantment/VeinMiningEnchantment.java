package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * 连锁挖矿：效率书 + 任意镐 转化而来，是"连伐"的镐子版本。
 * 左键挖掉一块矿石时，把和它相连的同种矿石一起挖掉，上限按等级走。
 */
public class VeinMiningEnchantment extends EFEnchantment {

    public VeinMiningEnchantment() {
        super(Rarity.RARE, EnchantFusionCategories.PICKAXE,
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