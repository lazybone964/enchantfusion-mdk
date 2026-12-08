package com.lazybones.enchantfusion.compat.jei;

import com.lazybones.enchantfusion.EnchantFusion;
import com.lazybones.enchantfusion.config.EFConfig;
import com.lazybones.enchantfusion.recipe.FusionRecipe;
import com.lazybones.enchantfusion.recipe.FusionRecipeManager;
import com.lazybones.enchantfusion.recipe.RecipeCompositeKey;
import com.lazybones.enchantfusion.util.EnchantHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 把模组里所有"铁砧融合"配方整理成 JEI 能显示的条目。
 *
 * <p>数据来源有两处：
 * <ul>
 *   <li>data/&lt;ns&gt;/fusion_recipes 下的 JSON（用和服务端同一套解析逻辑，不另写一份）</li>
 *   <li>写死在 updateAnvil 里的那几条"单味书 + 材料"分支，只能在这里手工列一遍</li>
 * </ul>
 *
 * <p><b>两个坑，别再踩回去：</b>
 * <ol>
 *   <li>客户端资源管理器是 CLIENT_RESOURCES 类型，只索引 assets/，看不到 data/，
 *       所以 JSON 只能走 {@link FusionRecipeManager#readBundled()} 直接翻 jar。</li>
 *   <li>JEI 注册配方的时机比标签绑定更早，那一刻 ItemTags.AXES/SWORDS 全是空的。
 *       所以工具一律按 instanceof 判断（这也正是模组自己的判定方式），
 *       只有羊毛还依赖标签，给了 16 色硬编码兜底。</li>
 * </ol>
 *
 * <p>原料书的等级：JSON 配方的匹配不看等级，这里统一按"该附魔的最大等级"展示，
 * 免得满级配方在 JEI 里显示成 1 级；输出等级按 level_mode 再算一次。
 */
public final class FusionJeiRecipes {

    private FusionJeiRecipes() {
    }

    public static List<FusionJeiRecipe> build() {
        List<FusionJeiRecipe> recipes = new ArrayList<>();

        int before = recipes.size();
        addJsonRecipes(recipes);
        int jsonCount = recipes.size() - before;

        before = recipes.size();
        addConversionRecipes(recipes);
        int convertCount = recipes.size() - before;

        before = recipes.size();
        addMediumRecipes(recipes);
        int mediumCount = recipes.size() - before;

        EnchantFusion.LOGGER.info("JEI fusion recipes: json={}, conversion={}, copy/decompose={}, total={}",
                jsonCount, convertCount, mediumCount, recipes.size());
        return recipes;
    }

    // ---------------------------------------------------------------- JSON 配方

    private static void addJsonRecipes(List<FusionJeiRecipe> out) {
        Map<ResourceLocation, String> raw = FusionRecipeManager.readBundled();
        if (raw.isEmpty()) {
            EnchantFusion.LOGGER.warn("JEI: bundled fusion recipe json not found, fusion recipes will be missing");
            return;
        }

        int skipped = 0;
        for (Map.Entry<RecipeCompositeKey, FusionRecipe> entry
                : FusionRecipeManager.parseAll(raw).entrySet()) {
            FusionJeiRecipe recipe = fromJson(entry.getKey(), entry.getValue());
            if (recipe != null) {
                out.add(recipe);
            } else {
                skipped++;
            }
        }
        if (skipped > 0) {
            EnchantFusion.LOGGER.warn("JEI: {} fusion recipes skipped (unknown catalyst)", skipped);
        }
    }

    private static FusionJeiRecipe fromJson(RecipeCompositeKey key, FusionRecipe recipe) {
        List<ItemStack> catalysts = catalystsOf(key.getCatalystId(), key.getVariant());
        if (catalysts.isEmpty()) {
            return null;
        }

        Map<Enchantment, Integer> inputMap = new LinkedHashMap<>();
        int maxInputLevel = 1;
        for (Enchantment enchantment : recipe.inputKey().getEnchantments()) {
            int level = Math.max(1, enchantment.getMaxLevel());
            inputMap.put(enchantment, level);
            maxInputLevel = Math.max(maxInputLevel, level);
        }

        Map<Enchantment, Integer> outputMap = new LinkedHashMap<>();
        int maxOutputLevel = 1;
        for (Map.Entry<Enchantment, Integer> e : recipe.outputEnchants().entrySet()) {
            int level = recipe.levelMode() == FusionRecipe.LevelMode.MAX_INPUT
                    ? Math.max(1, Math.min(maxInputLevel, e.getKey().getMaxLevel()))
                    : Math.max(1, e.getValue());
            outputMap.put(e.getKey(), level);
            maxOutputLevel = Math.max(maxOutputLevel, level);
        }

        ItemStack output = EnchantHelper.createFusionBook(outputMap);
        output.setCount(Math.max(1, recipe.outputCount()));
        int cost = recipe.costPerLevel() > 0
                ? recipe.costPerLevel() * maxOutputLevel
                : Math.max(0, recipe.cost());
        // 显示的数字必须和铁砧实际扣的一致，所以同样走配置倍率
        return new FusionJeiRecipe(EnchantHelper.createFusionBook(inputMap), catalysts, output,
                EFConfig.scaleFusionCost(cost));
    }

    /**
     * 催化剂可能带 subtype（药水），带 subtype 时要把一瓶具体药水做出来，
     * 否则 JEI 里只会显示一瓶"水"。
     */
    private static List<ItemStack> catalystsOf(ResourceLocation catalystId, String variant) {
        List<ItemStack> list = new ArrayList<>();
        Item item = ForgeRegistries.ITEMS.getValue(catalystId);
        if (item == null) {
            return list;
        }
        if (variant == null || variant.isEmpty()) {
            list.add(new ItemStack(item));
            return list;
        }
        // 普通、长效、强化三个版本都能命中同一条配方（配方里已经把前缀归一化掉了）。
        // 前缀要插在命名空间后面：minecraft:poison → minecraft:long_poison
        int colon = variant.indexOf(':');
        String namespace = colon < 0 ? "minecraft:" : variant.substring(0, colon + 1);
        String path = colon < 0 ? variant : variant.substring(colon + 1);
        for (String prefix : new String[]{"", "long_", "strong_"}) {
            Potion potion = ForgeRegistries.POTIONS.getValue(ResourceLocation.parse(namespace + prefix + path));
            if (potion != null) {
                list.add(PotionUtils.setPotion(new ItemStack(item), potion));
            }
        }
        return list;
    }

    // ------------------------------------------------------- 写死在代码里的转化

    private static void addConversionRecipes(List<FusionJeiRecipe> out) {
        // 便利分支
        addConversion(out, Enchantments.SWIFT_SNEAK, EnchantFusion.PRONE.get(), woolStacks());
        addConversion(out, Enchantments.BLOCK_EFFICIENCY, EnchantFusion.TIMBER.get(), toolsOf(AxeItem.class));
        addConversion(out, Enchantments.MOB_LOOTING, EnchantFusion.BEHEADING.get(), toolsOf(AxeItem.class));
        addConversion(out, Enchantments.BLOCK_EFFICIENCY, EnchantFusion.VEIN_MINING.get(), toolsOf(PickaxeItem.class));
        addConversion(out, Enchantments.BLOCK_FORTUNE, EnchantFusion.BOUNTIFUL_CATCH.get(), single(Items.FISHING_ROD));
        addConversion(out, Enchantments.BLOCK_EFFICIENCY, EnchantFusion.QUICK_SHEAR.get(), single(Items.SHEARS));
        addConversion(out, Enchantments.BLOCK_FORTUNE, EnchantFusion.WOOL_BOUNTY.get(), single(Items.SHEARS));

        // 附加 / 矢 / 祝福之躯 → 刃、之矢、祝福之力（右侧都是任意剑）
        List<ItemStack> swords = toolsOf(SwordItem.class);
        addConversion(out, Enchantments.FIRE_ASPECT, EnchantFusion.FIRE_EDGE.get(), swords);
        addConversion(out, EnchantFusion.FROST_ASPECT.get(), EnchantFusion.FROST_EDGE.get(), swords);
        addConversion(out, EnchantFusion.POISON_ASPECT.get(), EnchantFusion.POISON_EDGE.get(), swords);
        addConversion(out, EnchantFusion.WEAKNESS_ASPECT.get(), EnchantFusion.WEAKNESS_EDGE.get(), swords);
        addConversion(out, EnchantFusion.SLOWNESS_ASPECT.get(), EnchantFusion.SLOWNESS_EDGE.get(), swords);
        addConversion(out, Enchantments.FLAMING_ARROWS, EnchantFusion.FLAME_SHOT.get(), swords);
        addConversion(out, EnchantFusion.FROST_ARROW.get(), EnchantFusion.FROST_SHOT.get(), swords);
        addConversion(out, EnchantFusion.POISON_ARROW.get(), EnchantFusion.VENOM_SHOT.get(), swords);
        addConversion(out, EnchantFusion.WEAKNESS_ARROW.get(), EnchantFusion.WEAKEN_SHOT.get(), swords);
        addConversion(out, EnchantFusion.SLOWNESS_ARROW.get(), EnchantFusion.HINDERING_SHOT.get(), swords);
        addConversion(out, EnchantFusion.BLESSED_BODY.get(), EnchantFusion.BLESSING_POWER.get(), swords);
        // 祝福之躯书 + 弓 → 祝福之矢
        addConversion(out, EnchantFusion.BLESSED_BODY.get(), EnchantFusion.BLESSING_SHOT.get(), single(Items.BOW));

        // 盾牌：五种荆棘书 / 反伤之甲书 / 耐久书 + 任意盾牌
        List<ItemStack> shields = toolsOf(ShieldItem.class);
        addConversion(out, EnchantFusion.FIRE_THORNS.get(), EnchantFusion.FIRE_THORNS_SHIELD.get(), shields);
        addConversion(out, EnchantFusion.FROST_THORNS.get(), EnchantFusion.FROST_THORNS_SHIELD.get(), shields);
        addConversion(out, EnchantFusion.POISON_THORNS.get(), EnchantFusion.POISON_THORNS_SHIELD.get(), shields);
        addConversion(out, EnchantFusion.WEAKNESS_THORNS.get(), EnchantFusion.WEAKNESS_THORNS_SHIELD.get(), shields);
        addConversion(out, EnchantFusion.SLOWNESS_THORNS.get(), EnchantFusion.SLOWNESS_THORNS_SHIELD.get(), shields);
        addConversion(out, EnchantFusion.REFLECTIVE_ARMOR.get(), EnchantFusion.SHIELD_REFLECT.get(), shields);
        addConversion(out, EnchantFusion.FRACTURED_ARMOR.get(), EnchantFusion.FRACTURED_SHIELD.get(), shields);
        addConversion(out, Enchantments.UNBREAKING, EnchantFusion.BULWARK.get(), shields);
    }

    /**
     * 单味书 + 材料 → 另一本书。等级沿用原料书，并按产物自身上限封顶（等级按最大展示）。
     */
    private static void addConversion(List<FusionJeiRecipe> out, Enchantment source, Enchantment target,
                                      List<ItemStack> catalysts) {
        if (catalysts.isEmpty()) {
            EnchantFusion.LOGGER.warn("JEI: no catalyst item for conversion {} -> {}",
                    source.getDescriptionId(), target.getDescriptionId());
            return;
        }
        int level = Math.max(1, Math.min(source.getMaxLevel(), target.getMaxLevel()));
        ItemStack input = EnchantHelper.createFusionBook(Map.of(source, level));
        ItemStack output = EnchantHelper.createFusionBook(Map.of(target, level));
        out.add(new FusionJeiRecipe(input, catalysts, output, EFConfig.convertCostPerLevel() * level));
    }

    // ------------------------------------------------------------ 复制 / 拆解

    private static void addMediumRecipes(List<FusionJeiRecipe> out) {
        // 复制介质：任意附魔书 → 两本一模一样的（JEI 没有通配符，这里挑三本常见书做示例）
        Enchantment[] samples = {Enchantments.SHARPNESS, Enchantments.ALL_DAMAGE_PROTECTION, Enchantments.BLOCK_EFFICIENCY};
        for (Enchantment sample : samples) {
            ItemStack book = EnchantHelper.createFusionBook(Map.of(sample, 1));
            ItemStack doubled = book.copy();
            doubled.setCount(2);
            out.add(new FusionJeiRecipe(book, single(EnchantFusion.COPY_MEDIUM.get()), doubled, EFConfig.copyCost()));
        }

        // 拆解介质：任意附魔装备 → 一本写着它全部附魔的书（同样用示例装备代替"任意装备"）
        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        sword.enchant(Enchantments.SHARPNESS, 2);
        sword.enchant(Enchantments.UNBREAKING, 1);
        out.add(new FusionJeiRecipe(sword, single(EnchantFusion.DECOMPOSE_MEDIUM.get()),
                EnchantHelper.createFusionBook(Map.of(Enchantments.SHARPNESS, 2, Enchantments.UNBREAKING, 1)),
                EFConfig.decomposeCost()));

        ItemStack chestplate = new ItemStack(Items.IRON_CHESTPLATE);
        chestplate.enchant(Enchantments.ALL_DAMAGE_PROTECTION, 2);
        out.add(new FusionJeiRecipe(chestplate, single(EnchantFusion.DECOMPOSE_MEDIUM.get()),
                EnchantHelper.createFusionBook(Map.of(Enchantments.ALL_DAMAGE_PROTECTION, 2)),
                EFConfig.decomposeCost()));
    }

    // ---------------------------------------------------------------- 小工具

    private static List<ItemStack> single(Item item) {
        return List.of(new ItemStack(item));
    }

    /**
     * 按物品类判断，不用标签——和模组自己 {@code right.getItem() instanceof AxeItem} 的判定一致，
     * 也避开了"JEI 注册时标签还没绑"的问题。
     */
    private static List<ItemStack> toolsOf(Class<? extends Item> type) {
        List<ItemStack> list = new ArrayList<>();
        for (Item item : ForgeRegistries.ITEMS.getValues()) {
            if (type.isInstance(item)) {
                list.add(new ItemStack(item));
            }
        }
        return list;
    }

    /** 羊毛优先按标签取，标签没绑上时退回 16 色原版羊毛。 */
    private static List<ItemStack> woolStacks() {
        List<ItemStack> list = new ArrayList<>();
        for (Item item : ForgeRegistries.ITEMS.getValues()) {
            if (new ItemStack(item).is(ItemTags.WOOL)) {
                list.add(new ItemStack(item));
            }
        }
        if (!list.isEmpty()) {
            return list;
        }
        Item[] vanilla = {
                Items.WHITE_WOOL, Items.ORANGE_WOOL, Items.MAGENTA_WOOL, Items.LIGHT_BLUE_WOOL,
                Items.YELLOW_WOOL, Items.LIME_WOOL, Items.PINK_WOOL, Items.GRAY_WOOL,
                Items.LIGHT_GRAY_WOOL, Items.CYAN_WOOL, Items.PURPLE_WOOL, Items.BLUE_WOOL,
                Items.BROWN_WOOL, Items.GREEN_WOOL, Items.RED_WOOL, Items.BLACK_WOOL
        };
        for (Item item : vanilla) {
            list.add(new ItemStack(item));
        }
        return list;
    }
}