package com.lazybones.enchantfusion.data.providers;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.lazybones.enchantfusion.EnchantFusion;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraftforge.common.data.ExistingFileHelper;

import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

public class FusionRecipeProvider implements DataProvider {
    private final DataGenerator generator;
    public FusionRecipeProvider(DataGenerator generator, ExistingFileHelper helper) {
        this.generator = generator;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        Path dir = generator.getPackOutput().getOutputFolder()
                .resolve("data")
                .resolve(EnchantFusion.MOD_ID)
                .resolve("fusion_recipes");

        return CompletableFuture.allOf(
                DataProvider.saveStable(cache, buildEmpower(), dir.resolve("empower.json")),
                DataProvider.saveStable(cache, buildFrostAspect(), dir.resolve("frost_aspect.json")),
                DataProvider.saveStable(cache, buildPoisonAspect(), dir.resolve("poison_aspect.json")),
                DataProvider.saveStable(cache, buildWeaknessAspect(), dir.resolve("weakness_aspect.json")),
                DataProvider.saveStable(cache, buildSlownessAspect(), dir.resolve("slowness_aspect.json")),
                DataProvider.saveStable(cache, buildSweepingAura(), dir.resolve("sweeping_aura.json")),
                DataProvider.saveStable(cache, buildWeakeningEdge(), dir.resolve("weakening_edge.json")),
                DataProvider.saveStable(cache, buildLifesteal(), dir.resolve("lifesteal.json")),
                DataProvider.saveStable(cache, buildOverheal(), dir.resolve("overheal.json")),
                DataProvider.saveStable(cache, buildExperiencePower(), dir.resolve("experience_power.json")),
                DataProvider.saveStable(cache, buildMagicProtection(), dir.resolve("magic_protection.json")),
                // 药水祝福系：经验修补书 + 正面药水 → 对应祝福书
                DataProvider.saveStable(cache, buildBlessing("minecraft:strength", "enchantfusion:strength_blessing"), dir.resolve("strength_blessing.json")),
                DataProvider.saveStable(cache, buildBlessing("minecraft:swiftness", "enchantfusion:swiftness_blessing"), dir.resolve("swiftness_blessing.json")),
                DataProvider.saveStable(cache, buildBlessing("minecraft:regeneration", "enchantfusion:regeneration_blessing"), dir.resolve("regeneration_blessing.json")),
                DataProvider.saveStable(cache, buildBlessing("minecraft:fire_resistance", "enchantfusion:fire_resistance_blessing"), dir.resolve("fire_resistance_blessing.json")),
                DataProvider.saveStable(cache, buildBlessing("minecraft:water_breathing", "enchantfusion:water_breathing_blessing"), dir.resolve("water_breathing_blessing.json")),
                DataProvider.saveStable(cache, buildBlessing("minecraft:night_vision", "enchantfusion:night_vision_blessing"), dir.resolve("night_vision_blessing.json")),
                DataProvider.saveStable(cache, buildBlessing("minecraft:leaping", "enchantfusion:leaping_blessing"), dir.resolve("leaping_blessing.json")),
                DataProvider.saveStable(cache, buildBlessing("minecraft:slow_falling", "enchantfusion:slow_falling_blessing"), dir.resolve("slow_falling_blessing.json")),
                // 8 本祝福书 + 融合介质 → 祝福之躯
                DataProvider.saveStable(cache, buildBlessedBody(), dir.resolve("blessed_body.json")),
                // 矢系列：火矢书 + 转化介质 → 冰/毒/弱/滞矢书
                DataProvider.saveStable(cache, buildArrowAspect("minecraft:powder_snow_bucket", null, "enchantfusion:frost_arrow"), dir.resolve("frost_arrow.json")),
                DataProvider.saveStable(cache, buildArrowAspect("minecraft:potion", "minecraft:poison", "enchantfusion:poison_arrow"), dir.resolve("poison_arrow.json")),
                DataProvider.saveStable(cache, buildArrowAspect("minecraft:potion", "minecraft:weakness", "enchantfusion:weakness_arrow"), dir.resolve("weakness_arrow.json")),
                DataProvider.saveStable(cache, buildArrowAspect("minecraft:potion", "minecraft:slowness", "enchantfusion:slowness_arrow"), dir.resolve("slowness_arrow.json")),
                // 火矢 + 冰/毒/弱/滞矢 + 融合介质 → 裂化之矢
                DataProvider.saveStable(cache, buildFracturedArrow(), dir.resolve("fractured_arrow.json")),
                // 5 本之矢 + 融合介质 → 弱化之矢
                DataProvider.saveStable(cache, buildWeakeningArrow(), dir.resolve("weakening_arrow.json")),
                // 荆棘家族：荆棘书 + 转化介质 → 5 种荆棘；5 荆棘 → 裂化之甲；荆棘 + 仙人掌 → 反伤之甲
                DataProvider.saveStable(cache, buildThornsAspect("minecraft:flint_and_steel", null, "enchantfusion:fire_thorns"), dir.resolve("fire_thorns.json")),
                DataProvider.saveStable(cache, buildThornsAspect("minecraft:powder_snow_bucket", null, "enchantfusion:frost_thorns"), dir.resolve("frost_thorns.json")),
                DataProvider.saveStable(cache, buildThornsAspect("minecraft:potion", "minecraft:poison", "enchantfusion:poison_thorns"), dir.resolve("poison_thorns.json")),
                DataProvider.saveStable(cache, buildThornsAspect("minecraft:potion", "minecraft:weakness", "enchantfusion:weakness_thorns"), dir.resolve("weakness_thorns.json")),
                DataProvider.saveStable(cache, buildThornsAspect("minecraft:potion", "minecraft:slowness", "enchantfusion:slowness_thorns"), dir.resolve("slowness_thorns.json")),
                DataProvider.saveStable(cache, buildFracturedArmor(), dir.resolve("fractured_armor.json")),
                DataProvider.saveStable(cache, buildReflectiveArmor(), dir.resolve("reflective_armor.json")),
                // 三叉戟：忠诚 + 引雷 + 激流 + 穿刺 四本 + 融合介质 → 海神之怒
                DataProvider.saveStable(cache, buildPoseidonWrath(), dir.resolve("poseidon_wrath.json")),
                // 便利分支：绑定诅咒书 + 面包 → 饱食（匍行/连伐走代码分支，因为介质要认"任意羊毛/任意斧"）
                DataProvider.saveStable(cache, buildSatiety(), dir.resolve("satiety.json")),
                // 锄头：绑定诅咒书 + 骨粉 → 催熟，绑定诅咒书 + 剪刀 → 收割，收割书 + 南瓜 → 连锁收割
                DataProvider.saveStable(cache, buildRipen(), dir.resolve("ripen.json")),
                DataProvider.saveStable(cache, buildHarvest(), dir.resolve("harvest.json")),
                DataProvider.saveStable(cache, buildChainHarvest(), dir.resolve("chain_harvest.json")),
                // 钓鱼竿：消失诅咒书 + 睡莲 → 净水，经验修补书 + 线 → 久钓
                DataProvider.saveStable(cache, buildClearWater(), dir.resolve("clear_water.json")),
                DataProvider.saveStable(cache, buildDurableAngler(), dir.resolve("durable_angler.json"))
        );
    }

