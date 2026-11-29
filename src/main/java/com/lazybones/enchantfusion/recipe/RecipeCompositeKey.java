package com.lazybones.enchantfusion.recipe;

import net.minecraft.resources.ResourceLocation;
import java.util.Objects;

/**
 * 配方匹配键：催化剂 + 催化剂子类型 + 输入附魔集合
 *
 * 催化剂子类型（variant）是为了把"同一个物品、不同内容"的催化剂区分开而加的：
 * 药水的 item 全都是 minecraft:potion、喷溅药水是 minecraft:splash_potion，
 * 只看物品 ID 的话毒液/虚弱/迟缓三条配方会撞成同一个键互相覆盖。
 * 现在配方的 variant 记录药水类型（如 minecraft:poison），运行时从 ItemStack 现算再比对。
 * 普通物品的 variant 恒为空串，不影响原有配方。
 */
public final class RecipeCompositeKey {
    private final ResourceLocation catalystId;
    private final String variant;
    private final EnchantSetKey enchantKey;

    public RecipeCompositeKey(ResourceLocation catalystId, EnchantSetKey enchantKey) {
        this(catalystId, "", enchantKey);
    }

    public RecipeCompositeKey(ResourceLocation catalystId, String variant, EnchantSetKey enchantKey) {
        this.catalystId = catalystId;
        this.variant = variant == null ? "" : variant;
        this.enchantKey = enchantKey;
    }

    public ResourceLocation getCatalystId() {
        return catalystId;
    }

    public String getVariant() {
        return variant;
    }

    public EnchantSetKey getEnchantKey() {
        return enchantKey;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RecipeCompositeKey that = (RecipeCompositeKey) o;
        return Objects.equals(catalystId, that.catalystId)
                && Objects.equals(variant, that.variant)
                && Objects.equals(enchantKey, that.enchantKey);
    }

    @Override
    public int hashCode() {
        return Objects.hash(catalystId, variant, enchantKey);
    }
}
