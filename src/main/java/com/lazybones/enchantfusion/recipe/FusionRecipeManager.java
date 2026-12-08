package com.lazybones.enchantfusion.recipe;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.lazybones.enchantfusion.EnchantFusion;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.TippedArrowItem;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.BufferedReader;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class FusionRecipeManager extends SimplePreparableReloadListener<Map<RecipeCompositeKey, FusionRecipe>> {
    public static final FusionRecipeManager INSTANCE = new FusionRecipeManager();
    private static final Gson GSON = new GsonBuilder().create();
    private Map<RecipeCompositeKey, FusionRecipe> recipeMap = new HashMap<>();

    private FusionRecipeManager() {}

    public FusionRecipe getRecipe(ResourceLocation catalystId, Set<Enchantment> inputEnchantSet) {
        return getRecipe(catalystId, "", inputEnchantSet);
    }

    /**
     * @param variant 催化剂子类型，普通物品传空串；药水传药水 ID（见 {@link #variantOf(ItemStack)}）
     */
    public FusionRecipe getRecipe(ResourceLocation catalystId, String variant, Set<Enchantment> inputEnchantSet) {
        RecipeCompositeKey key = new RecipeCompositeKey(catalystId, variant, EnchantSetKey.of(inputEnchantSet));
        return recipeMap.get(key);
    }

    /**
     * 计算催化剂的子类型。
     * 目前只处理带"内容"的催化剂：药水 / 喷溅药水 / 滞留药水 / 药水箭 → 返回药水 ID，
     * 并且把 long_ / strong_ 前缀归一化掉，这样"长效剧毒药水"也能命中写 poison 的配方。
     * 其他物品一律返回空串，保持"只按物品 ID 匹配"的老行为。
     */
    public static String variantOf(ItemStack stack) {
        if (stack.isEmpty()) {
            return "";
        }
        if (!(stack.getItem() instanceof PotionItem) && !(stack.getItem() instanceof TippedArrowItem)) {
            return "";
        }
        ResourceLocation potionId = ForgeRegistries.POTIONS.getKey(PotionUtils.getPotion(stack));
        if (potionId == null) {
            return "";
        }
        String path = potionId.getPath();
        if (path.startsWith("long_")) {
            path = path.substring(5);
        } else if (path.startsWith("strong_")) {
            path = path.substring(7);
        }
        return potionId.getNamespace() + ":" + path;
    }

    @Override
    protected Map<RecipeCompositeKey, FusionRecipe> prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
        return parseAll(resourceManager);
    }

    /**
     * 把 data/&lt;ns&gt;/fusion_recipes 下的全部 JSON 读成配方表。
     * 抽成静态方法是为了让 JEI 插件也能直接用同一套解析逻辑——
     * 客户端拿不到服务端那份 INSTANCE，但资源包是两边都有的。
     */
    public static Map<RecipeCompositeKey, FusionRecipe> parseAll(ResourceManager resourceManager) {
        Map<RecipeCompositeKey, FusionRecipe> tempMap = new HashMap<>();
        var resources = resourceManager.listResources("fusion_recipes", rl -> rl.getPath().endsWith(".json"));

        for (var entry : resources.entrySet()) {
            ResourceLocation rl = entry.getKey();
            try (BufferedReader reader = entry.getValue().openAsReader()) {
                RawFusionJson raw = GSON.fromJson(reader, RawFusionJson.class);

                ResourceLocation catalystRl = ResourceLocation.parse(raw.catalyst);
                Set<Enchantment> inputSet = raw.input_enchants.stream()
                        .map(id -> ForgeRegistries.ENCHANTMENTS.getValue(ResourceLocation.parse(id)))
                        .filter(e -> e != null)
                        .collect(Collectors.toSet());
                if(inputSet.isEmpty()) continue;

                Map<Enchantment, Integer> outputMap = new HashMap<>();
                raw.output_enchants.forEach((idStr, level) -> {
                    Enchantment enc = ForgeRegistries.ENCHANTMENTS.getValue(ResourceLocation.parse(idStr));
                    if(enc != null) outputMap.put(enc, level);
                });
                if(outputMap.isEmpty()) continue;

                int outputCount = raw.output_count <= 0 ? 1 : raw.output_count;

                FusionRecipe.LevelMode levelMode = parseLevelMode(raw.level_mode, rl);

                String variant = raw.catalyst_variant == null ? "" : raw.catalyst_variant.trim();

                EnchantSetKey enchantKey = EnchantSetKey.of(inputSet);
                RecipeCompositeKey compositeKey = new RecipeCompositeKey(catalystRl, variant, enchantKey);
                FusionRecipe recipe = new FusionRecipe(catalystRl, enchantKey, Map.copyOf(outputMap), outputCount, raw.cost, Math.max(0, raw.cost_per_level), levelMode);
                tempMap.put(compositeKey, recipe);

            } catch (Exception e) {
                EnchantFusion.LOGGER.error("Failed load fusion recipe {}: {}", rl, e.getMessage());
            }
        }
        return tempMap;
    }

    @Override
    protected void apply(Map<RecipeCompositeKey, FusionRecipe> object, ResourceManager resourceManager, ProfilerFiller profiler) {
        this.recipeMap = object;
    }

    public void onResourceReload(net.minecraftforge.event.AddReloadListenerEvent event) {
        event.addListener(this);
    }

    /**
     * 解析 level_mode：不写默认 fixed，写错也只降级成 fixed 并打日志，不让整条配方加载失败
     */
    private static FusionRecipe.LevelMode parseLevelMode(String raw, ResourceLocation recipeId) {
        if (raw == null || raw.isBlank()) {
            return FusionRecipe.LevelMode.FIXED;
        }
        if ("fixed".equalsIgnoreCase(raw)) {
            return FusionRecipe.LevelMode.FIXED;
        }
        if ("max_input".equalsIgnoreCase(raw)) {
            return FusionRecipe.LevelMode.MAX_INPUT;
        }
        EnchantFusion.LOGGER.warn("Unknown level_mode '{}' in fusion recipe {}, fallback to fixed", raw, recipeId);
        return FusionRecipe.LevelMode.FIXED;
    }

    private static class RawFusionJson {
        public String catalyst;
        public String catalyst_variant;
        public Set<String> input_enchants;
        public Map<String, Integer> output_enchants;
        public int output_count;
        public int cost;
        public int cost_per_level;
        public String level_mode;
    }
}