    private JsonObject buildEmpower() {
        JsonObject json = new JsonObject();
        json.addProperty("catalyst", "enchantfusion:fusion_medium");
        JsonArray inputs = new JsonArray();
        inputs.add("minecraft:sharpness");
        inputs.add("minecraft:smite");
        inputs.add("minecraft:bane_of_arthropods");
        inputs.add("minecraft:power");
        inputs.add("minecraft:impaling");
        json.add("input_enchants", inputs);
        JsonObject outputs = new JsonObject();
        outputs.addProperty("enchantfusion:empower", 5);
        json.add("output_enchants", outputs);
        json.addProperty("level_mode", "max_input");
        json.addProperty("output_count", 1);
        json.addProperty("cost_per_level", 10);
        return json;
    }

    // -------------------- 4条转化配方 --------------------
    private JsonObject buildFrostAspect() {
        JsonObject json = new JsonObject();
        json.addProperty("catalyst", "minecraft:powder_snow_bucket");
        JsonArray inputs = new JsonArray();
        inputs.add("minecraft:fire_aspect");
        json.add("input_enchants", inputs);
        JsonObject outputs = new JsonObject();
        outputs.addProperty("enchantfusion:frost_aspect",2);
        json.add("output_enchants", outputs);
        json.addProperty("level_mode","max_input");
        json.addProperty("output_count",1);
        json.addProperty("cost_per_level",8);
        return json;
    }

