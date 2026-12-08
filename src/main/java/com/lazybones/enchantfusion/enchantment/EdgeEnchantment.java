package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * 刃系列附魔：命中时对"已经处于对应状态"的目标额外增伤，同时自己也会施加该状态（否则没有状态来源）。
 *
 * 和附加（Aspect）的关系：
 *  · 附加负责把状态挂上去，刃负责施加状态 + 对已中状态的目标增伤
 *  · 刃之间互斥（一把剑只能带一种），但刃和自己的附加**不互斥**，可以先贴附加再转化刃，两段状态一起刷新
 */
public class EdgeEnchantment extends EFEnchantment {

    public enum Kind {
        FIRE, FROST, POISON, WEAKNESS, SLOWNESS
    }

    private final Kind kind;

    public EdgeEnchantment(Kind kind) {
        super(Rarity.RARE, EnchantmentCategory.WEAPON, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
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
        // 五种刃互斥；和自己的附加不互斥
        if (other instanceof EdgeEnchantment) {
            return false;
        }
        return super.checkCompatibility(other);
    }
}
