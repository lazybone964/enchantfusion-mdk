package com.lazybones.enchantfusion.event;

import com.lazybones.enchantfusion.EnchantFusion;
import com.lazybones.enchantfusion.recipe.FusionRecipe;
import com.lazybones.enchantfusion.recipe.FusionRecipeManager;
import com.lazybones.enchantfusion.enchantment.BlessedBodyEnchantment;
import com.lazybones.enchantfusion.enchantment.PotionBlessingEnchantment;
import com.lazybones.enchantfusion.util.EnchantHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class EnchantFusionEvents {
    private static final int COPY_COST = 30;
    private static final int COPY_RESULT_COUNT = 2;

    // 拆解消耗等级，与复制保持一致的正式数值（调试时曾临时改成 1）
    private static final int DECOMPOSE_COST = 20;

    // 霜冻附加：每级写入的冻结值。细雪冻结每 tick 衰减 2、到 140 算完全冻结，
    // 所以 240 相当于"约 6 秒的冻结窗口，其中 2.5 秒处于完全冻结（会吃冻结伤害）"
    private static final int FROST_TICKS_PER_LEVEL = 240;

    // 附加书 + 剑 转成刃的每级花费
    private static final int EDGE_CONVERT_COST_PER_LEVEL = 10;

    // 刃的增伤：目标处于对应状态时，每级 +20%（II 级 +40%），可叠加各刃自己那一份
    private static final float EDGE_DAMAGE_PER_LEVEL = 0.2f;

    // 弱化之刃：目标每有 1 层负面状态（含着火/冻结），每级 +8% 伤害；总增伤封顶 150%
    private static final float WEAKENING_EDGE_PER_STACK = 0.08f;
    private static final float WEAKENING_EDGE_MAX_BONUS = 1.5f;

    // 横扫的重入保护。横扫范围内调 living.hurt() 会再次触发 LivingHurtEvent，
    // 这里用 ThreadLocal 记住"当前正在横扫"，避免同一层递归再扫一轮
    // （不用普通 boolean，是因为服务端多线程/并发触发时 ThreadLocal 更安全）
    private static final ThreadLocal<Boolean> SWEEPING = ThreadLocal.withInitial(() -> Boolean.FALSE);

    // 吸血：每级按"实际造成的伤害"回血 10%（III 级 30%）
    private static final float LIFESTEAL_PERCENT_PER_LEVEL = 0.10f;

    // 过量治疗：命中时把伤害的 10% 用于治疗，溢出最大生命的部分转成黄心；
    // 黄心上限 = 最大生命 × (10% × 等级)，III 级 = 30% 最大生命的黄心
    private static final float OVERHEAL_GAIN_RATE = 0.10f;
    private static final float OVERHEAL_CAP_PER_LEVEL = 0.10f;

    // 经验之力：每级、每点经验等级 +1% 伤害（30 级 + I 级 = +30%），总加成封顶 +100%
    private static final float EXP_POWER_PER_XP_PER_LEVEL = 0.01f;
    private static final float EXP_POWER_MAX_BONUS = 1.0f;

    // 魔法保护：每级削减 8% 魔法伤害（IV 级 32%），总减免封顶 80%
    private static final float MAGIC_PROTECTION_PER_LEVEL = 0.08f;
    private static final float MAGIC_PROTECTION_MAX_REDUCTION = 0.8f;
    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    // 药水祝福：每 20 tick 检查一次（buff 是无限时长，本身不会倒计时，只在换装备/被临时药水顶掉后补上）
    private static final int BLESSING_REFRESH_INTERVAL = 20;

    // 祝福之力：身上每有 1 个正面效果，每级 +5% 伤害；总增伤封顶 150%
    private static final float BLESSING_POWER_PER_EFFECT_PER_LEVEL = 0.05f;
    private static final float BLESSING_POWER_MAX_BONUS = 1.5f;

    // 矢附魔：状态时长和近战附加同节奏（每级 3 秒 = 60 tick），强度永远是 amplifier 0
    private static final int ARROW_ASPECT_TICKS_PER_LEVEL = 60;

    // 箭上的附魔快照：箭一离弦就把弓上的附魔等级写进箭自己的 NBT，
    // 这样命中那一刻玩家手里拿的是什么武器都不影响判定。
    private static final String TAG_ARROW_FROST = "enchantfusion_arrow_frost";
    private static final String TAG_ARROW_POISON = "enchantfusion_arrow_poison";
    private static final String TAG_ARROW_WEAKNESS = "enchantfusion_arrow_weakness";
    private static final String TAG_ARROW_SLOWNESS = "enchantfusion_arrow_slowness";
    private static final String TAG_ARROW_FRACTURED = "enchantfusion_arrow_fractured";
    private static final String TAG_ARROW_SHOT_FIRE = "enchantfusion_arrow_shot_fire";
    private static final String TAG_ARROW_SHOT_FROST = "enchantfusion_arrow_shot_frost";
    private static final String TAG_ARROW_SHOT_POISON = "enchantfusion_arrow_shot_poison";
    private static final String TAG_ARROW_SHOT_WEAKNESS = "enchantfusion_arrow_shot_weakness";
    private static final String TAG_ARROW_SHOT_SLOWNESS = "enchantfusion_arrow_shot_slowness";
    private static final String TAG_ARROW_STAMPED = "enchantfusion_arrow_stamped";

    // 裂化之矢：范围和溅射倍率照抄裂化之刃（I 级半径 1、半伤；II 级半径 1.75、全伤），状态时长每级 80 tick
    private static final int FRACTURED_ARROW_TICKS_PER_LEVEL = 80;

    // 祝福之矢：口径和祝福之力一致——每个正面效果、每级 +5%，封顶 150%
    private static final String TAG_ARROW_WEAKENING = "enchantfusion_arrow_weakening";
    private static final String TAG_ARROW_BLESSING_SHOT = "enchantfusion_arrow_blessing_shot";

    // 荆棘家族：反击状态的时长和近战附加同节奏（每级 3 秒）
    private static final int THORNS_TICKS_PER_LEVEL = 60;
    // 反伤之甲：每级反弹所受伤的 20%（III 级 60%）
    private static final float REFLECTIVE_PER_LEVEL = 0.20f;
    // 裂化之甲：范围和倍率照抄裂化之刃，状态时长每级 80 tick
    private static final int FRACTURED_ARMOR_TICKS_PER_LEVEL = 80;
    // 海神之怒的穿刺：对水生生物每级 +2.5 伤害（和原版穿刺同口径）
    private static final float IMPALING_BONUS_PER_LEVEL = 2.5f;

    @SubscribeEvent
    public static void onAnvilUpdate(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        ItemStack right = event.getRight();
        if (left.isEmpty() || right.isEmpty()) {
            return;
        }

        boolean leftIsCopyMedium = (left.getItem() == EnchantFusion.COPY_MEDIUM.get());
        boolean rightIsCopyMedium = (right.getItem() == EnchantFusion.COPY_MEDIUM.get());

        // ==========复制介质逻辑============
        if (leftIsCopyMedium) {
            blockResult(event);
            return;
        }
        if (rightIsCopyMedium) {
            if (EnchantHelper.getEnchantMapOnlyBook(left).isEmpty()) {
                blockResult(event);
                return;
            }
            ItemStack resultBook = left.copy();
            resultBook.setCount(COPY_RESULT_COUNT);
            event.setOutput(resultBook);
            event.setCost(COPY_COST);
            event.setMaterialCost(1);
            return;
        }

        // ==========【新增】拆解介质分支，拆解介质仅允许放在右槽 ==========
        boolean rightIsDecomposeMedium = right.getItem() == EnchantFusion.DECOMPOSE_MEDIUM.get();
        if (rightIsDecomposeMedium) {
            Map<Enchantment, Integer> equipEnchantMap = EnchantHelper.getEnchantMapFromEquipment(left);
            // 左边不是附魔装备（无附魔 / 是附魔书）
            if (equipEnchantMap.isEmpty()) {
                blockResult(event);
                return;
            }
            ItemStack outBook = EnchantHelper.createFusionBook(equipEnchantMap);
            event.setOutput(outBook);
            event.setCost(DECOMPOSE_COST);
            event.setMaterialCost(1);
            return;
        }

        boolean leftIsBook = left.getItem() instanceof EnchantedBookItem;
        boolean rightIsBook = right.getItem() instanceof EnchantedBookItem;

        // ========== 附魔书 + 附魔书：只对“书”放宽互斥 ==========
        // 融合配方是按“附魔种类集合”匹配的，所以锋利/亡灵/节肢这类互斥附魔必须先塞进同一本书，
        // 而原版铁砧在这一步会直接判空产物。这里自己合并，忽略互斥，其余规则照原版来。
        if (leftIsBook && rightIsBook) {
            Map<Enchantment, Integer> rightMap = EnchantHelper.getEnchantMapOnlyBook(right);
            if (rightMap.isEmpty()) {
                // 空白的附魔书没有合并意义，交回原版处理（原版也不会产出东西）
                return;
            }
            Map<Enchantment, Integer> mergedMap = new LinkedHashMap<>(EnchantHelper.getEnchantMapOnlyBook(left));
            int enchantCost = 0;
            for (Map.Entry<Enchantment, Integer> entry : rightMap.entrySet()) {
                Enchantment ench = entry.getKey();
                int lvLeft = mergedMap.getOrDefault(ench, 0);
                int lvRight = entry.getValue();
                // 与原版书合并一致：同等级 +1，否则取较高者，且不超过该附魔最大等级
                int lvNew = Math.min(lvLeft == lvRight ? lvRight + 1 : Math.max(lvLeft, lvRight), ench.getMaxLevel());
                mergedMap.put(ench, lvNew);
                // 原版书合并的花费是稀有度权重折半后乘等级
                enchantCost += Math.max(1, ench.getRarity().getWeight() / 2) * lvNew;
            }

            ItemStack resultBook = EnchantHelper.createFusionBook(mergedMap);
            if (left.hasCustomHoverName()) {
                resultBook.setHoverName(left.getHoverName());
            }
            // 还原原版的累计修理惩罚，避免无限低价叠书
            resultBook.setRepairCost(AnvilMenu.calculateIncreasedRepairCost(
                    Math.max(left.getBaseRepairCost(), right.getBaseRepairCost())));

            event.setOutput(resultBook);
            event.setCost(Math.max(1, left.getBaseRepairCost() + right.getBaseRepairCost() + enchantCost));
            event.setMaterialCost(1);
            return;
        }

        // ========== 附加书 / 祝福之躯书 + 剑：转化成刃 / 祝福之力附魔书（左=附魔书，右=剑） ==========
        // 和前面 4 条转化配方同一个形状：书在左、介质在右，产物永远是一本【新附魔书】。
        // 火焰附加→炎刃、霜冻附加→冰刃、毒液附加→毒刃、虚弱附加→虚刃、迟缓附加→迟刃、祝福之躯→祝福之力。
        // 右侧的剑只当介质被消耗掉（materialCost 1），本身不参与产物。
        // 要求左侧书只有这一个附魔，避免一本"杂书"被莫名折成一种附魔；等级沿用书上的等级。
        if (leftIsBook && !rightIsBook && right.getItem() instanceof SwordItem) {
            Map<Enchantment, Integer> bookMap = EnchantHelper.getEnchantMapOnlyBook(left);
            if (bookMap.size() == 1) {
                Map.Entry<Enchantment, Integer> bookEnchant = bookMap.entrySet().iterator().next();
                Enchantment target = swordConversionTarget(bookEnchant.getKey());
                if (target != null) {
                    int level = Math.min(bookEnchant.getValue(), target.getMaxLevel());
                    ItemStack resultBook = EnchantHelper.createFusionBook(Map.of(target, level));

                    event.setOutput(resultBook);
                    event.setCost(EDGE_CONVERT_COST_PER_LEVEL * level);
                    // 消耗右槽的剑
                    event.setMaterialCost(1);
                    return;
                }
            }
        }

        // ========== 祝福之躯书 + 弓：转成祝福之矢（弓版祝福之力） ==========
        // 剑已经被祝福之力占用了，所以弓版用弓当介质，两条路各走各的，不会抢同一个键。
        if (leftIsBook && !rightIsBook && right.getItem() instanceof BowItem) {
            Map<Enchantment, Integer> bookMap = EnchantHelper.getEnchantMapOnlyBook(left);
            if (bookMap.size() == 1 && bookMap.containsKey(EnchantFusion.BLESSED_BODY.get())) {
                Enchantment target = EnchantFusion.BLESSING_SHOT.get();
                int level = Math.min(bookMap.get(EnchantFusion.BLESSED_BODY.get()), target.getMaxLevel());
                ItemStack resultBook = EnchantHelper.createFusionBook(Map.of(target, level));

                event.setOutput(resultBook);
                event.setCost(EDGE_CONVERT_COST_PER_LEVEL * level);
                // 消耗右槽的弓
                event.setMaterialCost(1);
                return;
            }
        }

        // ========== 装备 + 自带互斥附魔的书：整单屏蔽 ==========
        // 原版贴附魔书时只检查“书的附魔 vs 装备已有附魔”，不检查“书里各附魔之间”是否互斥。
        // 书一旦可以合法携带冲突附魔，这种书直接贴到剑上就会同时得到锋利+亡灵+节肢，
        // 所以原料书只能拿去融合，不允许直接贴装备。
        if (!leftIsBook && rightIsBook
                && hasInternalConflict(EnchantHelper.getEnchantMapOnlyBook(right))) {
            blockResult(event);
            return;
        }

        // ========== A/B JSON配方逻辑 ==========
        var catalystRl = ForgeRegistries.ITEMS.getKey(right.getItem());
        if (catalystRl == null) return;
        Set<Enchantment> inputEnchantSet = EnchantHelper.getEnchantTypeSetOnlyBook(left);
        if (inputEnchantSet.isEmpty()) return;
        FusionRecipe recipe = FusionRecipeManager.INSTANCE.getRecipe(
                catalystRl, FusionRecipeManager.variantOf(right), inputEnchantSet);
        if (recipe == null) return;

        Map<Enchantment, Integer> outputEnchants = resolveOutputEnchants(recipe, left);
        ItemStack resultBook = EnchantHelper.createFusionBook(outputEnchants);
        resultBook.setCount(recipe.outputCount());
        event.setOutput(resultBook);
        event.setCost(resolveCost(recipe, outputEnchants));
        event.setMaterialCost(1);
    }

    /**
     * 计算配方花费：
     * cost_per_level > 0 时按输出等级线性计价（1 级 10 级经验、2 级 20……5 级 50），
     * 否则回落到配方里写死的固定 cost。
     */
    private static int resolveCost(FusionRecipe recipe, Map<Enchantment, Integer> outputEnchants) {
        if (recipe.costPerLevel() <= 0) {
            return Math.max(1, recipe.cost());
        }
        int resultLevel = outputEnchants.values().stream().mapToInt(Integer::intValue).max().orElse(1);
        return Math.max(1, recipe.costPerLevel() * Math.max(1, resultLevel));
    }

    /**
     * 计算配方输出的附魔与等级。
     * 配方匹配只看附魔种类、不看等级，所以 max_input 模式的等级要在这里从原料书上补出来：
     * 取原料附魔中的最高等级，再按输出附魔自身的最大等级封顶
     * （五种原料最高 5 级，强化书上限也是 5，所以 5 就把强化顶满）。
     */
    private static Map<Enchantment, Integer> resolveOutputEnchants(FusionRecipe recipe, ItemStack inputBook) {
        Map<Enchantment, Integer> fixedMap = recipe.outputEnchants();
        if (recipe.levelMode() != FusionRecipe.LevelMode.MAX_INPUT) {
            return fixedMap;
        }
        Map<Enchantment, Integer> inputMap = EnchantHelper.getEnchantMapOnlyBook(inputBook);
        int maxInputLevel = inputMap.values().stream().mapToInt(Integer::intValue).max().orElse(1);
        Map<Enchantment, Integer> resolved = new LinkedHashMap<>();
        fixedMap.forEach((ench, ignoredLevel) ->
                resolved.put(ench, Math.max(1, Math.min(maxInputLevel, ench.getMaxLevel()))));
        return resolved;
    }

    /**
     * 判断一本书里的附魔是否互相排斥（任意两个不兼容即为 true）
     */
    private static boolean hasInternalConflict(Map<Enchantment, Integer> enchantMap) {
        List<Enchantment> list = new ArrayList<>(enchantMap.keySet());
        for (int i = 0; i < list.size(); i++) {
            for (int j = i + 1; j < list.size(); j++) {
                if (!list.get(i).isCompatibleWith(list.get(j))) {
                    return true;
                }
            }
        }
        return false;
    }

    // 【注意】这里不需要监听“点击输出槽”：
    // 1.20.1 的 AnvilMenu.onTake 在玩家取走产物的那一刻就会执行
    //     this.inputSlots.setItem(0, ItemStack.EMPTY);  —— 左侧装备必然被消耗，
    //     右侧按 setMaterialCost(1) 消耗 1 个拆解介质。
    // 另外 Forge 1.20.1 并没有 SlotClickEvent（那是别的加载器/高版本的写法），
    // 硬写只会编译不过，所以整段删掉。

    private static void blockResult(AnvilUpdateEvent event) {
        event.setCanceled(true);
        if (event.getPlayer().containerMenu instanceof AnvilMenu menu) {
            var resultSlot = menu.getSlot(AnvilMenu.RESULT_SLOT);
            if (resultSlot.hasItem()) {
                resultSlot.set(ItemStack.EMPTY);
            }
        }
    }

    @SubscribeEvent
    public static void onEntityKill(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof Player player && !player.level().isClientSide()) {
            var entity = event.getEntity();
            float maxHp = entity.getMaxHealth();
            ItemStack drop = ItemStack.EMPTY;
            float chance = 0f;

            if (maxHp > 0 && maxHp <= 20) {
                drop = new ItemStack(EnchantFusion.EXP_ORB_TIER1.get());
                chance = 0.35f;
            } else if (maxHp > 20 && maxHp <= 200) {
                drop = new ItemStack(EnchantFusion.EXP_ORB_TIER2.get());
                chance = 0.22f;
            } else if (maxHp > 200 && maxHp <= 1000) {
                drop = new ItemStack(EnchantFusion.EXP_ORB_TIER3.get());
                chance = 0.14f;
            } else if (maxHp > 1000 && maxHp <= 10000) {
                drop = new ItemStack(EnchantFusion.EXP_ORB_TIER4.get());
                chance = 0.07f;
            } else if (maxHp > 10000) {
                drop = new ItemStack(EnchantFusion.EXP_ORB_TIER5.get());
                chance = 0.03f;
            }

            if (!drop.isEmpty() && player.getRandom().nextFloat() < chance) {
                entity.spawnAtLocation(drop);
            }
        }
    }

    @SubscribeEvent
    public static void onEmpowerHurt(LivingHurtEvent event) {
        Entity attacker = event.getSource().getEntity();
        if (!(attacker instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        int level = EnchantmentHelper.getItemEnchantmentLevel(EnchantFusion.EMPOWER.get(), player.getMainHandItem());
        if (level <= 0 && event.getSource().getDirectEntity() instanceof ThrownTrident trident) {
            // 三叉戟已经飞出去了，玩家主手是空的，附魔在投出去的那把三叉戟自己身上
            level = EnchantmentHelper.getItemEnchantmentLevel(
                    EnchantFusion.EMPOWER.get(), thrownTridentItem(trident));
        }
        if (level <= 0) {
            return;
        }
        event.setAmount(event.getAmount() * (1f + 0.1f * level));
    }

    /**
     * 取投掷中的三叉戟对应的物品栈。
     * ThrownTrident#getPickupItem() 是 protected，外部调不到，只能让它自己写一次档：
     * addAdditionalSaveData 会把原物品存在 "Trident" 键里，读出来就是那把带附魔的三叉戟。
     */
    private static ItemStack thrownTridentItem(ThrownTrident trident) {
        CompoundTag tag = new CompoundTag();
        trident.saveWithoutId(tag);
        if (!tag.contains("Trident")) {
            return ItemStack.EMPTY;
        }
        return ItemStack.of(tag.getCompound("Trident"));
    }
    @SubscribeEvent
    public static void onAspectMeleeHit(LivingHurtEvent event){
        var source = event.getSource();
        var attacker = source.getEntity();
        var target = event.getEntity();
        if(!(attacker instanceof Player player) || player.level().isClientSide()) return;

        ItemStack weapon = player.getMainHandItem();

        int frostLv = EnchantmentHelper.getItemEnchantmentLevel(EnchantFusion.FROST_ASPECT.get(), weapon);
        int poisonLv = EnchantmentHelper.getItemEnchantmentLevel(EnchantFusion.POISON_ASPECT.get(), weapon);
        int weaknessLv = EnchantmentHelper.getItemEnchantmentLevel(EnchantFusion.WEAKNESS_ASPECT.get(), weapon);
        int slowLv = EnchantmentHelper.getItemEnchantmentLevel(EnchantFusion.SLOWNESS_ASPECT.get(), weapon);

        // 火焰附加是每级 4 秒燃烧，这里沿用同样的节奏（每级 4 秒）
        // 霜冻附加：1.20.1 没有 MobEffects.FROZEN（那是 1.20.2 之后才加的效果），
        // 细雪冻结走的是实体数据 TicksFrozen，机制在 LivingEntity.aiStep 里：
        //   1. 不在细雪中时每 tick 衰减 2，达到 140（getTicksRequiredToFreeze）算完全冻结
        //   2. 冻结百分比会追加移速惩罚（最多 -0.05，约等于移速减半）
        //   3. 完全冻结后每 40 tick 受 1 点冻结伤害，客户端同时渲染身上的霜冻层
        // 所以要"冻住一段时间"，得把冻结值设成 2 × 目标时长，让衰减到 0 的时间对上。
        if(frostLv > 0 && target.canFreeze()){
            applyFrost(target, FROST_TICKS_PER_LEVEL * frostLv);
        }
        if(poisonLv > 0){
            target.addEffect(new MobEffectInstance(MobEffects.POISON, poisonLv * 60,0));
        }
        if(weaknessLv > 0){
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, weaknessLv * 60,0));
        }
        if(slowLv > 0){
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, slowLv * 60,0));
        }
    }

    /**
     * 矢系列第一段：箭一出生（玩家拉弓放箭的那一瞬间）就把弓上的矢附魔等级记到箭自己身上。
     * 之所以要存快照而不是命中时现读弓，是因为箭飞出去的这一两秒里玩家完全可能切走武器，
     * 现读的话附魔就丢了。标记位保证从存档重新读出来的箭不会被覆盖成 0。
     */
    @SubscribeEvent
    public static void onArrowSpawn(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        if (!(event.getEntity() instanceof Arrow arrow)) {
            return;
        }
        if (!(arrow.getOwner() instanceof Player player)) {
            return;
        }
        CompoundTag tag = arrow.getPersistentData();
        if (tag.getBoolean(TAG_ARROW_STAMPED)) {
            return;
        }
        // 放箭时弓还在手上：先看主手，再看副手
        ItemStack bow = player.getMainHandItem();
        if (!(bow.getItem() instanceof BowItem)) {
            bow = player.getOffhandItem();
        }
        if (!(bow.getItem() instanceof BowItem)) {
            return;
        }

        tag.putBoolean(TAG_ARROW_STAMPED, true);
        int frost = EnchantmentHelper.getItemEnchantmentLevel(EnchantFusion.FROST_ARROW.get(), bow);
        int poison = EnchantmentHelper.getItemEnchantmentLevel(EnchantFusion.POISON_ARROW.get(), bow);
        int weakness = EnchantmentHelper.getItemEnchantmentLevel(EnchantFusion.WEAKNESS_ARROW.get(), bow);
        int slowness = EnchantmentHelper.getItemEnchantmentLevel(EnchantFusion.SLOWNESS_ARROW.get(), bow);
        int fractured = EnchantmentHelper.getItemEnchantmentLevel(EnchantFusion.FRACTURED_ARROW.get(), bow);
        int shotFire = EnchantmentHelper.getItemEnchantmentLevel(EnchantFusion.FLAME_SHOT.get(), bow);
        int shotFrost = EnchantmentHelper.getItemEnchantmentLevel(EnchantFusion.FROST_SHOT.get(), bow);
        int shotPoison = EnchantmentHelper.getItemEnchantmentLevel(EnchantFusion.VENOM_SHOT.get(), bow);
        int shotWeakness = EnchantmentHelper.getItemEnchantmentLevel(EnchantFusion.WEAKEN_SHOT.get(), bow);
        int shotSlowness = EnchantmentHelper.getItemEnchantmentLevel(EnchantFusion.HINDERING_SHOT.get(), bow);
        int weakening = EnchantmentHelper.getItemEnchantmentLevel(EnchantFusion.WEAKENING_ARROW.get(), bow);
        int blessingShot = EnchantmentHelper.getItemEnchantmentLevel(EnchantFusion.BLESSING_SHOT.get(), bow);
        if (frost > 0) {
            tag.putInt(TAG_ARROW_FROST, frost);
        }
        if (poison > 0) {
            tag.putInt(TAG_ARROW_POISON, poison);
        }
        if (weakness > 0) {
            tag.putInt(TAG_ARROW_WEAKNESS, weakness);
        }
        if (slowness > 0) {
            tag.putInt(TAG_ARROW_SLOWNESS, slowness);
        }
        if (fractured > 0) {
            tag.putInt(TAG_ARROW_FRACTURED, fractured);
        }
        if (shotFire > 0) {
            tag.putInt(TAG_ARROW_SHOT_FIRE, shotFire);
        }
        if (shotFrost > 0) {
            tag.putInt(TAG_ARROW_SHOT_FROST, shotFrost);
        }
        if (shotPoison > 0) {
            tag.putInt(TAG_ARROW_SHOT_POISON, shotPoison);
        }
        if (shotWeakness > 0) {
            tag.putInt(TAG_ARROW_SHOT_WEAKNESS, shotWeakness);
        }
        if (shotSlowness > 0) {
            tag.putInt(TAG_ARROW_SHOT_SLOWNESS, shotSlowness);
        }
        if (weakening > 0) {
            tag.putInt(TAG_ARROW_WEAKENING, weakening);
        }
        if (blessingShot > 0) {
            tag.putInt(TAG_ARROW_BLESSING_SHOT, blessingShot);
        }
    }

    /**
     * 矢系列第二段：箭打中实体时按箭上记的等级施加状态。
     * 时长/强度口径和近战附加完全一致（每级 3 秒、amplifier 0；冰矢走冻结值）。
     */
    @SubscribeEvent
    public static void onArrowAspectHit(LivingHurtEvent event) {
        if (!(event.getSource().getDirectEntity() instanceof Arrow arrow)) {
            return;
        }
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) {
            return;
        }
        CompoundTag tag = arrow.getPersistentData();
        int frost = tag.getInt(TAG_ARROW_FROST);
        int poison = tag.getInt(TAG_ARROW_POISON);
        int weakness = tag.getInt(TAG_ARROW_WEAKNESS);
        int slowness = tag.getInt(TAG_ARROW_SLOWNESS);

        if (frost > 0 && target.canFreeze()) {
            applyFrost(target, FROST_TICKS_PER_LEVEL * frost);
        }
        if (poison > 0) {
            target.addEffect(new MobEffectInstance(MobEffects.POISON, poison * ARROW_ASPECT_TICKS_PER_LEVEL, 0));
        }
        if (weakness > 0) {
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, weakness * ARROW_ASPECT_TICKS_PER_LEVEL, 0));
        }
        if (slowness > 0) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, slowness * ARROW_ASPECT_TICKS_PER_LEVEL, 0));
        }
    }

    /**
     * 裂化之矢：箭命中实体时，以该目标为中心炸一圈（范围/倍率/时长口径和近战的裂化之刃一致），
     * 范围内所有目标（含被命中的那一个）吃一份溅射伤害并被点满着火/冻结/中毒/虚弱/缓慢。
     * 不用重入保护：溅射伤害的来源是玩家近战，directEntity 不是箭，不会再次触发这里。
     */
    @SubscribeEvent
    public static void onFracturedArrowHit(LivingHurtEvent event) {
        if (!(event.getSource().getDirectEntity() instanceof Arrow arrow)) {
            return;
        }
        if (!(arrow.getOwner() instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        int level = arrow.getPersistentData().getInt(TAG_ARROW_FRACTURED);
        if (level <= 0) {
            return;
        }
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) {
            return;
        }

        double range = level == 1 ? 1.0D : 1.75D;
        float splashMultiplier = level == 1 ? 0.5F : 1.0F;
        int duration = level * FRACTURED_ARROW_TICKS_PER_LEVEL;
        float baseDamage = event.getAmount();

        AABB aabb = AABB.ofSize(target.position(), range, 2.0D, range);
        var list = player.level().getEntitiesOfClass(LivingEntity.class, aabb,
                EntitySelector.NO_CREATIVE_OR_SPECTATOR.and(e -> e != player));
        for (LivingEntity living : list) {
            living.hurt(player.damageSources().playerAttack(player), baseDamage * splashMultiplier);
            living.setSecondsOnFire(duration / 20);
            applyFrost(living, duration * 2);
            living.addEffect(new MobEffectInstance(MobEffects.POISON, duration, 0));
            living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, duration, 0));
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration, 0));
        }
    }

    /**
     * 之矢系列：弓版刃。箭命中时先按目标"命中之前"的状态结算增伤（每级 +20%），
     * 再把对应状态补上去，和刃的两段式节奏完全一致。等级从箭的 NBT 快照里取。
     */
    @SubscribeEvent
    public static void onArrowEdgeHit(LivingHurtEvent event) {
        if (!(event.getSource().getDirectEntity() instanceof Arrow arrow)) {
            return;
        }
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) {
            return;
        }
        CompoundTag tag = arrow.getPersistentData();
        int fire = tag.getInt(TAG_ARROW_SHOT_FIRE);
        int frost = tag.getInt(TAG_ARROW_SHOT_FROST);
        int poison = tag.getInt(TAG_ARROW_SHOT_POISON);
        int weakness = tag.getInt(TAG_ARROW_SHOT_WEAKNESS);
        int slowness = tag.getInt(TAG_ARROW_SHOT_SLOWNESS);
        if (fire + frost + poison + weakness + slowness <= 0) {
            return;
        }

        // 一、先结算增伤（判定用的是命中前的状态）
        float bonus = 0f;
        if (fire > 0 && target.isOnFire()) {
            bonus += EDGE_DAMAGE_PER_LEVEL * fire;
        }
        if (frost > 0 && target.getTicksFrozen() > 0) {
            bonus += EDGE_DAMAGE_PER_LEVEL * frost;
        }
        if (poison > 0 && target.hasEffect(MobEffects.POISON)) {
            bonus += EDGE_DAMAGE_PER_LEVEL * poison;
        }
        if (weakness > 0 && target.hasEffect(MobEffects.WEAKNESS)) {
            bonus += EDGE_DAMAGE_PER_LEVEL * weakness;
        }
        if (slowness > 0 && target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) {
            bonus += EDGE_DAMAGE_PER_LEVEL * slowness;
        }
        if (bonus > 0f) {
            event.setAmount(event.getAmount() * (1f + bonus));
        }

        // 二、再施加状态，时长与对应的矢附魔保持一致
        if (fire > 0) {
            target.setSecondsOnFire(4 * fire);
        }
        if (frost > 0 && target.canFreeze()) {
            applyFrost(target, FROST_TICKS_PER_LEVEL * frost);
        }
        if (poison > 0) {
            target.addEffect(new MobEffectInstance(MobEffects.POISON, poison * ARROW_ASPECT_TICKS_PER_LEVEL, 0));
        }
        if (weakness > 0) {
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, weakness * ARROW_ASPECT_TICKS_PER_LEVEL, 0));
        }
        if (slowness > 0) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, slowness * ARROW_ASPECT_TICKS_PER_LEVEL, 0));
        }
    }

    /**
     * 弱化之矢：弓版弱化之刃。按目标身上的负面状态层数给增伤，层数算法完全复用 debuffStacks，
     * 所以口径和近战那把一模一样（每个有害效果 amplifier+1 层，着火 +1、冻结 +1），封顶 +150%。
     */
    @SubscribeEvent
    public static void onWeakeningArrowHit(LivingHurtEvent event) {
        if (!(event.getSource().getDirectEntity() instanceof Arrow arrow)) {
            return;
        }
        int level = arrow.getPersistentData().getInt(TAG_ARROW_WEAKENING);
        if (level <= 0) {
            return;
        }
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) {
            return;
        }
        int stacks = debuffStacks(target);
        if (stacks <= 0) {
            return;
        }
        float bonus = Math.min(WEAKENING_EDGE_PER_STACK * level * stacks, WEAKENING_EDGE_MAX_BONUS);
        event.setAmount(event.getAmount() * (1f + bonus));
    }

    /**
     * 祝福之矢：弓版祝福之力。只看射手自己身上的正面效果个数，每个效果每级 +5%，封顶 +150%。
     * 射手从箭的 owner 拿，跟"手上有拿什么"无关。
     */
    @SubscribeEvent
    public static void onBlessingShotHit(LivingHurtEvent event) {
        if (!(event.getSource().getDirectEntity() instanceof Arrow arrow)) {
            return;
        }
        if (!(arrow.getOwner() instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        int level = arrow.getPersistentData().getInt(TAG_ARROW_BLESSING_SHOT);
        if (level <= 0) {
            return;
        }
        int effects = 0;
        for (MobEffectInstance instance : player.getActiveEffects()) {
            if (instance.getEffect().getCategory() == MobEffectCategory.BENEFICIAL) {
                effects++;
            }
        }
        if (effects <= 0) {
            return;
        }
        float bonus = Math.min(BLESSING_POWER_PER_EFFECT_PER_LEVEL * level * effects,
                BLESSING_POWER_MAX_BONUS);
        event.setAmount(event.getAmount() * (1f + bonus));
    }

    @SubscribeEvent
    public static void onSweepingAuraHit(LivingHurtEvent event) {
        var source = event.getSource();
        var attacker = source.getEntity();
        LivingEntity target = event.getEntity();
        if (!(attacker instanceof Player player) || player.level().isClientSide()) return;

        ItemStack mainHand = player.getMainHandItem();
        int auraLv = EnchantmentHelper.getItemEnchantmentLevel(EnchantFusion.SWEEPING_AURA.get(), mainHand);
        if (auraLv <= 0) return;

        double range = auraLv == 1 ? 1.0D : 1.75D;
        float sweepDamageMultiplier = auraLv == 1 ? 0.5F : 1.0F;
        int duration = auraLv * 80;

        // 重入保护：横扫里调 living.hurt() 会再次触发 LivingHurtEvent，
        // 如果不挡住，每个被扫到的目标都会再引发一轮横扫（虽然原版的无敌帧一般能在第两层掐断，
        // 但只要碰上 BYPASSES_COOLDOWN 的来源就会无限递归）。
        // 挡住之后，被扫到的目标照样能吃到刃/弱化之刃的增伤——那个是另一个处理器的事。
        if (SWEEPING.get()) {
            return;
        }
        SWEEPING.set(true);
        try {
            AABB aabb = AABB.ofSize(target.position(), range, 2.0D, range);
            var list = player.level().getEntitiesOfClass(LivingEntity.class, aabb,
                    EntitySelector.NO_CREATIVE_OR_SPECTATOR.and(e -> e != player));

            float baseDamage = event.getAmount();

            for (LivingEntity living : list) {
                living.hurt(player.damageSources().playerAttack(player), baseDamage * sweepDamageMultiplier);

                living.setSecondsOnFire(duration / 20);
                // 1.20.1 既没有 MobEffects.FROZEN 也没有 MobEffects.SLOWNESS：
                // 冻结走 TicksFrozen，减速的字段名是 MOVEMENT_SLOWDOWN（SLOWNESS 是 1.20.5 之后才改的名）
                applyFrost(living, duration * 2);
                living.addEffect(new MobEffectInstance(MobEffects.POISON, duration,0));
                living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, duration,0));
                living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration,0));
            }
        } finally {
            SWEEPING.set(false);
        }
    }

    /**
     * 附加书的附魔 → 对应的刃附魔，不是附加则返回 null。
     * 这里用 RegistryObject 逐条比对，而不是建静态 Map：静态初始化时注册表可能还没就绪，get() 会空指针。
     */
    private static Enchantment edgeOf(Enchantment enchantment) {
        if (enchantment == Enchantments.FIRE_ASPECT) {
            return EnchantFusion.FIRE_EDGE.get();
        }
        if (enchantment == EnchantFusion.FROST_ASPECT.get()) {
            return EnchantFusion.FROST_EDGE.get();
        }
        if (enchantment == EnchantFusion.POISON_ASPECT.get()) {
            return EnchantFusion.POISON_EDGE.get();
        }
        if (enchantment == EnchantFusion.WEAKNESS_ASPECT.get()) {
            return EnchantFusion.WEAKNESS_EDGE.get();
        }
        if (enchantment == EnchantFusion.SLOWNESS_ASPECT.get()) {
            return EnchantFusion.SLOWNESS_EDGE.get();
        }
        return null;
    }

    /**
     * 矢附魔 → 对应的"之矢"附魔（弓版刃），不是矢则返回 null。
     */
    private static Enchantment arrowEdgeOf(Enchantment enchantment) {
        if (enchantment == Enchantments.FLAMING_ARROWS) {
            return EnchantFusion.FLAME_SHOT.get();
        }
        if (enchantment == EnchantFusion.FROST_ARROW.get()) {
            return EnchantFusion.FROST_SHOT.get();
        }
        if (enchantment == EnchantFusion.POISON_ARROW.get()) {
            return EnchantFusion.VENOM_SHOT.get();
        }
        if (enchantment == EnchantFusion.WEAKNESS_ARROW.get()) {
            return EnchantFusion.WEAKEN_SHOT.get();
        }
        if (enchantment == EnchantFusion.SLOWNESS_ARROW.get()) {
            return EnchantFusion.HINDERING_SHOT.get();
        }
        return null;
    }

    /**
     * "附魔书 + 任意剑"能转成什么附魔：
     * 五个附加书 → 对应的刃；五个矢书（含原版火矢）→ 对应的之矢；祝福之躯书 → 祝福之力。
     * 不是可转化的书就返回 null。
     */
    private static Enchantment swordConversionTarget(Enchantment enchantment) {
        Enchantment edge = edgeOf(enchantment);
        if (edge != null) {
            return edge;
        }
        Enchantment shot = arrowEdgeOf(enchantment);
        if (shot != null) {
            return shot;
        }
        if (enchantment == EnchantFusion.BLESSED_BODY.get()) {
            return EnchantFusion.BLESSING_POWER.get();
        }
        return null;
    }

    /**
     * 刃系列：对"已经处于对应状态"的目标增伤，并顺手把状态挂上去。
     * 结算顺序很重要：先按命中之前的状态算增伤，再施加状态——否则这一刀自己给自己创造条件，
     * 等于每刀都无条件增伤。
     */
    @SubscribeEvent
    public static void onEdgeHit(LivingHurtEvent event) {
        Entity attacker = event.getSource().getEntity();
        if (!(attacker instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        LivingEntity target = event.getEntity();
        ItemStack weapon = player.getMainHandItem();

        int fireLv = EnchantmentHelper.getItemEnchantmentLevel(EnchantFusion.FIRE_EDGE.get(), weapon);
        int frostLv = EnchantmentHelper.getItemEnchantmentLevel(EnchantFusion.FROST_EDGE.get(), weapon);
        int poisonLv = EnchantmentHelper.getItemEnchantmentLevel(EnchantFusion.POISON_EDGE.get(), weapon);
        int weaknessLv = EnchantmentHelper.getItemEnchantmentLevel(EnchantFusion.WEAKNESS_EDGE.get(), weapon);
        int slownessLv = EnchantmentHelper.getItemEnchantmentLevel(EnchantFusion.SLOWNESS_EDGE.get(), weapon);

        // 一、先结算增伤（判定用的是命中前的状态）
        float bonus = 0f;
        if (fireLv > 0 && target.isOnFire()) {
            bonus += EDGE_DAMAGE_PER_LEVEL * fireLv;
        }
        if (frostLv > 0 && target.getTicksFrozen() > 0) {
            bonus += EDGE_DAMAGE_PER_LEVEL * frostLv;
        }
        if (poisonLv > 0 && target.hasEffect(MobEffects.POISON)) {
            bonus += EDGE_DAMAGE_PER_LEVEL * poisonLv;
        }
        if (weaknessLv > 0 && target.hasEffect(MobEffects.WEAKNESS)) {
            bonus += EDGE_DAMAGE_PER_LEVEL * weaknessLv;
        }
        if (slownessLv > 0 && target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) {
            bonus += EDGE_DAMAGE_PER_LEVEL * slownessLv;
        }
        if (bonus > 0f) {
            event.setAmount(event.getAmount() * (1f + bonus));
        }

        // 二、再施加状态，时长与对应的附加保持一致（否则转换成刃之后就再没有状态来源）
        if (fireLv > 0) {
            target.setSecondsOnFire(4 * fireLv);
        }
        if (frostLv > 0) {
            applyFrost(target, FROST_TICKS_PER_LEVEL * frostLv);
        }
        if (poisonLv > 0) {
            target.addEffect(new MobEffectInstance(MobEffects.POISON, poisonLv * 60, 0));
        }
        if (weaknessLv > 0) {
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, weaknessLv * 60, 0));
        }
        if (slownessLv > 0) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, slownessLv * 60, 0));
        }
    }

    /**
     * 过量治疗：命中时按伤害的一定比例治疗自己，溢出最大生命值的部分变成黄心（伤害吸收）。
     * 用的是 LivingDamageEvent，和吸血同一个阶段（护甲减免之后的真实伤害），
     * 所以两者可以共存：先按真实伤害回血/转黄心，互不干扰。
     * 黄心的上限写死在 player.setAbsorptionAmount 之前，避免越叠越高；
     * 玩家对象的 setAbsorptionAmount 会同步到 SynchedEntityData，客户端能正常显示金色心。
     */
    @SubscribeEvent
    public static void onOverhealDamage(LivingDamageEvent event) {
        Entity attacker = event.getSource().getEntity();
        if (!(attacker instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        int level = EnchantmentHelper.getItemEnchantmentLevel(
                EnchantFusion.OVERHEAL.get(), player.getMainHandItem());
        if (level <= 0) {
            return;
        }
        float dealt = event.getAmount();
        if (dealt <= 0f) {
            return;
        }
        float gain = dealt * OVERHEAL_GAIN_RATE;
        float maxHealth = player.getMaxHealth();
        float cap = maxHealth * OVERHEAL_CAP_PER_LEVEL * level;

        // 先补血，补不进去的就是"过量"
        float missing = maxHealth - player.getHealth();
        float healed = Math.min(gain, Math.max(0f, missing));
        if (healed > 0f) {
            player.heal(healed);
        }
        float overflow = gain - healed;
        if (overflow > 0f) {
            float current = player.getAbsorptionAmount();
            if (current < cap) {
                player.setAbsorptionAmount(Math.min(cap, current + overflow));
            }
        }
    }

    /**
     * 经验之力：按玩家当前经验等级提升攻击伤害，等级加成 = 每经验等级 1% × 附魔等级。
     */
    @SubscribeEvent
    public static void onExperiencePowerHit(LivingHurtEvent event) {
        Entity attacker = event.getSource().getEntity();
        if (!(attacker instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        int level = EnchantmentHelper.getItemEnchantmentLevel(
                EnchantFusion.EXPERIENCE_POWER.get(), player.getMainHandItem());
        if (level <= 0 || player.experienceLevel <= 0) {
            return;
        }
        float bonus = Math.min(
                EXP_POWER_PER_XP_PER_LEVEL * player.experienceLevel * level,
                EXP_POWER_MAX_BONUS);
        event.setAmount(event.getAmount() * (1f + bonus));
    }

    /**
     * 祝福之力：身上每有 1 个正面药水效果，每级 +5% 伤害（只看自己，不看目标）。
     * 层数按"效果的个数"算、不按 amplifier：一套祝福之躯就是稳定的 8 层。
     */
    @SubscribeEvent
    public static void onBlessingPowerHit(LivingHurtEvent event) {
        Entity attacker = event.getSource().getEntity();
        if (!(attacker instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        int level = EnchantmentHelper.getItemEnchantmentLevel(
                EnchantFusion.BLESSING_POWER.get(), player.getMainHandItem());
        if (level <= 0) {
            return;
        }
        int effects = 0;
        for (MobEffectInstance instance : player.getActiveEffects()) {
            // 只数正面效果：喝负面药水（自己坑自己）不该给增伤
            if (instance.getEffect().getCategory() == MobEffectCategory.BENEFICIAL) {
                effects++;
            }
        }
        if (effects <= 0) {
            return;
        }
        float bonus = Math.min(BLESSING_POWER_PER_EFFECT_PER_LEVEL * level * effects,
                BLESSING_POWER_MAX_BONUS);
        event.setAmount(event.getAmount() * (1f + bonus));
    }

    /**
     * 弱化之刃：按目标身上的负面状态层数给增伤。
     * 层数的算法：每个有害药水效果按 (amplifier + 1) 计（中毒 II 算 2 层、缓慢 I 算 1 层），
     * 着火 +1 层、处于冻结 +1 层。没有状态就没有增伤。
     */
    @SubscribeEvent
    public static void onWeakeningEdgeHit(LivingHurtEvent event) {
        Entity attacker = event.getSource().getEntity();
        if (!(attacker instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        int level = EnchantmentHelper.getItemEnchantmentLevel(
                EnchantFusion.WEAKENING_EDGE.get(), player.getMainHandItem());
        if (level <= 0) {
            return;
        }
        int stacks = debuffStacks(event.getEntity());
        if (stacks <= 0) {
            return;
        }
        float bonus = Math.min(WEAKENING_EDGE_PER_STACK * level * stacks, WEAKENING_EDGE_MAX_BONUS);
        event.setAmount(event.getAmount() * (1f + bonus));
    }

    /**
     * 统计目标身上的负面状态层数。1.20.1 的 MobEffectInstance 有 getAmplifier() 和 getEffect()，
     * 用 MobEffectCategory.HARMFUL 判负面，能把中毒、凋零、缓慢、虚弱、失明之类的都算进来。
     */
    private static int debuffStacks(LivingEntity target) {
        int stacks = 0;
        for (MobEffectInstance effect : target.getActiveEffects()) {
            if (effect.getEffect().getCategory() == MobEffectCategory.HARMFUL) {
                stacks += effect.getAmplifier() + 1;
            }
        }
        if (target.isOnFire()) {
            stacks += 1;
        }
        if (target.getTicksFrozen() > 0) {
            stacks += 1;
        }
        return stacks;
    }

    /**
     * 吸血：按实际造成的伤害回血。
     * 用 LivingDamageEvent 而不是 LivingHurtEvent，是因为它跑在护甲/抗性减免之后，
     * 拿到的 amount 就是真正扣掉的血量；刃/弱化之刃/强化在 LivingHurtEvent 里的增伤已经算进去了，
     * 所以吸血也跟着变强，不会出现"增伤吃到 0 伤害"的偏差。
     */
    @SubscribeEvent
    public static void onLifestealDamage(LivingDamageEvent event) {
        Entity attacker = event.getSource().getEntity();
        if (!(attacker instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        int level = EnchantmentHelper.getItemEnchantmentLevel(
                EnchantFusion.LIFESTEAL.get(), player.getMainHandItem());
        if (level <= 0) {
            return;
        }
        float dealt = event.getAmount();
        if (dealt <= 0f) {
            return;
        }
        player.heal(dealt * LIFESTEAL_PERCENT_PER_LEVEL * level);
    }

    /**
     * 取某个护甲附魔在四件护甲里的最高等级（不累加，和原版附魔算法一致）。
     */
    private static int armorLevel(LivingEntity entity, Enchantment enchantment) {
        int level = 0;
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            level = Math.max(level, EnchantmentHelper.getItemEnchantmentLevel(enchantment, entity.getItemBySlot(slot)));
        }
        return level;
    }

    /**
     * 判断这次伤害是不是"近战直击"，是则返回攻击者。
     * 荆棘和裂化之甲只反近战：远程（箭、三叉戟）不触发，否则站桩对射也能白嫖。
     * 同时挡住反弹伤害自己再被反一次，避免两个穿荆棘的生物无限互弹。
     */
    private static LivingEntity meleeAttacker(DamageSource source, LivingEntity victim) {
        if (source.is(DamageTypes.THORNS)) {
            return null;
        }
        Entity attacker = source.getEntity();
        if (!(attacker instanceof LivingEntity living) || living == victim) {
            return null;
        }
        if (source.getDirectEntity() != attacker) {
            return null;
        }
        return living;
    }

    /**
     * 反伤之甲用的宽松版：只要这次伤害背后有一个"生物实体"（近战、箭、三叉戟、火球、爆炸……），
     * 就返回它作为反弹对象；箭的 getEntity 是射手、苦力怕爆炸是苦力怕，都能顺着反回去。
     * 完全没有生物来源的伤害（跌落、饥饿、虚空、岩浆、溺水等）返回 null——本来也没人可反。
     */
    private static LivingEntity attackerOf(DamageSource source, LivingEntity victim) {
        if (source.is(DamageTypes.THORNS)) {
            // 反伤伤害自己不参与反弹，否则两个穿反伤之甲的人会对弹到崩溃
            return null;
        }
        Entity attacker = source.getEntity();
        if (!(attacker instanceof LivingEntity living) || living == victim) {
            return null;
        }
        return living;
    }

    /**
     * 荆棘家族：被打时把对应状态回敬给近战攻击者。
     */
    @SubscribeEvent
    public static void onThornsAspectHurt(LivingHurtEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide()) {
            return;
        }
        LivingEntity attacker = meleeAttacker(event.getSource(), victim);
        if (attacker == null) {
            return;
        }
        int fire = armorLevel(victim, EnchantFusion.FIRE_THORNS.get());
        int frost = armorLevel(victim, EnchantFusion.FROST_THORNS.get());
        int poison = armorLevel(victim, EnchantFusion.POISON_THORNS.get());
        int weakness = armorLevel(victim, EnchantFusion.WEAKNESS_THORNS.get());
        int slowness = armorLevel(victim, EnchantFusion.SLOWNESS_THORNS.get());

        if (fire > 0) {
            attacker.setSecondsOnFire(4 * fire);
        }
        if (frost > 0 && attacker.canFreeze()) {
            applyFrost(attacker, FROST_TICKS_PER_LEVEL * frost);
        }
        if (poison > 0) {
            attacker.addEffect(new MobEffectInstance(MobEffects.POISON, poison * THORNS_TICKS_PER_LEVEL, 0));
        }
        if (weakness > 0) {
            attacker.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, weakness * THORNS_TICKS_PER_LEVEL, 0));
        }
        if (slowness > 0) {
            attacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, slowness * THORNS_TICKS_PER_LEVEL, 0));
        }
    }

    /**
     * 裂化之甲：被打时以自己为中心炸一圈（范围/倍率/时长口径和裂化之刃一致），
     * 范围里的敌人（不包含自己）吃一份伤害并被点满五种状态。
     */
    @SubscribeEvent
    public static void onFracturedArmorHurt(LivingHurtEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide()) {
            return;
        }
        int level = armorLevel(victim, EnchantFusion.FRACTURED_ARMOR.get());
        if (level <= 0) {
            return;
        }
        if (event.getSource().is(DamageTypes.THORNS)) {
            return;
        }

        double range = level == 1 ? 1.0D : 1.75D;
        float splashMultiplier = level == 1 ? 0.5F : 1.0F;
        int duration = level * FRACTURED_ARMOR_TICKS_PER_LEVEL;
        float baseDamage = event.getAmount();

        AABB aabb = AABB.ofSize(victim.position(), range, 2.0D, range);
        var list = victim.level().getEntitiesOfClass(LivingEntity.class, aabb,
                EntitySelector.NO_CREATIVE_OR_SPECTATOR.and(e -> e != victim));
        for (LivingEntity living : list) {
            living.hurt(victim.damageSources().thorns(victim), baseDamage * splashMultiplier);
            living.setSecondsOnFire(duration / 20);
            applyFrost(living, duration * 2);
            living.addEffect(new MobEffectInstance(MobEffects.POISON, duration, 0));
            living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, duration, 0));
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration, 0));
        }
    }

    /**
     * 反伤之甲：任何"有生物来源"的伤害都按百分比弹回那个生物，每级 20%（III 级 60%）。
     * 近战、箭矢、投掷三叉戟、火球、苦力怕爆炸都算；跌落/饥饿/虚空这类无来源伤害自然不反。
     */
    @SubscribeEvent
    public static void onReflectiveArmorHurt(LivingHurtEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide()) {
            return;
        }
        int level = armorLevel(victim, EnchantFusion.REFLECTIVE_ARMOR.get());
        if (level <= 0) {
            return;
        }
        LivingEntity attacker = attackerOf(event.getSource(), victim);
        if (attacker == null) {
            return;
        }
        float reflected = event.getAmount() * REFLECTIVE_PER_LEVEL * level;
        if (reflected <= 0f) {
            return;
        }
        attacker.hurt(victim.damageSources().thorns(victim), reflected);
    }

    /**
     * 海神之怒：三叉戟版的两合一。
     * 1) 穿刺：命中水生生物额外加 IMPALING_BONUS_PER_LEVEL × 等级（近战和投掷都算）。
     * 2) 引雷：投掷命中时，如果雷雨天且命中位置能看到天空，就在那落一道雷（原版引雷的判定）。
     * 忠诚/激流原版写死在投掷物和右键里，这里不复刻，需要玩家自己另外贴。
     */
    @SubscribeEvent
    public static void onPoseidonWrathHurt(LivingHurtEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) {
            return;
        }
        Entity striker = event.getSource().getEntity();
        if (!(striker instanceof Player player)) {
            return;
        }

        ThrownTrident trident = event.getSource().getDirectEntity() instanceof ThrownTrident thrown ? thrown : null;
        // 三叉戟飞出去之后玩家主手是空的，附魔在投出去那把三叉戟自己的存档里
        ItemStack sourceStack = trident != null ? thrownTridentItem(trident) : player.getMainHandItem();
        int level = EnchantmentHelper.getItemEnchantmentLevel(EnchantFusion.POSEIDON_WRATH.get(), sourceStack);
        if (level <= 0) {
            return;
        }

        if (target.getMobType() == MobType.WATER) {
            event.setAmount(event.getAmount() + IMPALING_BONUS_PER_LEVEL * level);
        }

        if (trident != null && target.level().isThundering() && target.level().canSeeSky(target.blockPosition())) {
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(target.level());
            if (bolt != null) {
                bolt.moveTo(Vec3.atBottomCenterOf(target.blockPosition()));
                bolt.setCause(player instanceof ServerPlayer serverPlayer ? serverPlayer : null);
                target.level().addFreshEntity(bolt);
            }
        }
    }

    /**
     * 魔法保护：玩家受到"魔法类"伤害时按其护甲上的最高等级削减伤害。
     * 取四件护甲里最高的那一级（不累加），和原版附魔的计算方式保持一致。
     */
    @SubscribeEvent
    public static void onMagicProtectionHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        if (!isMagicDamage(event.getSource())) {
            return;
        }
        int level = 0;
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            level = Math.max(level, EnchantmentHelper.getItemEnchantmentLevel(
                    EnchantFusion.MAGIC_PROTECTION.get(), player.getItemBySlot(slot)));
        }
        if (level <= 0) {
            return;
        }
        float reduction = Math.min(MAGIC_PROTECTION_PER_LEVEL * level, MAGIC_PROTECTION_MAX_REDUCTION);
        event.setAmount(event.getAmount() * (1f - reduction));
    }

    /**
     * 判断是不是"魔法类"伤害。
     * 用 WITCH_RESISTANT_TO 标签打底（女巫抵抗的正是 magic / indirect_magic / thorns，
     * 而且数据包和别的模组还能往里加），再补上原版几个明确带法术味道的伤害类型：
     * 监守者音波、龙息、烈焰人/恶魂火球（含不归属于实体的火球）、凋灵头骨。
     */
    private static boolean isMagicDamage(DamageSource source) {
        if (source.is(DamageTypeTags.WITCH_RESISTANT_TO)) {
            return true;
        }
        String path = source.typeHolder().unwrapKey()
                .map(key -> key.location().getPath())
                .orElse("");
        return switch (path) {
            case "sonic_boom", "dragon_breath", "fireball", "unattributed_fireball", "wither_skull" -> true;
            default -> false;
        };
    }

    /**
     * 药水祝福系：穿着带祝福附魔的护甲时，永久挂着对应的药水效果。
     * 同一效果取四件护甲里的最高等级（不累加，和原版附魔算法一致）；玩家喝到更强的临时药水时
     * 先让临时的那瓶顶着，等它结束再回落成永久的（MobEffectInstance.update 会把无限版本存进 hiddenEffect）。
     */
    @SubscribeEvent
    public static void onBlessingTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Player player = event.player;
        if (player.level().isClientSide() || player.tickCount % BLESSING_REFRESH_INTERVAL != 0) {
            return;
        }

        Map<MobEffect, Integer> bestLevels = new HashMap<>();
        int bodyLevel = 0;
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.isEmpty()) {
                continue;
            }
            for (Map.Entry<Enchantment, Integer> entry : EnchantmentHelper.getEnchantments(stack).entrySet()) {
                if (entry.getKey() instanceof PotionBlessingEnchantment blessing) {
                    bestLevels.merge(blessing.getBlessingEffect(), entry.getValue(), Math::max);
                } else if (entry.getKey() instanceof BlessedBodyEnchantment) {
                    bodyLevel = Math.max(bodyLevel, entry.getValue());
                }
            }
        }
        // 祝福之躯一件顶八本，直接把整套效果按同一等级铺上去（和单祝福重叠时仍然取高的那一份）
        if (bodyLevel > 0) {
            for (MobEffect effect : PotionBlessingEnchantment.BLESSING_EFFECTS) {
                bestLevels.merge(effect, bodyLevel, Math::max);
            }
        }
        bestLevels.forEach((effect, level) -> applyBlessing(player, effect, level));
    }

    private static void applyBlessing(Player player, MobEffect effect, int level) {
        int amplifier = Math.max(0, Math.min(level, PotionBlessingEnchantment.MAX_LEVEL) - 1);
        MobEffectInstance current = player.getEffect(effect);
        if (current != null && current.getAmplifier() == amplifier && current.isInfiniteDuration()) {
            return;
        }
        player.addEffect(new MobEffectInstance(effect, PotionBlessingEnchantment.INFINITE_DURATION,
                amplifier, false, false, true));
    }

    /**
     * 施加等效于细雪的冻结。1.20.1 没有 MobEffects.FROZEN，冻结是实体数据 TicksFrozen：
     * 每 tick 不在细雪里就衰减 2，累积满 140 才算完全冻结（减速最多 -0.05，且每 40 tick 受 1 点冻结伤害）。
     * 所以传进来的值要按"衰减 2/tick"折算，取值时往上取更大的那个，避免连续命中把已有的冻结冲掉。
     */
    private static void applyFrost(LivingEntity target, int frozenTicks) {
        if (!target.canFreeze()) {
            return;
        }
        if (frozenTicks > target.getTicksFrozen()) {
            target.setTicksFrozen(frozenTicks);
        }
    }
}