    private JsonObject buildPoisonAspect() {
        JsonObject json = new JsonObject();
        json.addProperty("catalyst", "minecraft:potion");
        json.addProperty("catalyst_variant", "minecraft:poison");
        JsonArray inputs = new JsonArray();
        inputs.add("minecraft:fire_aspect");
        json.add("input_enchants", inputs);
        JsonObject outputs = new JsonObject();
        outputs.addProperty("enchantfusion:poison_aspect",2);
        json.add("output_enchants", outputs);
        json.addProperty("level_mode","max_input");
        json.addProperty("output_count",1);
        json.addProperty("cost_per_level",8);
        return json;
    }

    private JsonObject buildWeaknessAspect() {
        JsonObject json = new JsonObject();
        json.addProperty("catalyst", "minecraft:potion");
        json.addProperty("catalyst_variant", "minecraft:weakness");
        JsonArray inputs = new JsonArray();
        inputs.add("minecraft:fire_aspect");
        json.add("input_enchants", inputs);
        JsonObject outputs = new JsonObject();
        outputs.addProperty("enchantfusion:weakness_aspect",2);
        json.add("output_enchants", outputs);
        json.addProperty("level_mode","max_input");
        json.addProperty("output_count",1);
        json.addProperty("cost_per_level",8);
        return json;
    }

    private JsonObject buildSlownessAspect() {
        JsonObject json = new JsonObject();
        json.addProperty("catalyst", "minecraft:potion");
        json.addProperty("catalyst_variant", "minecraft:slowness");
        JsonArray inputs = new JsonArray();
        inputs.add("minecraft:fire_aspect");
        json.add("input_enchants", inputs);
        JsonObject outputs = new JsonObject();
        outputs.addProperty("enchantfusion:slowness_aspect",2);
        json.add("output_enchants", outputs);
        json.addProperty("level_mode","max_input");
        json.addProperty("output_count",1);
        json.addProperty("cost_per_level",8);
        return json;
    }
    private JsonObject buildSweepingAura() {
        JsonObject json = new JsonObject();
        json.addProperty("catalyst", "enchantfusion:fusion_medium");
        JsonArray inputs = new JsonArray();
        inputs.add("minecraft:fire_aspect");
        inputs.add("minecraft:sweeping");
        inputs.add("enchantfusion:frost_aspect");
        inputs.add("enchantfusion:poison_aspect");
        inputs.add("enchantfusion:weakness_aspect");
        inputs.add("enchantfusion:slowness_aspect");
        json.add("input_enchants", inputs);

        JsonObject outputs = new JsonObject();
        outputs.addProperty("enchantfusion:sweeping_aura",2);
        json.add("output_enchants", outputs);

        json.addProperty("level_mode","max_input");
        json.addProperty("output_count",1);
        json.addProperty("cost_per_level",15);
        return json;
    }

    /**
     * 5 本刃书 + 融合介质 → 弱化之刃附魔书。
     * 等级沿用原料里的最高等级（输入上限 II，所以实际产出 I/II 级）。
     */
    private JsonObject buildWeakeningEdge() {
        JsonObject json = new JsonObject();
        json.addProperty("catalyst", "enchantfusion:fusion_medium");
        JsonArray inputs = new JsonArray();
        inputs.add("enchantfusion:fire_edge");
        inputs.add("enchantfusion:frost_edge");
        inputs.add("enchantfusion:poison_edge");
        inputs.add("enchantfusion:weakness_edge");
        inputs.add("enchantfusion:slowness_edge");
        json.add("input_enchants", inputs);

        JsonObject outputs = new JsonObject();
        outputs.addProperty("enchantfusion:weakening_edge", 3);
        json.add("output_enchants", outputs);
        json.addProperty("level_mode", "max_input");
        json.addProperty("output_count", 1);
        json.addProperty("cost_per_level", 20);
        return json;
    }

