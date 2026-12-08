package com.lazybones.enchantfusion.enchantment;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraftforge.registries.ForgeRegistries;

public class EmpowerEnchantment extends EFEnchantment {

    /**
     * 剑 + 三叉戟都能附的自定义类别。
     * 1.20.1 的 EnchantmentCategory.WEAPON 只认 SwordItem（三叉戟走单独的 TRIDENT 类别），
     * 想让强化既贴剑又贴三叉戟，只能借 Forge 的扩展枚举机制自己造一个类别。
     */
    public static final EnchantmentCategory WEAPON_OR_TRIDENT =
            EnchantmentCategory.create("ENCHANTFUSION_WEAPON_OR_TRIDENT",
                    item -> item instanceof SwordItem || item instanceof TridentItem);

    public EmpowerEnchantment() {
        // 1.20.1 的构造器是 (稀有度, 附魔分类, 生效槽位...)，没有 Properties.builder
        // 原来的 weight(2) 对应 Rarity.RARE（RARE 的权重恰好就是 2）
        super(Enchantment.Rarity.RARE, WEAPON_OR_TRIDENT,
                new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMaxLevel() {
        return 5;
    }

    @Override
    public int getMinCost(int level) {
        return 1 + (level - 1) * 12;
    }

    @Override
    public int getMaxCost(int level) {
        return 45 + (level - 1) * 12;
    }

    // 与五种原料附魔互斥，不能同时叠
    // 注意：第五个是【穿刺】minecraft:impaling（三叉戟），不是【穿透】minecraft:piercing（弩），两者不是同一个附魔
    @Override
    protected boolean checkCompatibility(Enchantment other) {
        ResourceLocation key = ForgeRegistries.ENCHANTMENTS.getKey(other);
        if (key != null) {
            String id = key.toString();
            if (id.equals("minecraft:sharpness")
                    || id.equals("minecraft:smite")
                    || id.equals("minecraft:bane_of_arthropods")
                    || id.equals("minecraft:power")
                    || id.equals("minecraft:impaling")) {
                return false;
            }
        }
        return super.checkCompatibility(other);
    }
}
