package com.lazybones.enchantfusion.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.*;
import java.util.stream.Collectors;

public class EnchantHelper {

    /**
     * 仅从【附魔书】读取附魔，剑、护甲等其他物品直接返回空列表 (1.20.1版本)
     */
    public static List<EnchantmentInstance> getEnchantmentsOnlyBook(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof EnchantedBookItem)) {
            return Collections.emptyList();
        }
        // 改用通用帮助类，铁砧事件环境更加稳定
        Map<Enchantment,Integer> map = EnchantmentHelper.getEnchantments(stack);
        return map.entrySet().stream()
                .map(e -> new EnchantmentInstance(e.getKey(), e.getValue()))
                .toList();
    }

    /**
     * 仅从附魔书读取【带等级完整的附魔Map】，给复制介质分支使用
     * 其他物品返回空Map
     */
    public static Map<Enchantment, Integer> getEnchantMapOnlyBook(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof EnchantedBookItem)) {
            return new HashMap<>();
        }
        return EnchantmentHelper.getEnchantments(stack);
    }


    /**
     * 提取附魔书上的附魔种类集合，丢弃等级，用于严格配方匹配
     * 匹配规则：只对比附魔有哪些，等级不参与判定
     */
    public static Set<Enchantment> getEnchantTypeSetOnlyBook(ItemStack stack) {
        List<EnchantmentInstance> enchantList = getEnchantmentsOnlyBook(stack);
        return enchantList.stream()
                .map(instance -> instance.enchantment)
                .collect(Collectors.toSet());
    }

    /**
     * 生成融合完成的附魔书，不会修改传入的Map
     * @param targetEnchants 目标附魔与对应等级
     * @return 全新附魔书ItemStack
     */
    public static ItemStack createFusionBook(Map<Enchantment, Integer> targetEnchants) {
        // 1.20.1没有removeAllEnchantments，先构造一本空附魔书
        ItemStack resultBook = EnchantedBookItem.createForEnchantment(new EnchantmentInstance(targetEnchants.keySet().iterator().next(), 1));
        CompoundTag tag = resultBook.getOrCreateTag();
        // 清空 StoredEnchantments ListTag，替代 removeAllEnchantments
        ListTag stored = new ListTag();
        tag.put(EnchantedBookItem.TAG_STORED_ENCHANTMENTS, stored);

        // 添加全部目标附魔
        for (Map.Entry<Enchantment, Integer> entry : targetEnchants.entrySet()) {
            EnchantedBookItem.addEnchantment(resultBook, new EnchantmentInstance(entry.getKey(), entry.getValue()));
        }
        return resultBook;
    }
    /**
     * 从附魔装备（剑、盔甲等，非附魔书）读取全部附魔+等级
     * 如果是附魔书/无附魔返回空Map
     */
    public static Map<Enchantment, Integer> getEnchantMapFromEquipment(ItemStack stack) {
        if(stack.isEmpty()) return new HashMap<>();
        // 排除附魔书，只处理普通可附魔装备
        if(stack.getItem() instanceof EnchantedBookItem){
            return new HashMap<>();
        }
        Map<Enchantment,Integer> map = EnchantmentHelper.getEnchantments(stack);
        return map;
    }
}
