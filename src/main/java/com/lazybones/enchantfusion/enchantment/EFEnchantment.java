package com.lazybones.enchantfusion.enchantment;

import com.lazybones.enchantfusion.config.EFConfig;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * 模组所有附魔的共同父类，只干一件事：按配置决定这些附魔能不能从原版渠道随机拿到。
 *
 * <p>设计前提是"所有附魔只能靠铁砧转化获得"，但 {@link Enchantment} 的四个入口默认都返回 true，
 * 结果附魔台给剑附魔时能直接刷出炎刃、村民也可能卖裂化之甲，转化体系被稀释。
 * 这里统一收口，默认全部关掉，需要的时候在 config 里放行。
 */
public abstract class EFEnchantment extends Enchantment {

    protected EFEnchantment(Rarity rarity, EnchantmentCategory category, EquipmentSlot[] slots) {
        super(rarity, category, slots);
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack) {
        return EFConfig.allowEnchantingTable() && super.canApplyAtEnchantingTable(stack);
    }

    @Override
    public boolean isDiscoverable() {
        return EFConfig.allowEnchantingTable() && super.isDiscoverable();
    }

    @Override
    public boolean isTradeable() {
        return EFConfig.allowVillagerTrades() && super.isTradeable();
    }

    @Override
    public boolean isAllowedOnBooks() {
        return EFConfig.allowLoot() && super.isAllowedOnBooks();
    }
}