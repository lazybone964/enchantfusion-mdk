package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * 模组自造的附魔类别集合。
 * 1.20.1 的 EnchantmentCategory 里没有"锄"这一类：
 * HoeItem 继承的是 TieredItem，不是 DiggerItem，所以 DIGGER 附不到锄头上，
 * 只能借 Forge 的扩展枚举机制自己造一个。
 */
public final class EnchantFusionCategories {

    public static final EnchantmentCategory HOE =
            EnchantmentCategory.create("ENCHANTFUSION_HOE", item -> item instanceof HoeItem);

    public static final EnchantmentCategory PICKAXE =
            EnchantmentCategory.create("ENCHANTFUSION_PICKAXE", item -> item instanceof PickaxeItem);

    public static final EnchantmentCategory SHEARS =
            EnchantmentCategory.create("ENCHANTFUSION_SHEARS", item -> item instanceof ShearsItem);

    /** 盾牌：1.20.1 没有这一类，BREAKABLE 又太宽（把所有有耐久的物品都算进去） */
    public static final EnchantmentCategory SHIELD =
            EnchantmentCategory.create("ENCHANTFUSION_SHIELD", item -> item instanceof ShieldItem);

    private EnchantFusionCategories() {
    }
}