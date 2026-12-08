package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

/**
 * 荆棘家族的盾牌版：把"被打就回敬状态"的模板原样搬到盾牌上，
 * 结算点从"受到伤害"改成"格挡成功"，五种状态与护甲版一一对应。
 *
 * <p>数值口径与 {@link ThornsAspectEnchantment} 完全一致（火 4 秒/级、
 * 其余 3 秒/级，冻结 12 秒/级），成品名统一是"XX棘盾"。
 */
public class ShieldThornsEnchantment extends EFEnchantment {

    private final ThornsAspectEnchantment.Kind kind;

    public ShieldThornsEnchantment(ThornsAspectEnchantment.Kind kind) {
        super(Rarity.RARE, EnchantFusionCategories.SHIELD,
                new EquipmentSlot[]{EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND});
        this.kind = kind;
    }

    public ThornsAspectEnchantment.Kind getKind() {
        return kind;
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
        return 40 + (level - 1) * 10;
    }

    @Override
    protected boolean checkCompatibility(Enchantment other) {
        // 五种棘盾互斥；与盾反（反伤之盾）、裂化之盾互斥；原版荆棘也互斥（它是原料，成品替代它）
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