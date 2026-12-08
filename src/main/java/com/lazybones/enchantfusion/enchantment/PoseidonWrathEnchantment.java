package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.Enchantments;

/**
 * 海神之怒：忠诚 + 引雷 + 激流 + 穿刺 四本原版三叉戟书融合而来（不要强化）。
 * 实际吃掉的功能只有引雷和穿刺两样；
 * 忠诚/激流属于原版写死在投掷物和右键逻辑里的行为，这里不复刻，所以它们与海神之怒不互斥，
 * 玩家融合完仍然可以自己再贴忠诚/激流把原版功能拿回来。
 */
public class PoseidonWrathEnchantment extends EFEnchantment {

    public PoseidonWrathEnchantment() {
        super(Rarity.VERY_RARE, EnchantmentCategory.TRIDENT, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }

    @Override
    public int getMinCost(int level) {
        return 15 + (level - 1) * 10;
    }

    @Override
    public int getMaxCost(int level) {
        return 45 + (level - 1) * 10;
    }

    @Override
    protected boolean checkCompatibility(Enchantment other) {
        // 引雷、穿刺这两个功能已经被海神之怒吸收，互斥；忠诚和激流留着自己贴。
        if (other == Enchantments.CHANNELING || other == Enchantments.IMPALING) {
            return false;
        }
        return super.checkCompatibility(other);
    }
}
