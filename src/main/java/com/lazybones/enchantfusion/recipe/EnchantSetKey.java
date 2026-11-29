package com.lazybones.enchantfusion.recipe;

import net.minecraft.world.item.enchantment.Enchantment;

import java.util.*;

public final class EnchantSetKey {
    // 不可变集合，防止外部修改
    private final Set<Enchantment> enchantments;

    private EnchantSetKey(Set<Enchantment> set) {
        this.enchantments = Set.copyOf(set);
    }

    public static EnchantSetKey of(Set<Enchantment> set) {
        return new EnchantSetKey(set);
    }

    public Set<Enchantment> getEnchantments() {
        return enchantments;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EnchantSetKey that = (EnchantSetKey) o;
        // 集合相等：元素完全一样，顺序无关
        return enchantments.equals(that.enchantments);
    }

    @Override
    public int hashCode() {
        return Objects.hash(enchantments);
    }
}
