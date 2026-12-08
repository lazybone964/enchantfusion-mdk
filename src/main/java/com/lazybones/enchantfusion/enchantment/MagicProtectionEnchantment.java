package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * 魔法保护：由 保护附魔书 + 伤害药水（转化介质）转换而来。
 * 效果：按等级百分比削减玩家受到的"魔法类"伤害（魔法、间接魔法、龙息、音波、火球、凋灵头等），
 * 和原版四种保护互斥，避免和它们叠乘堆免伤。
 */
public class MagicProtectionEnchantment extends EFEnchantment {

    public MagicProtectionEnchantment() {
        super(Rarity.RARE, EnchantmentCategory.ARMOR,
                new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET});
    }

    @Override
    public int getMaxLevel() {
        return 4;
    }

    @Override
    public int getMinCost(int level) {
        return 1 + (level - 1) * 11;
    }

    @Override
    public int getMaxCost(int level) {
        return getMinCost(level) + 8;
    }
}
