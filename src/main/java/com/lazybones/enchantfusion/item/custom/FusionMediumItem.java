package com.lazybones.enchantfusion.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * 融合介质：铁砧右槽的通用催化剂，左槽放附魔书按配方融合。
 * 玩家不看 JEI 根本猜不到用法，所以这里必须写两句。
 */
public class FusionMediumItem extends Item {

    public FusionMediumItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.enchantfusion.fusion_medium")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.enchantfusion.fusion_medium.hint")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}