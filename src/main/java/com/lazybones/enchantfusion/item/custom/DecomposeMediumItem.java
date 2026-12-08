package com.lazybones.enchantfusion.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** 拆解介质：铁砧右槽，左槽放附魔装备，把附魔全部拆成一本附魔书。 */
public class DecomposeMediumItem extends Item {

    public DecomposeMediumItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.enchantfusion.decompose_medium")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.enchantfusion.decompose_medium.hint")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}