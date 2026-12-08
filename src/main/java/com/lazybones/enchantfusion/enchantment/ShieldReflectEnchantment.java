package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

/**
 * 反伤之盾：反伤之甲的盾牌版（反伤之甲书 + 任意盾牌）。
 * 格挡成功时按"本来要打多少"的比例弹回给伤害来源，见 EnchantFusionEvents#onShieldBlock。
 *
 * <p>为什么能算：盾牌确实把伤害全额免掉了，但 Forge 在判定格挡成功那一刻会抛
 * {@code ShieldBlockEvent}，里面带着 {@code getOriginalBlockedDamage()}，
 * 所以拿到的是"挡下之前"的数值，不是 0。
 */
public class ShieldReflectEnchantment extends EFEnchantment {

    public ShieldReflectEnchantment() {
        super(Rarity.RARE, EnchantFusionCategories.SHIELD,
                new EquipmentSlot[]{EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND});
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }

    @Override
    public int getMinCost(int level) {
        return 15 + (level - 1) * 15;
    }

    @Override
    public int getMaxCost(int level) {
        return 55 + (level - 1) * 15;
    }

    @Override
    protected boolean checkCompatibility(Enchantment other) {
        // 与五种棘盾、裂化之盾互斥（各管一层壳，叠一起没有意义），原版荆棘同理
        if (other instanceof ShieldThornsEnchantment
                || other instanceof ShieldReflectEnchantment
                || other instanceof FracturedShieldEnchantment) {
            return false;
        }
        if (other == Enchantments.THORNS) {
            return false;
        }
        return super.checkCompatibility(other);
    }
}