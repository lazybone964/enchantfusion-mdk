package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * 连伐：效率书 + 任意斧 转化而来（斧作为介质被消耗，和"附加书 + 剑 → 刃"同一个形状）。
 * 砍断一根原木时，把相邻的同种原木一起带走，上限按等级 32 / 64 / 128 块。
 * 1.20.1 没有单独的斧类别，而 DIGGER 会同时认镐和锹，所以这里自己造一个只认 AxeItem 的类别。
 */
public class TimberEnchantment extends EFEnchantment {

    public static final EnchantmentCategory AXE =
            EnchantmentCategory.create("ENCHANTFUSION_AXE", item -> item instanceof AxeItem);

    public TimberEnchantment() {
        super(Rarity.RARE, AXE, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }

    @Override
    public int getMinCost(int level) {
        return 10 + (level - 1) * 12;
    }

    @Override
    public int getMaxCost(int level) {
        return getMinCost(level) + 20;
    }
}