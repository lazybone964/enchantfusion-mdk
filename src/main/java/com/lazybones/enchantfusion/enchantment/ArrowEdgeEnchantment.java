package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * 之矢系列（弓版的刃）：矢附魔书 + 任意剑（转化介质）→ 对应的"之矢"附魔书。
 * 效果和刃完全一致：箭命中时先按目标"已经处于"的状态结算增伤（每级 +20%），
 * 再把该状态补上去。之矢之间互斥，但和自己的矢附魔不互斥。
 */
public class ArrowEdgeEnchantment extends EFEnchantment {

    public enum Kind {
        /** 炎火之矢：火矢书转化 */
        FIRE,
        /** 寒冰之矢：冰矢书转化 */
        FROST,
        /** 蚀毒之矢：毒矢书转化 */
        POISON,
        /** 虚弱之矢：弱矢书转化 */
        WEAKNESS,
        /** 迟滞之矢：滞矢书转化 */
        SLOWNESS
    }

    private final Kind kind;

    public ArrowEdgeEnchantment(Kind kind) {
        super(Rarity.RARE, EnchantmentCategory.BOW,
                new EquipmentSlot[]{EquipmentSlot.MAINHAND});
        this.kind = kind;
    }

    public Kind getKind() {
        return kind;
    }

    @Override
    public int getMaxLevel() {
        return 2;
    }

    @Override
    public int getMinCost(int level) {
        return 20 + (level - 1) * 20;
    }

    @Override
    public int getMaxCost(int level) {
        return 60 + (level - 1) * 20;
    }

    @Override
    protected boolean checkCompatibility(Enchantment other) {
        // 五种之矢互斥；和自己的矢附魔不互斥（和刃的规则一致）
        if (other instanceof ArrowEdgeEnchantment) {
            return false;
        }
        return super.checkCompatibility(other);
    }
}
