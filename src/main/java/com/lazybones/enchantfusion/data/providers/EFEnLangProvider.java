package com.lazybones.enchantfusion.data.providers;

import com.lazybones.enchantfusion.EnchantFusion;
import net.minecraft.data.DataGenerator;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.common.data.LanguageProvider;

public class EFEnLangProvider extends LanguageProvider {
    public EFEnLangProvider(DataGenerator gen, ExistingFileHelper helper) {
        super(gen.getPackOutput(), EnchantFusion.MOD_ID, "en_us");
    }

    @Override
    protected void addTranslations() {
        add("item.enchantfusion.fusion_medium", "Fusion Medium");
        add("item.enchantfusion.copy_medium", "Copy Medium");
        add("item.enchantfusion.decompose_medium", "Decompose Medium");
        add("itemGroup.enchantfusion", "Enchant Fusion");
        add("item.enchantfusion.exp_orb_tier1", "Stardust");
        add("item.enchantfusion.exp_orb_tier2", "Star Gravel");
        add("item.enchantfusion.exp_orb_tier3", "Starstone");
        add("item.enchantfusion.exp_orb_tier4", "Meteorite");
        add("item.enchantfusion.exp_orb_tier5", "Star River");
        add("tooltip.enchantfusion.exp_orb", "Right-click to gain %d experience levels");
        add("enchantment.enchantfusion.empower", "Empower");
        add("enchantment.enchantfusion.frost_aspect", "Frost Aspect");
        add("enchantment.enchantfusion.poison_aspect", "Poison Aspect");
        add("enchantment.enchantfusion.weakness_aspect", "Weakness Aspect");
        add("enchantment.enchantfusion.slowness_aspect", "Slowness Aspect");
        add("enchantment.enchantfusion.sweeping_aura", "Rending Blade");
        add("enchantment.enchantfusion.fire_edge", "Fire Edge");
        add("enchantment.enchantfusion.frost_edge", "Frost Edge");
        add("enchantment.enchantfusion.poison_edge", "Poison Edge");
        add("enchantment.enchantfusion.weakness_edge", "Weakness Edge");
        add("enchantment.enchantfusion.slowness_edge", "Slowness Edge");
        add("enchantment.enchantfusion.weakening_edge", "Weakening Edge");
        add("enchantment.enchantfusion.lifesteal", "Lifesteal");
        add("enchantment.enchantfusion.overheal", "Overheal");
        add("enchantment.enchantfusion.experience_power", "Experience Power");
        add("enchantment.enchantfusion.magic_protection", "Magic Protection");
        add("enchantment.enchantfusion.strength_blessing", "Strength Blessing");
        add("enchantment.enchantfusion.swiftness_blessing", "Swiftness Blessing");
        add("enchantment.enchantfusion.regeneration_blessing", "Regeneration Blessing");
        add("enchantment.enchantfusion.fire_resistance_blessing", "Fire Resistance Blessing");
        add("enchantment.enchantfusion.water_breathing_blessing", "Water Breathing Blessing");
        add("enchantment.enchantfusion.night_vision_blessing", "Night Vision Blessing");
        add("enchantment.enchantfusion.leaping_blessing", "Leaping Blessing");
        add("enchantment.enchantfusion.slow_falling_blessing", "Slow Falling Blessing");
        add("enchantment.enchantfusion.blessed_body", "Blessed Body");
        add("enchantment.enchantfusion.blessing_power", "Blessing Power");
        add("enchantment.enchantfusion.frost_arrow", "Frost Arrow");
        add("enchantment.enchantfusion.poison_arrow", "Venom Arrow");
        add("enchantment.enchantfusion.weakness_arrow", "Weakness Arrow");
        add("enchantment.enchantfusion.slowness_arrow", "Slowing Arrow");
        add("enchantment.enchantfusion.fractured_arrow", "Fractured Arrow");
        add("enchantment.enchantfusion.flame_shot", "Flame Shot");
        add("enchantment.enchantfusion.frost_shot", "Frost Shot");
        add("enchantment.enchantfusion.venom_shot", "Venom Shot");
        add("enchantment.enchantfusion.weaken_shot", "Weakening Shot");
        add("enchantment.enchantfusion.hindering_shot", "Hindering Shot");
        add("enchantment.enchantfusion.weakening_arrow", "Weakening Arrow");
        add("enchantment.enchantfusion.blessing_shot", "Blessing Shot");
        add("enchantment.enchantfusion.fire_thorns", "Fire Thorns");
        add("enchantment.enchantfusion.frost_thorns", "Frost Thorns");
        add("enchantment.enchantfusion.poison_thorns", "Venom Thorns");
        add("enchantment.enchantfusion.weakness_thorns", "Weakening Thorns");
        add("enchantment.enchantfusion.slowness_thorns", "Hindering Thorns");
        add("enchantment.enchantfusion.fractured_armor", "Fractured Armor");
        add("enchantment.enchantfusion.reflective_armor", "Reflective Armor");
        add("enchantment.enchantfusion.poseidon_wrath", "Poseidon's Wrath");
        add("enchantment.enchantfusion.prone", "Prone");
        add("enchantment.enchantfusion.timber", "Timber");
        add("enchantment.enchantfusion.vein_mining", "Vein Mining");
        add("enchantment.enchantfusion.beheading", "Beheading");
        add("enchantment.enchantfusion.satiety", "Satiety");
        add("enchantment.enchantfusion.ripen", "Ripening");
        add("enchantment.enchantfusion.harvest", "Harvest");
        add("enchantment.enchantfusion.chain_harvest", "Chain Harvest");
        add("enchantment.enchantfusion.quick_shear", "Quick Shear");
        add("enchantment.enchantfusion.wool_bounty", "Wool Bounty");
        add("enchantment.enchantfusion.bountiful_catch", "Bountiful Catch");
        add("enchantment.enchantfusion.clear_water", "Clear Water");
        add("enchantment.enchantfusion.durable_angler", "Durable Angler");
        // anvil conflict toggle + JEI category
        add("key.categories.enchantfusion", "EnchantFusion");
        add("key.enchantfusion.toggle_conflict", "Toggle conflicting enchant merging (anvil)");
        add("message.enchantfusion.conflict_allowed", "Anvil: conflicting enchantments may be merged");
        add("message.enchantfusion.conflict_strict", "Anvil: vanilla incompatibility restored");
        add("gui.enchantfusion.conflict_allowed", "Conflicting enchants: allowed (V)");
        add("gui.enchantfusion.conflict_strict", "Conflicting enchants: vanilla (V)");
        add("jei.enchantfusion.fusion", "Enchant Fusion");
        add("jei.enchantfusion.cost", "Requires %s levels");
    }
}
