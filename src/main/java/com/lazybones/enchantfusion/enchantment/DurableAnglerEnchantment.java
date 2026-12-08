package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * 久钓：经验修补书 + 线 转化而来。
 * 钓上东西时把这竿的耐久磨损补回来，等级越高补得越多。
 * 空杆（没钓到、或者钩子挂在方块上收回来）那一次不掉东西、也就没有事件可挂，
 * 所以那种损耗补不到，只有真的钓上东西才有减免。
 */
public class DurableAnglerEnchantment extends EFEnchantment {

    public DurableAnglerEnchantment() {
        super(Rarity.RARE, EnchantmentCategory.FISHING_ROD,
                new EquipmentSlot[]{EquipmentSlot.MAINHAND});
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