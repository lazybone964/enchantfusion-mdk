package com.lazybones.enchantfusion.data.providers;

import net.minecraft.data.DataGenerator;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.common.data.LanguageProvider;
import com.lazybones.enchantfusion.EnchantFusion;

public class EFZhLangProvider extends LanguageProvider {
    public EFZhLangProvider(DataGenerator gen, ExistingFileHelper helper) {
        super(gen.getPackOutput(), EnchantFusion.MOD_ID, "zh_cn");
    }

    @Override
    protected void addTranslations() {
        add("item.enchantfusion.fusion_medium", "融合介质");
        add("item.enchantfusion.copy_medium", "复制介质");
        add("item.enchantfusion.decompose_medium", "拆解介质");
        add("itemGroup.enchantfusion", "融合附魔");
        add("item.enchantfusion.exp_orb_tier1", "星尘");
        add("item.enchantfusion.exp_orb_tier2", "星砾");
        add("item.enchantfusion.exp_orb_tier3", "星石");
        add("item.enchantfusion.exp_orb_tier4", "陨星");
        add("item.enchantfusion.exp_orb_tier5", "星河");
        add("tooltip.enchantfusion.exp_orb", "右键使用，获得 %d 级经验");
        add("enchantment.enchantfusion.empower", "强化");
        add("enchantment.enchantfusion.frost_aspect", "霜冻附加");
        add("enchantment.enchantfusion.poison_aspect", "毒液附加");
        add("enchantment.enchantfusion.weakness_aspect", "虚弱附加");
        add("enchantment.enchantfusion.slowness_aspect", "迟缓附加");
        add("enchantment.enchantfusion.sweeping_aura", "裂化之刃");
        add("enchantment.enchantfusion.fire_edge", "炎刃");
        add("enchantment.enchantfusion.frost_edge", "冰刃");
        add("enchantment.enchantfusion.poison_edge", "毒刃");
        add("enchantment.enchantfusion.weakness_edge", "虚刃");
        add("enchantment.enchantfusion.slowness_edge", "迟刃");
        add("enchantment.enchantfusion.weakening_edge", "弱化之刃");
        add("enchantment.enchantfusion.lifesteal", "吸血");
        add("enchantment.enchantfusion.overheal", "过量治疗");
        add("enchantment.enchantfusion.experience_power", "经验之力");
        add("enchantment.enchantfusion.magic_protection", "魔法保护");
        add("enchantment.enchantfusion.strength_blessing", "力量祝福");
        add("enchantment.enchantfusion.swiftness_blessing", "迅捷祝福");
        add("enchantment.enchantfusion.regeneration_blessing", "再生祝福");
        add("enchantment.enchantfusion.fire_resistance_blessing", "抗火祝福");
        add("enchantment.enchantfusion.water_breathing_blessing", "水下呼吸祝福");
        add("enchantment.enchantfusion.night_vision_blessing", "夜视祝福");
        add("enchantment.enchantfusion.leaping_blessing", "跳跃祝福");
        add("enchantment.enchantfusion.slow_falling_blessing", "缓降祝福");
        add("enchantment.enchantfusion.blessed_body", "祝福之躯");
        add("enchantment.enchantfusion.blessing_power", "祝福之力");
        add("enchantment.enchantfusion.frost_arrow", "冰矢");
        add("enchantment.enchantfusion.poison_arrow", "毒矢");
        add("enchantment.enchantfusion.weakness_arrow", "弱矢");
        add("enchantment.enchantfusion.slowness_arrow", "滞矢");
        add("enchantment.enchantfusion.fractured_arrow", "裂化之矢");
        add("enchantment.enchantfusion.flame_shot", "炎火之矢");
        add("enchantment.enchantfusion.frost_shot", "寒冰之矢");
        add("enchantment.enchantfusion.venom_shot", "蚀毒之矢");
        add("enchantment.enchantfusion.weaken_shot", "虚弱之矢");
        add("enchantment.enchantfusion.hindering_shot", "迟滞之矢");
        add("enchantment.enchantfusion.weakening_arrow", "弱化之矢");
        add("enchantment.enchantfusion.blessing_shot", "祝福之矢");
        add("enchantment.enchantfusion.fire_thorns", "火焰荆棘");
        add("enchantment.enchantfusion.frost_thorns", "霜冻荆棘");
        add("enchantment.enchantfusion.poison_thorns", "毒液荆棘");
        add("enchantment.enchantfusion.weakness_thorns", "虚弱荆棘");
        add("enchantment.enchantfusion.slowness_thorns", "迟滞荆棘");
        add("enchantment.enchantfusion.fractured_armor", "裂化之甲");
        add("enchantment.enchantfusion.reflective_armor", "反伤之甲");
        add("enchantment.enchantfusion.poseidon_wrath", "海神之怒");
    }
}
