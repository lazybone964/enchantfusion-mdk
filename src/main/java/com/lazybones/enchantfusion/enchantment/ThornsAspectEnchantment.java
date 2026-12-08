package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.Enchantments;

/**
 * 荆棘家族（护甲反制）：原版荆棘书 + 转化介质 → 对应荆棘。
 * 被打的时候把状态"回敬"给近战攻击者，等级决定时长/强度。
 */
public class ThornsAspectEnchantment extends EFEnchantment {

    public enum Kind {
        /** 火焰荆棘：打火石转化，反击者着火 */
        FIRE,
        /** 霜冻荆棘：细雪桶转化 */
        FROST,
        /** 毒液荆棘：剧毒药水转化 */
        POISON,
        /** 虚弱荆棘：虚弱药水转化 */
        WEAKNESS,
        /** 迟滞荆棘：缓慢药水转化 */
        SLOWNESS
    }

    private final Kind kind;

    public ThornsAspectEnchantment(Kind kind) {
        super(Rarity.RARE, EnchantmentCategory.ARMOR,
                new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET});
        this.kind = kind;
    }

    public Kind getKind() {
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
        // 五种荆棘互斥；成品裂化之甲/反伤之甲互斥；原版荆棘也互斥（它们是原料，成品替代它）
        if (other instanceof ThornsAspectEnchantment
                || other instanceof FracturedArmorEnchantment
                || other instanceof ReflectiveArmorEnchantment) {
            return false;
        }
        if (other == Enchantments.THORNS) {
            return false;
        }
        return super.checkCompatibility(other);
    }
}
