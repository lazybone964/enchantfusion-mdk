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
import net.minecraftforge.fml.ModList;
import net.minecraftforge.forgespi.language.IModFileInfo;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.BufferedReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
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
        Map<ResourceLocation, String> raw = new LinkedHashMap<>();
        var resources = resourceManager.listResources("fusion_recipes", rl -> rl.getPath().endsWith(".json"));
        for (var entry : resources.entrySet()) {
            try (BufferedReader reader = entry.getValue().openAsReader()) {
                raw.put(entry.getKey(), reader.lines().collect(Collectors.joining("\n")));
            } catch (Exception e) {
                EnchantFusion.LOGGER.error("Failed read fusion recipe {}: {}", entry.getKey(), e.getMessage());
            }
        }
        return parseAll(raw);
    }

    /**
     * 把"配方 ID → JSON 文本"的原始数据解析成配方表。
     * 抽成静态方法是为了让 JEI 插件也能用同一套解析逻辑——
     * 但客户端资源管理器是 CLIENT_RESOURCES 类型，只扫 assets/，根本看不到 data/，
     * 所以 JEI 那边走的是 {@link #readBundled()} 直接读 jar。
     */
    public static Map<RecipeCompositeKey, FusionRecipe> parseAll(Map<ResourceLocation, String> rawJsonById) {
        Map<RecipeCompositeKey, FusionRecipe> tempMap = new HashMap<>();

        for (var entry : rawJsonById.entrySet()) {
            ResourceLocation rl = entry.getKey();
            try {
                RawFusionJson raw = GSON.fromJson(entry.getValue(), RawFusionJson.class);

                ResourceLocation catalystRl = ResourceLocation.parse(raw.catalyst);
                Set<Enchantment> inputSet = raw.input_enchants.stream()
                        .map(id -> ForgeRegistries.ENCHANTMENTS.getValue(ResourceLocation.parse(id)))
                        .filter(e -> e != null)
                        .collect(Collectors.toSet());
                if (inputSet.isEmpty()) continue;

                Map<Enchantment, Integer> outputMap = new HashMap<>();
                raw.output_enchants.forEach((idStr, level) -> {
                    Enchantment enc = ForgeRegistries.ENCHANTMENTS.getValue(ResourceLocation.parse(idStr));
                    if (enc != null) outputMap.put(enc, level);
                });
                if (outputMap.isEmpty()) continue;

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

    /**
     * 直接读模组自己带的那批内置配方。
     *
     * <p>为什么不用 ResourceManager：客户端那份是 {@code PackType.CLIENT_RESOURCES}，
     * 只认 {@code assets/<ns>/...}，{@code data/<ns>/fusion_recipes} 压根不在它的索引里，
     * 所以 JEI 在客户端上永远读不到。这里改成按 classpath / 模组文件直接翻 jar：
     * 开发环境是输出目录（能直接列目录），正式环境是 jar（扫条目）。
     *
     * <p>代价是：玩家用数据包后加的融合配方不会出现在 JEI 里，只有模组自带的会。
     */
    public static Map<ResourceLocation, String> readBundled() {
        String dirName = "data/" + EnchantFusion.MOD_ID + "/fusion_recipes";
        Map<ResourceLocation, String> out = new LinkedHashMap<>();

        // 1) 开发环境：资源目录直接在 classpath 上，能列目录
        URL url = FusionRecipeManager.class.getResource("/" + dirName);
        if (url != null && "file".equals(url.getProtocol())) {
            try {
                Path dir = Paths.get(url.toURI());
                try (var files = Files.list(dir)) {
                    files.filter(p -> p.getFileName().toString().endsWith(".json"))
                            .forEach(p -> put(out, p.getFileName().toString(), readQuietly(p)));
                }
            } catch (Exception e) {
                EnchantFusion.LOGGER.error("Failed list bundled fusion recipes: {}", e.getMessage());
            }
            if (!out.isEmpty()) {
                return out;
            }
        }

        // 2) 正式环境：从模组 jar 里扫
        IModFileInfo info = ModList.get().getModFileById(EnchantFusion.MOD_ID);
        if (info == null) {
            return out;
        }
        Path root = info.getFile().getFilePath();
        if (Files.isDirectory(root)) {
            Path dir = root.resolve(dirName);
            if (Files.isDirectory(dir)) {
                try (var files = Files.list(dir)) {
                    files.filter(p -> p.getFileName().toString().endsWith(".json"))
                            .forEach(p -> put(out, p.getFileName().toString(), readQuietly(p)));
                } catch (Exception e) {
                    EnchantFusion.LOGGER.error("Failed list bundled fusion recipes: {}", e.getMessage());
                }
            }
        } else {
            try (JarFile jar = new JarFile(root.toFile())) {
                var entries = jar.entries();
                while (entries.hasMoreElements()) {
                    JarEntry entry = entries.nextElement();
                    String name = entry.getName();
                    if (name.startsWith(dirName + "/") && name.endsWith(".json")) {
                        try (var in = jar.getInputStream(entry)) {
                            put(out, name.substring(dirName.length() + 1),
                                    new String(in.readAllBytes(), StandardCharsets.UTF_8));
                        }
                    }
                }
            } catch (Exception e) {
                EnchantFusion.LOGGER.error("Failed scan mod jar for fusion recipes: {}", e.getMessage());
            }
        }
        return out;
    }

    private static void put(Map<ResourceLocation, String> out, String fileName, String json) {
        if (json == null) {
            return;
        }
        String path = fileName.substring(0, fileName.length() - ".json".length());
        out.put(ResourceLocation.parse(EnchantFusion.MOD_ID + ":" + path), json);
    }

    private static String readQuietly(Path path) {
        try {
            return Files.readString(path, StandardCharsets.UTF_8);
        } catch (Exception e) {
            EnchantFusion.LOGGER.error("Failed read {}: {}", path, e.getMessage());
            return null;
        }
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
