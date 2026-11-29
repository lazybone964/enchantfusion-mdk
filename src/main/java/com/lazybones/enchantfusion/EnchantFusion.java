package com.lazybones.enchantfusion;

import com.lazybones.enchantfusion.data.providers.*;
import com.lazybones.enchantfusion.enchantment.*;
import com.lazybones.enchantfusion.event.EnchantFusionEvents;
import com.lazybones.enchantfusion.item.custom.DecomposeMediumItem;
import com.lazybones.enchantfusion.item.custom.ExpTieredOrbItem;
import com.lazybones.enchantfusion.item.custom.FusionMediumItem;
import com.lazybones.enchantfusion.item.custom.CopyMediumItem;
import com.lazybones.enchantfusion.recipe.FusionRecipeManager;
import com.lazybones.enchantfusion.tab.EnchantFusionTabs;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(EnchantFusion.MOD_ID)
public class EnchantFusion {
    public static final String MOD_ID = "enchantfusion";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    public static final DeferredRegister<Enchantment> ENCHANTMENTS =
            DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, MOD_ID);
    public static final RegistryObject<Enchantment> EMPOWER = ENCHANTMENTS.register("empower",
            EmpowerEnchantment::new);
    public static final RegistryObject<Enchantment> FROST_ASPECT = ENCHANTMENTS.register("frost_aspect",
            FrostAspectEnchantment::new);
    public static final RegistryObject<Enchantment> POISON_ASPECT = ENCHANTMENTS.register("poison_aspect",
            PoisonAspectEnchantment::new);
    public static final RegistryObject<Enchantment> WEAKNESS_ASPECT = ENCHANTMENTS.register("weakness_aspect",
            WeaknessAspectEnchantment::new);
    public static final RegistryObject<Enchantment> SLOWNESS_ASPECT = ENCHANTMENTS.register("slowness_aspect",
            SlownessAspectEnchantment::new);
    // ===================== 矢系列（火矢书 + 转化介质 转化而来，弓版附加） =====================
    public static final RegistryObject<Enchantment> FROST_ARROW = ENCHANTMENTS.register("frost_arrow",
            () -> new ArrowAspectEnchantment(ArrowAspectEnchantment.Kind.FROST));
    public static final RegistryObject<Enchantment> POISON_ARROW = ENCHANTMENTS.register("poison_arrow",
            () -> new ArrowAspectEnchantment(ArrowAspectEnchantment.Kind.POISON));
    public static final RegistryObject<Enchantment> WEAKNESS_ARROW = ENCHANTMENTS.register("weakness_arrow",
            () -> new ArrowAspectEnchantment(ArrowAspectEnchantment.Kind.WEAKNESS));
    public static final RegistryObject<Enchantment> SLOWNESS_ARROW = ENCHANTMENTS.register("slowness_arrow",
            () -> new ArrowAspectEnchantment(ArrowAspectEnchantment.Kind.SLOWNESS));
    // 火矢 + 冰/毒/弱/滞矢 五本书 + 融合介质 → 裂化之矢
    public static final RegistryObject<Enchantment> FRACTURED_ARROW = ENCHANTMENTS.register("fractured_arrow",
            FracturedArrowEnchantment::new);
    // ===================== 之矢系列（矢书 + 任意剑 转化而来，弓版刃） =====================
    public static final RegistryObject<Enchantment> FLAME_SHOT = ENCHANTMENTS.register("flame_shot",
            () -> new ArrowEdgeEnchantment(ArrowEdgeEnchantment.Kind.FIRE));
    public static final RegistryObject<Enchantment> FROST_SHOT = ENCHANTMENTS.register("frost_shot",
            () -> new ArrowEdgeEnchantment(ArrowEdgeEnchantment.Kind.FROST));
    public static final RegistryObject<Enchantment> VENOM_SHOT = ENCHANTMENTS.register("venom_shot",
            () -> new ArrowEdgeEnchantment(ArrowEdgeEnchantment.Kind.POISON));
    public static final RegistryObject<Enchantment> WEAKEN_SHOT = ENCHANTMENTS.register("weaken_shot",
            () -> new ArrowEdgeEnchantment(ArrowEdgeEnchantment.Kind.WEAKNESS));
    public static final RegistryObject<Enchantment> HINDERING_SHOT = ENCHANTMENTS.register("hindering_shot",
            () -> new ArrowEdgeEnchantment(ArrowEdgeEnchantment.Kind.SLOWNESS));
    // 5 本之矢书 + 融合介质 → 弱化之矢；祝福之躯书 + 弓 → 祝福之矢
    public static final RegistryObject<Enchantment> WEAKENING_ARROW = ENCHANTMENTS.register("weakening_arrow",
            WeakeningArrowEnchantment::new);
    public static final RegistryObject<Enchantment> BLESSING_SHOT = ENCHANTMENTS.register("blessing_shot",
            BlessingShotEnchantment::new);
    public static final RegistryObject<Enchantment> SWEEPING_AURA = ENCHANTMENTS.register("sweeping_aura",
            SweepingAuraEnchantment::new);
    // ===================== 刃系列（附加书 + 剑 转化而来） =====================
    public static final RegistryObject<Enchantment> FIRE_EDGE = ENCHANTMENTS.register("fire_edge",
            () -> new EdgeEnchantment(EdgeEnchantment.Kind.FIRE));
    public static final RegistryObject<Enchantment> FROST_EDGE = ENCHANTMENTS.register("frost_edge",
            () -> new EdgeEnchantment(EdgeEnchantment.Kind.FROST));
    public static final RegistryObject<Enchantment> POISON_EDGE = ENCHANTMENTS.register("poison_edge",
            () -> new EdgeEnchantment(EdgeEnchantment.Kind.POISON));
    public static final RegistryObject<Enchantment> WEAKNESS_EDGE = ENCHANTMENTS.register("weakness_edge",
            () -> new EdgeEnchantment(EdgeEnchantment.Kind.WEAKNESS));
    public static final RegistryObject<Enchantment> SLOWNESS_EDGE = ENCHANTMENTS.register("slowness_edge",
            () -> new EdgeEnchantment(EdgeEnchantment.Kind.SLOWNESS));
    // 5 本刃书 + 融合介质 → 弱化之刃
    public static final RegistryObject<Enchantment> WEAKENING_EDGE = ENCHANTMENTS.register("weakening_edge",
            WeakeningEdgeEnchantment::new);
    // 锋利书 + 治疗药水 → 吸血
    public static final RegistryObject<Enchantment> LIFESTEAL = ENCHANTMENTS.register("lifesteal",
            LifestealEnchantment::new);
    // 锋利书 + 再生药水 → 过量治疗；锋利书 + 附魔之瓶 → 经验之力
    public static final RegistryObject<Enchantment> OVERHEAL = ENCHANTMENTS.register("overheal",
            OverhealEnchantment::new);
    public static final RegistryObject<Enchantment> EXPERIENCE_POWER = ENCHANTMENTS.register("experience_power",
            ExperiencePowerEnchantment::new);
    // 保护书 + 伤害药水 → 魔法保护
    public static final RegistryObject<Enchantment> MAGIC_PROTECTION = ENCHANTMENTS.register("magic_protection",
            MagicProtectionEnchantment::new);
    // ===================== 荆棘家族（护甲反制：荆棘书 + 转化介质） =====================
    public static final RegistryObject<Enchantment> FIRE_THORNS = ENCHANTMENTS.register("fire_thorns",
            () -> new ThornsAspectEnchantment(ThornsAspectEnchantment.Kind.FIRE));
    public static final RegistryObject<Enchantment> FROST_THORNS = ENCHANTMENTS.register("frost_thorns",
            () -> new ThornsAspectEnchantment(ThornsAspectEnchantment.Kind.FROST));
    public static final RegistryObject<Enchantment> POISON_THORNS = ENCHANTMENTS.register("poison_thorns",
            () -> new ThornsAspectEnchantment(ThornsAspectEnchantment.Kind.POISON));
    public static final RegistryObject<Enchantment> WEAKNESS_THORNS = ENCHANTMENTS.register("weakness_thorns",
            () -> new ThornsAspectEnchantment(ThornsAspectEnchantment.Kind.WEAKNESS));
    public static final RegistryObject<Enchantment> SLOWNESS_THORNS = ENCHANTMENTS.register("slowness_thorns",
            () -> new ThornsAspectEnchantment(ThornsAspectEnchantment.Kind.SLOWNESS));
    // 5 本荆棘书 + 融合介质 → 裂化之甲；荆棘书 + 仙人掌 → 反伤之甲
    public static final RegistryObject<Enchantment> FRACTURED_ARMOR = ENCHANTMENTS.register("fractured_armor",
            FracturedArmorEnchantment::new);
    public static final RegistryObject<Enchantment> REFLECTIVE_ARMOR = ENCHANTMENTS.register("reflective_armor",
            ReflectiveArmorEnchantment::new);
    // ===================== 三叉戟融合（忠诚 + 引雷 + 激流 + 穿刺 → 海神之怒） =====================
    // 只吃掉引雷和穿刺的效果；忠诚/激流不复刻，也不互斥，玩家可以自己再贴。
    public static final RegistryObject<Enchantment> POSEIDON_WRATH = ENCHANTMENTS.register("poseidon_wrath",
            PoseidonWrathEnchantment::new);
    // ===================== 药水祝福系（绑定诅咒书 + 正面药水 → 对应祝福书，穿甲永久 buff） =====================
    public static final RegistryObject<Enchantment> STRENGTH_BLESSING = ENCHANTMENTS.register("strength_blessing",
            () -> new PotionBlessingEnchantment(MobEffects.DAMAGE_BOOST));
    public static final RegistryObject<Enchantment> SWIFTNESS_BLESSING = ENCHANTMENTS.register("swiftness_blessing",
            () -> new PotionBlessingEnchantment(MobEffects.MOVEMENT_SPEED));
    public static final RegistryObject<Enchantment> REGENERATION_BLESSING = ENCHANTMENTS.register("regeneration_blessing",
            () -> new PotionBlessingEnchantment(MobEffects.REGENERATION));
    public static final RegistryObject<Enchantment> FIRE_RESISTANCE_BLESSING = ENCHANTMENTS.register("fire_resistance_blessing",
            () -> new PotionBlessingEnchantment(MobEffects.FIRE_RESISTANCE));
    public static final RegistryObject<Enchantment> WATER_BREATHING_BLESSING = ENCHANTMENTS.register("water_breathing_blessing",
            () -> new PotionBlessingEnchantment(MobEffects.WATER_BREATHING));
    public static final RegistryObject<Enchantment> NIGHT_VISION_BLESSING = ENCHANTMENTS.register("night_vision_blessing",
            () -> new PotionBlessingEnchantment(MobEffects.NIGHT_VISION));
    public static final RegistryObject<Enchantment> LEAPING_BLESSING = ENCHANTMENTS.register("leaping_blessing",
            () -> new PotionBlessingEnchantment(MobEffects.JUMP));
    public static final RegistryObject<Enchantment> SLOW_FALLING_BLESSING = ENCHANTMENTS.register("slow_falling_blessing",
            () -> new PotionBlessingEnchantment(MobEffects.SLOW_FALLING));
    // 8 本祝福书 + 融合介质 → 祝福之躯；祝福之躯书 + 任意剑 → 祝福之力
    public static final RegistryObject<Enchantment> BLESSED_BODY = ENCHANTMENTS.register("blessed_body",
            BlessedBodyEnchantment::new);
    public static final RegistryObject<Enchantment> BLESSING_POWER = ENCHANTMENTS.register("blessing_power",
            BlessingPowerEnchantment::new);
    // 融合介质
    public static final RegistryObject<Item> FUSION_MEDIUM = ITEMS.register("fusion_medium",
            () -> new FusionMediumItem(new Item.Properties()));
    // 删除旧的 ENCHANTED_SILVER_TOME
