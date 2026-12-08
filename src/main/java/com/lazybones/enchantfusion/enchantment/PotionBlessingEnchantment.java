package com.lazybones.enchantfusion.enchantment;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * 药水祝福系：绑定诅咒书 + 正面增益药水（转化介质）→ 对应祝福附魔书，产出永远的那瓶药水效果。
 * 家族里每个附魔都只负责一种状态效果，等级 1~3 对应效果的 amplifier 0~2。
 */
public class PotionBlessingEnchantment extends EFEnchantment {

    /** 1~3 级，对应 MobEffect amplifier 0~2（再往上就超过原版强效药水的强度了） */
    public static final int MAX_LEVEL = 3;
    /** 无限时长：MobEffectInstance 里 duration = -1 表示永久，不会被自然倒计时消耗 */
    public static final int INFINITE_DURATION = MobEffectInstance.INFINITE_DURATION;

    /**
     * 祝福系覆盖的 8 个正面效果。顺序和 8 个单祝福附魔一一对应，
     * 祝福之躯（8 本祝福书融合）会一次性挂上这一整套。
     */
    public static final MobEffect[] BLESSING_EFFECTS = {
            MobEffects.DAMAGE_BOOST,
            MobEffects.MOVEMENT_SPEED,
            MobEffects.REGENERATION,
            MobEffects.FIRE_RESISTANCE,
            MobEffects.WATER_BREATHING,
            MobEffects.NIGHT_VISION,
            MobEffects.JUMP,
            MobEffects.SLOW_FALLING
    };

    private final MobEffect blessingEffect;

    public PotionBlessingEnchantment(MobEffect blessingEffect) {
        super(Rarity.RARE, EnchantmentCategory.ARMOR,
                new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET});
        this.blessingEffect = blessingEffect;
    }

    public MobEffect getBlessingEffect() {
        return blessingEffect;
    }

    @Override
    public int getMaxLevel() {
        return MAX_LEVEL;
    }

    @Override
    public int getMinCost(int level) {
        return 1 + (level - 1) * 8;
    }

    @Override
    public int getMaxCost(int level) {
        return getMinCost(level) + 8;
    }
}
