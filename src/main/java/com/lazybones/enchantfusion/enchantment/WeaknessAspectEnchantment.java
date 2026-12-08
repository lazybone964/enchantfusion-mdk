package com.lazybones.enchantfusion.enchantment;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraftforge.registries.ForgeRegistries;

public class WeaknessAspectEnchantment extends EFEnchantment {
    public WeaknessAspectEnchantment() {
        super(Rarity.RARE, EnchantmentCategory.WEAPON, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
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
        ResourceLocation id = ForgeRegistries.ENCHANTMENTS.getKey(other);
        if(id == null) return super.checkCompatibility(other);
        return switch (id.toString()){
            case "minecraft:fire_aspect",
                 "enchantfusion:frost_aspect",
                 "enchantfusion:poison_aspect",
                 "enchantfusion:weakness_aspect",
                 "enchantfusion:slowness_aspect" -> false;
            default -> super.checkCompatibility(other);
        };
    }
}