// 复制介质（C复制功能催化剂）
    public static final RegistryObject<Item> COPY_MEDIUM = ITEMS.register("copy_medium",
            () -> new CopyMediumItem(new Item.Properties()));
    // 拆解介质【新增】
    public static final RegistryObject<Item> DECOMPOSE_MEDIUM = ITEMS.register("decompose_medium",
            () -> new DecomposeMediumItem(new Item.Properties()));
    // ===================== 星尘系列经验物品 =====================
    public static final RegistryObject<Item> EXP_ORB_TIER1 = ITEMS.register("exp_orb_tier1",
            () -> new ExpTieredOrbItem(new Item.Properties(), 1));
    public static final RegistryObject<Item> EXP_ORB_TIER2 = ITEMS.register("exp_orb_tier2",
            () -> new ExpTieredOrbItem(new Item.Properties(), 5));
    public static final RegistryObject<Item> EXP_ORB_TIER3 = ITEMS.register("exp_orb_tier3",
            () -> new ExpTieredOrbItem(new Item.Properties(), 20));
    public static final RegistryObject<Item> EXP_ORB_TIER4 = ITEMS.register("exp_orb_tier4",
            () -> new ExpTieredOrbItem(new Item.Properties(), 50));
    public static final RegistryObject<Item> EXP_ORB_TIER5 = ITEMS.register("exp_orb_tier5",
            () -> new ExpTieredOrbItem(new Item.Properties(), 100));
    public EnchantFusion() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        // 附魔注册器必须一起挂到事件总线上，否则 EMPOWER 根本不会被注册
        ENCHANTMENTS.register(bus);
        // 注册独立的创造标签
        EnchantFusionTabs.CREATIVE_TABS.register(bus);

        bus.addListener(this::gatherData);

        MinecraftForge.EVENT_BUS.register(EnchantFusionEvents.class);
        MinecraftForge.EVENT_BUS.addListener(FusionRecipeManager.INSTANCE::onResourceReload);
    }

    private void gatherData(GatherDataEvent event) {
        var gen = event.getGenerator();
        var pack = event.getExistingFileHelper();

        gen.addProvider(event.includeServer(), new EFRecipeProvider(gen, pack));
        gen.addProvider(event.includeServer(), new EFZhLangProvider(gen, pack));
        gen.addProvider(event.includeClient(), new EFEnLangProvider(gen, pack));
        gen.addProvider(event.includeClient(), new EFItemModelProvider(gen, pack));
        gen.addProvider(event.includeServer(), new FusionRecipeProvider(gen, pack));
    }
}
