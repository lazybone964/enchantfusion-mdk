package com.lazybones.enchantfusion.config;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.event.config.ModConfigEvent;

/**
 * 模组的通用配置（config/enchantfusion-common.toml）。
 *
 * <p>四组：铁砧开关、经验成本、获取渠道。取值全部缓存在静态字段里，
 * 由 {@link #onLoad} 在配置加载/重载时刷新——这样任何地方都能安全地读，
 * 不用担心"配置还没加载就被调用"抛 IllegalStateException。
 */
public final class EFConfig {

    public static final ForgeConfigSpec SPEC;

    private static final ForgeConfigSpec.BooleanValue CONFLICT_MODE_DEFAULT;
    private static final ForgeConfigSpec.BooleanValue ALLOW_CONFLICT_TOGGLE;

    private static final ForgeConfigSpec.DoubleValue FUSION_COST_MULTIPLIER;
    private static final ForgeConfigSpec.IntValue CONVERT_COST_PER_LEVEL;
    private static final ForgeConfigSpec.IntValue COPY_COST;
    private static final ForgeConfigSpec.IntValue DECOMPOSE_COST;
    private static final ForgeConfigSpec.IntValue GRINDSTONE_SPLIT_COST;

    private static final ForgeConfigSpec.BooleanValue FROM_ENCHANTING_TABLE;
    private static final ForgeConfigSpec.BooleanValue FROM_VILLAGER_TRADES;
    private static final ForgeConfigSpec.BooleanValue FROM_LOOT;

    // 缓存值，默认值必须和 define() 里写的一致
    private static boolean conflictModeDefault = false;
    private static boolean allowConflictToggle = true;
    private static double fusionCostMultiplier = 1.0D;
    private static int convertCostPerLevel = 10;
    private static int copyCost = 30;
    private static int decomposeCost = 20;
    private static int grindstoneSplitCost = 0;
    private static boolean fromEnchantingTable = false;
    private static boolean fromVillagerTrades = false;
    private static boolean fromLoot = false;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.comment("铁砧相关").push("anvil");
        CONFLICT_MODE_DEFAULT = builder
                .comment("互斥附魔合并开关的默认状态。false = 按原版规则，互斥附魔不能打进同一本。",
                        "只对从没设置过的玩家生效，按过 V 的玩家保留自己的选择。")
                .define("conflict_mode_default", false);
        ALLOW_CONFLICT_TOGGLE = builder
                .comment("是否允许玩家按 V（或命令）切换互斥合并模式。",
                        "关掉之后全服强制按 conflict_mode_default 走。")
                .define("allow_conflict_toggle", true);
        builder.pop();

        builder.comment("经验成本").push("costs");
        FUSION_COST_MULTIPLIER = builder
                .comment("融合配方的经验倍率，1.0 = 按配方写的数字。",
                        "只影响数据里写的融合配方，不影响下面几条转化成本。")
                .defineInRange("fusion_cost_multiplier", 1.0D, 0.0D, 10.0D);
        CONVERT_COST_PER_LEVEL = builder
                .comment("单味附魔书 + 材料 → 另一种附魔书，每级消耗的经验。")
                .defineInRange("convert_cost_per_level", 10, 0, 200);
        COPY_COST = builder
                .comment("复制介质复制一本附魔书消耗的经验。")
                .defineInRange("copy_cost", 30, 0, 200);
        DECOMPOSE_COST = builder
                .comment("拆解介质把一件附魔装备拆成一本书消耗的经验。")
                .defineInRange("decompose_cost", 20, 0, 200);
        GRINDSTONE_SPLIT_COST = builder
                .comment("砂轮每拆出一本单附魔书消耗的经验，0 = 不花经验。")
                .defineInRange("grindstone_split_cost", 0, 0, 200);
        builder.pop();

        builder.comment("获取渠道",
                        "三项默认全部关闭，意味着这 59 个附魔只能靠铁砧转化得到。",
                        "打开对应项后，该附魔会重新出现在原版渠道里（数值与原版附魔一致）。")
                .push("acquisition");
        FROM_ENCHANTING_TABLE = builder
                .comment("允许在附魔台随机附到。")
                .define("from_enchanting_table", false);
        FROM_VILLAGER_TRADES = builder
                .comment("允许村民出售对应的附魔书。")
                .define("from_villager_trades", false);
        FROM_LOOT = builder
                .comment("允许出现在战利品箱的附魔书里。")
                .define("from_loot", false);
        builder.pop();

        SPEC = builder.build();
    }

    private EFConfig() {
    }

    /** 配置加载/重载时刷新缓存，必须注册到 mod 事件总线 */
    public static void onLoad(final ModConfigEvent event) {
        if (event.getConfig().getSpec() != SPEC) {
            return;
        }
        conflictModeDefault = CONFLICT_MODE_DEFAULT.get();
        allowConflictToggle = ALLOW_CONFLICT_TOGGLE.get();
        fusionCostMultiplier = FUSION_COST_MULTIPLIER.get();
        convertCostPerLevel = CONVERT_COST_PER_LEVEL.get();
        copyCost = COPY_COST.get();
        decomposeCost = DECOMPOSE_COST.get();
        grindstoneSplitCost = GRINDSTONE_SPLIT_COST.get();
        fromEnchantingTable = FROM_ENCHANTING_TABLE.get();
        fromVillagerTrades = FROM_VILLAGER_TRADES.get();
        fromLoot = FROM_LOOT.get();
    }

    public static boolean conflictModeDefault() {
        return conflictModeDefault;
    }

    public static boolean allowConflictToggle() {
        return allowConflictToggle;
    }

    public static double fusionCostMultiplier() {
        return fusionCostMultiplier;
    }

    /** 配方的经验乘以倍率，至少留 1 级，免得倍率调到 0 之后铁砧免费 */
    public static int scaleFusionCost(int rawCost) {
        return Math.max(1, (int) Math.round(rawCost * fusionCostMultiplier));
    }

    public static int convertCostPerLevel() {
        return convertCostPerLevel;
    }

    public static int copyCost() {
        return copyCost;
    }

    public static int decomposeCost() {
        return decomposeCost;
    }

    public static int grindstoneSplitCost() {
        return grindstoneSplitCost;
    }

    public static boolean allowEnchantingTable() {
        return fromEnchantingTable;
    }

    public static boolean allowVillagerTrades() {
        return fromVillagerTrades;
    }

    public static boolean allowLoot() {
        return fromLoot;
    }
}