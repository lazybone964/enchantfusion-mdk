package com.lazybones.enchantfusion.enchantment;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraftforge.registries.ForgeRegistries;

public class SweepingAuraEnchantment extends EFEnchantment {

    public SweepingAuraEnchantment() {
        super(Rarity.VERY_RARE, EnchantmentCategory.WEAPON, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMaxLevel() {
        return 2;
    }

    @Override
    public int getMinCost(int level) {
        return 15 + (level - 1) * 15;
    }

    @Override
    public int getMaxCost(int level) {
        return 50 + (level - 1) * 15;
    }

    @Override
    protected boolean checkCompatibility(Enchantment other) {
        ResourceLocation id = ForgeRegistries.ENCHANTMENTS.getKey(other);
        if (id == null) return super.checkCompatibility(other);
        String sid = id.toString();
        return switch (sid) {
            case "minecraft:fire_aspect",
                 "minecraft:sweeping",
                 "enchantfusion:frost_aspect",
                 "enchantfusion:poison_aspect",
                 "enchantfusion:weakness_aspect",
                 "enchantfusion:slowness_aspect" -> false;
            default -> super.checkCompatibility(other);
        };
    }
}