    /**
     * 锋利书 + 治疗药水 → 吸血书。
     * 注意药水 ID 是 minecraft:healing（不是 instant_health —— 那是"效果"的名字，
     * 1.20.1 里效果叫 MobEffects.HEAL，到 1.20.5 才改名 INSTANT_HEALTH）。
     * 治疗药水有普通和强效两种（healing / strong_healing），
     * variantOf 会把 strong_ 前缀归一化掉，所以两种都能命中这条配方。
     */
    private JsonObject buildLifesteal() {
        JsonObject json = new JsonObject();
        json.addProperty("catalyst", "minecraft:potion");
        json.addProperty("catalyst_variant", "minecraft:healing");
        JsonArray inputs = new JsonArray();
        inputs.add("minecraft:sharpness");
        json.add("input_enchants", inputs);

        JsonObject outputs = new JsonObject();
        outputs.addProperty("enchantfusion:lifesteal", 5);
        json.add("output_enchants", outputs);
        json.addProperty("level_mode", "max_input");
        json.addProperty("output_count", 1);
        json.addProperty("cost_per_level", 10);
        return json;
    }

    /**
     * 锋利书 + 再生药水 → 过量治疗书。
     * 再生药水同样是 long_/strong_ 前缀归一化成 minecraft:regeneration。
     */
    private JsonObject buildOverheal() {
        JsonObject json = new JsonObject();
        json.addProperty("catalyst", "minecraft:potion");
        json.addProperty("catalyst_variant", "minecraft:regeneration");
        JsonArray inputs = new JsonArray();
        inputs.add("minecraft:sharpness");
        json.add("input_enchants", inputs);

        JsonObject outputs = new JsonObject();
        outputs.addProperty("enchantfusion:overheal", 3);
        json.add("output_enchants", outputs);
        json.addProperty("level_mode", "max_input");
        json.addProperty("output_count", 1);
        json.addProperty("cost_per_level", 10);
        return json;
    }

    /**
     * 锋利书 + 附魔之瓶（minecraft:experience_bottle）→ 经验之力书。
     * 附魔之瓶是普通物品，没有子类型，所以不写 catalyst_variant。
     */
    private JsonObject buildExperiencePower() {
        JsonObject json = new JsonObject();
        json.addProperty("catalyst", "minecraft:experience_bottle");
        JsonArray inputs = new JsonArray();
        inputs.add("minecraft:sharpness");
        json.add("input_enchants", inputs);

        JsonObject outputs = new JsonObject();
        outputs.addProperty("enchantfusion:experience_power", 5);
        json.add("output_enchants", outputs);
        json.addProperty("level_mode", "max_input");
        json.addProperty("output_count", 1);
        json.addProperty("cost_per_level", 10);
        return json;
    }

    /**
     * 保护书 + 伤害药水 → 魔法保护书。
     * 伤害药水是 minecraft:harming，强效版 strong_harming 归一化成 harming。
     */
    private JsonObject buildMagicProtection() {
        JsonObject json = new JsonObject();
        json.addProperty("catalyst", "minecraft:potion");
        json.addProperty("catalyst_variant", "minecraft:harming");
        JsonArray inputs = new JsonArray();
        inputs.add("minecraft:protection");
        json.add("input_enchants", inputs);

        JsonObject outputs = new JsonObject();
        outputs.addProperty("enchantfusion:magic_protection", 4);
        json.add("output_enchants", outputs);
        json.addProperty("level_mode", "max_input");
        json.addProperty("output_count", 1);
        json.addProperty("cost_per_level", 10);
        return json;
    }

    /**
     * 药水祝福系：绑定诅咒书 + 正面药水 → 对应祝福书（诅咒换祝福）。
     * 产出的书固定是 1 级（max_input 取原料最高等级，绑定诅咒只有 I），
     * 想要 II / III 级要走"书 + 书"合并把等级顶上去。
     */
    private JsonObject buildBlessing(String potionVariant, String enchantId) {
        JsonObject json = new JsonObject();
        json.addProperty("catalyst", "minecraft:potion");
        json.addProperty("catalyst_variant", potionVariant);
        JsonArray inputs = new JsonArray();
        inputs.add("minecraft:binding_curse");
        json.add("input_enchants", inputs);

        JsonObject outputs = new JsonObject();
        outputs.addProperty(enchantId, 3);
        json.add("output_enchants", outputs);
        json.addProperty("level_mode", "max_input");
        json.addProperty("output_count", 1);
        json.addProperty("cost_per_level", 10);
        return json;
    }

