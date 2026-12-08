package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.Enchantments;

/**
 * 矢附魔（弓版附加）：火矢书 + 转化介质 → 冰矢 / 毒矢 / 弱矢 / 滞矢。
 * 效果和近战附加一致：箭命中实体时给目标挂对应状态，等级决定时长与强度。
 */
public class ArrowAspectEnchantment extends EFEnchantment {

    public enum Kind {
        /** 冰矢：细雪桶转化，命中施加冻结 */
        FROST,
        /** 毒矢：剧毒药水转化 */
        POISON,
        /** 弱矢：虚弱药水转化 */
        WEAKNESS,
        /** 滞矢：缓慢药水转化 */
        SLOWNESS
    }

    private final Kind kind;

    public ArrowAspectEnchantment(Kind kind) {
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
        return 1 + (level - 1) * 10;
    }

    @Override
    public int getMaxCost(int level) {
        return 30 + (level - 1) * 10;
    }

    @Override
    protected boolean checkCompatibility(Enchantment other) {
        // 四种矢附魔互相排斥，一支箭只带一种附加；也不能和裂化之矢（自带全部五种效果）叠
        if (other instanceof ArrowAspectEnchantment || other instanceof FracturedArrowEnchantment) {
            return false;
        }
        // 冰和火互相抵消（细雪会熄火），所以冰矢和原版火矢互斥；毒/弱/滞可以和着火共存
        // 1.20.1 的火矢常量叫 ARROW_FIRE（FLAME 是 1.20.5 之后才改的名）
        if (kind == Kind.FROST && other == Enchantments.FLAMING_ARROWS) {
            return false;
        }
        return super.checkCompatibility(other);
    }
}