    /**
     * 祝福之躯：8 本祝福书 + 融合介质 → 一本一次挂满 8 种永久药水效果的护甲附魔书。
     * 8 个祝福之间互不排斥，所以能合法塞进同一本书。
     */
    private JsonObject buildBlessedBody() {
        JsonObject json = new JsonObject();
        json.addProperty("catalyst", "enchantfusion:fusion_medium");
        JsonArray inputs = new JsonArray();
        inputs.add("enchantfusion:strength_blessing");
        inputs.add("enchantfusion:swiftness_blessing");
        inputs.add("enchantfusion:regeneration_blessing");
        inputs.add("enchantfusion:fire_resistance_blessing");
        inputs.add("enchantfusion:water_breathing_blessing");
        inputs.add("enchantfusion:night_vision_blessing");
        inputs.add("enchantfusion:leaping_blessing");
        inputs.add("enchantfusion:slow_falling_blessing");
        json.add("input_enchants", inputs);

        JsonObject outputs = new JsonObject();
        outputs.addProperty("enchantfusion:blessed_body", 3);
        json.add("output_enchants", outputs);
        json.addProperty("level_mode", "max_input");
        json.addProperty("output_count", 1);
        json.addProperty("cost_per_level", 20);
        return json;
    }

    /**
     * 矢系列：火矢书 + 转化介质 → 冰矢 / 毒矢 / 弱矢 / 滞矢书。
     * 转化介质可以是普通物品（细雪桶，无 variant），也可以是带药水子类型的药水。
     */
    private JsonObject buildArrowAspect(String catalyst, String catalystVariant, String enchantId) {
        JsonObject json = new JsonObject();
        json.addProperty("catalyst", catalyst);
        if (catalystVariant != null) {
            json.addProperty("catalyst_variant", catalystVariant);
        }
        JsonArray inputs = new JsonArray();
        inputs.add("minecraft:flame");
        json.add("input_enchants", inputs);

        JsonObject outputs = new JsonObject();
        outputs.addProperty(enchantId, 2);
        json.add("output_enchants", outputs);
        json.addProperty("level_mode", "max_input");
        json.addProperty("output_count", 1);
        json.addProperty("cost_per_level", 8);
        return json;
    }

    /**
     * 裂化之矢：火矢 + 冰矢 + 毒矢 + 弱矢 + 滞矢 五本书 + 融合介质 → 弓版裂化之刃。
     */
    private JsonObject buildFracturedArrow() {
        JsonObject json = new JsonObject();
        json.addProperty("catalyst", "enchantfusion:fusion_medium");
        JsonArray inputs = new JsonArray();
        inputs.add("minecraft:flame");
        inputs.add("enchantfusion:frost_arrow");
        inputs.add("enchantfusion:poison_arrow");
        inputs.add("enchantfusion:weakness_arrow");
        inputs.add("enchantfusion:slowness_arrow");
        json.add("input_enchants", inputs);

        JsonObject outputs = new JsonObject();
        outputs.addProperty("enchantfusion:fractured_arrow", 2);
        json.add("output_enchants", outputs);
        json.addProperty("level_mode", "max_input");
        json.addProperty("output_count", 1);
        json.addProperty("cost_per_level", 15);
        return json;
    }

    /**
     * 弱化之矢：炎火/寒冰/蚀毒/虚弱/迟滞 五本之矢书 + 融合介质 → 弓版弱化之刃。
     */
    private JsonObject buildWeakeningArrow() {
        JsonObject json = new JsonObject();
        json.addProperty("catalyst", "enchantfusion:fusion_medium");
        JsonArray inputs = new JsonArray();
        inputs.add("enchantfusion:flame_shot");
        inputs.add("enchantfusion:frost_shot");
        inputs.add("enchantfusion:venom_shot");
        inputs.add("enchantfusion:weaken_shot");
        inputs.add("enchantfusion:hindering_shot");
        json.add("input_enchants", inputs);

        JsonObject outputs = new JsonObject();
        outputs.addProperty("enchantfusion:weakening_arrow", 3);
        json.add("output_enchants", outputs);
        json.addProperty("level_mode", "max_input");
        json.addProperty("output_count", 1);
        json.addProperty("cost_per_level", 20);
        return json;
    }

    /**
     * 荆棘家族：原版荆棘书 + 转化介质 → 对应荆棘书。
     * 介质可以是普通物品（打火石/细雪桶，无 variant），也可以是带药水子类型的药水。
     */
    private JsonObject buildThornsAspect(String catalyst, String catalystVariant, String enchantId) {
        JsonObject json = new JsonObject();
        json.addProperty("catalyst", catalyst);
        if (catalystVariant != null) {
            json.addProperty("catalyst_variant", catalystVariant);
        }
        JsonArray inputs = new JsonArray();
        inputs.add("minecraft:thorns");
        json.add("input_enchants", inputs);

        JsonObject outputs = new JsonObject();
        outputs.addProperty(enchantId, 3);
        json.add("output_enchants", outputs);
        json.addProperty("level_mode", "max_input");
        json.addProperty("output_count", 1);
        json.addProperty("cost_per_level", 10);
        return json;
    }

    /**
     * 裂化之甲：5 本荆棘书 + 融合介质 → 护甲版裂化之刃。
     */
    private JsonObject buildFracturedArmor() {
        JsonObject json = new JsonObject();
        json.addProperty("catalyst", "enchantfusion:fusion_medium");
        JsonArray inputs = new JsonArray();
        inputs.add("enchantfusion:fire_thorns");
        inputs.add("enchantfusion:frost_thorns");
        inputs.add("enchantfusion:poison_thorns");
        inputs.add("enchantfusion:weakness_thorns");
        inputs.add("enchantfusion:slowness_thorns");
        json.add("input_enchants", inputs);

        JsonObject outputs = new JsonObject();
        outputs.addProperty("enchantfusion:fractured_armor", 2);
        json.add("output_enchants", outputs);
        json.addProperty("level_mode", "max_input");
        json.addProperty("output_count", 1);
        json.addProperty("cost_per_level", 20);
        return json;
    }

    /**
     * 反伤之甲：荆棘书 + 仙人掌（普通物品介质）→ 按受伤百分比反弹。
     */
    private JsonObject buildReflectiveArmor() {
        JsonObject json = new JsonObject();
        json.addProperty("catalyst", "minecraft:cactus");
        JsonArray inputs = new JsonArray();
        inputs.add("minecraft:thorns");
        json.add("input_enchants", inputs);

        JsonObject outputs = new JsonObject();
        outputs.addProperty("enchantfusion:reflective_armor", 3);
        json.add("output_enchants", outputs);
        json.addProperty("level_mode", "max_input");
        json.addProperty("output_count", 1);
        json.addProperty("cost_per_level", 15);
        return json;
    }

    /**
     * 海神之怒：忠诚 + 引雷 + 激流 + 穿刺 四本书先合并成一本，再和融合介质融成海神之怒书。
     * 只有引雷、穿刺被真正吸收成效果；忠诚/激流只是占材料位，之后还能自己贴回去。
     */
    private JsonObject buildPoseidonWrath() {
        JsonObject json = new JsonObject();
        json.addProperty("catalyst", "enchantfusion:fusion_medium");
        JsonArray inputs = new JsonArray();
        inputs.add("minecraft:loyalty");
        inputs.add("minecraft:channeling");
        inputs.add("minecraft:riptide");
        inputs.add("minecraft:impaling");
        json.add("input_enchants", inputs);

        JsonObject outputs = new JsonObject();
        outputs.addProperty("enchantfusion:poseidon_wrath", 3);
        json.add("output_enchants", outputs);
        json.addProperty("level_mode", "max_input");
        json.addProperty("output_count", 1);
        json.addProperty("cost_per_level", 20);
        return json;
    }

    /**
     * 饱食：绑定诅咒书 + 面包 → 饱食书。
     * 和药水祝福系同一个根（绑定诅咒），用诅咒换便利；面包是普通物品，没有子类型。
     */
    private JsonObject buildSatiety() {
        JsonObject json = new JsonObject();
        json.addProperty("catalyst", "minecraft:bread");
        JsonArray inputs = new JsonArray();
        inputs.add("minecraft:binding_curse");
        json.add("input_enchants", inputs);

        JsonObject outputs = new JsonObject();
        outputs.addProperty("enchantfusion:satiety", 3);
        json.add("output_enchants", outputs);
        json.addProperty("level_mode", "max_input");
        json.addProperty("output_count", 1);
        json.addProperty("cost_per_level", 10);
        return json;
    }

    private JsonObject buildRipen() {
        JsonObject json = new JsonObject();
        json.addProperty("catalyst", "minecraft:bone_meal");
        JsonArray inputs = new JsonArray();
        inputs.add("minecraft:binding_curse");
        json.add("input_enchants", inputs);

        // 催熟给固定 3 级：绑定诅咒书本身只有 1 级，走 max_input 只会得到 1 级
        JsonObject outputs = new JsonObject();
        outputs.addProperty("enchantfusion:ripen", 3);
        json.add("output_enchants", outputs);
        json.addProperty("level_mode", "fixed");
        json.addProperty("output_count", 1);
        json.addProperty("cost", 15);
        return json;
    }

    private JsonObject buildHarvest() {
        JsonObject json = new JsonObject();
        json.addProperty("catalyst", "minecraft:shears");
        JsonArray inputs = new JsonArray();
        inputs.add("minecraft:binding_curse");
        json.add("input_enchants", inputs);

        // 收割是单级附魔，固定给 1 级
        JsonObject outputs = new JsonObject();
        outputs.addProperty("enchantfusion:harvest", 1);
        json.add("output_enchants", outputs);
        json.addProperty("level_mode", "fixed");
        json.addProperty("output_count", 1);
        json.addProperty("cost", 20);
        return json;
    }

    private JsonObject buildChainHarvest() {
        JsonObject json = new JsonObject();
        json.addProperty("catalyst", "minecraft:pumpkin");
        JsonArray inputs = new JsonArray();
        inputs.add("enchantfusion:harvest");
        json.add("input_enchants", inputs);

        // 收割书本身只有 1 级，走 max_input 也只会得到 1 级，这里直接给满
        JsonObject outputs = new JsonObject();
        outputs.addProperty("enchantfusion:chain_harvest", 3);
        json.add("output_enchants", outputs);
        json.addProperty("level_mode", "fixed");
        json.addProperty("output_count", 1);
        json.addProperty("cost", 20);
        return json;
    }

    private JsonObject buildClearWater() {
        JsonObject json = new JsonObject();
        json.addProperty("catalyst", "minecraft:lily_pad");
        JsonArray inputs = new JsonArray();
        inputs.add("minecraft:vanishing_curse");
        json.add("input_enchants", inputs);

        // 消失诅咒书只有 1 级，走 max_input 只会得到 1 级，这里直接给满
        JsonObject outputs = new JsonObject();
        outputs.addProperty("enchantfusion:clear_water", 3);
        json.add("output_enchants", outputs);
        json.addProperty("level_mode", "fixed");
        json.addProperty("output_count", 1);
        json.addProperty("cost", 20);
        return json;
    }

    private JsonObject buildDurableAngler() {
        JsonObject json = new JsonObject();
        json.addProperty("catalyst", "minecraft:string");
        JsonArray inputs = new JsonArray();
        inputs.add("minecraft:mending");
        json.add("input_enchants", inputs);

        // 1 级刚好抵平"钓上东西扣的 1 点"，再往上的等级要靠自己合书
        JsonObject outputs = new JsonObject();
        outputs.addProperty("enchantfusion:durable_angler", 1);
        json.add("output_enchants", outputs);
        json.addProperty("level_mode", "fixed");
        json.addProperty("output_count", 1);
        json.addProperty("cost", 20);
        return json;
    }

    @Override
    public String getName() {
        return "Fusion Recipes";
    }
}
