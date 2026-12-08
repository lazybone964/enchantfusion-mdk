package com.lazybones.enchantfusion.tab;

import com.lazybones.enchantfusion.EnchantFusion;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class EnchantFusionTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS
            = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, EnchantFusion.MOD_ID);

    public static final RegistryObject<CreativeModeTab> MAIN_TAB = CREATIVE_TABS.register("main_tab", () ->
            CreativeModeTab.builder()
                    .icon(() -> new ItemStack(EnchantFusion.FUSION_MEDIUM.get()))
                    .title(net.minecraft.network.chat.Component.translatable("itemGroup.enchantfusion"))
                    .displayItems((params, output) -> {
                        output.accept(EnchantFusion.FUSION_MEDIUM.get());
                        output.accept(EnchantFusion.COPY_MEDIUM.get());
                        output.accept(EnchantFusion.DECOMPOSE_MEDIUM.get()); //新增
                        // 星尘系列
                        output.accept(EnchantFusion.EXP_ORB_TIER1.get());
                        output.accept(EnchantFusion.EXP_ORB_TIER2.get());
                        output.accept(EnchantFusion.EXP_ORB_TIER3.get());
                        output.accept(EnchantFusion.EXP_ORB_TIER4.get());
                        output.accept(EnchantFusion.EXP_ORB_TIER5.get());
                        // 附魔书：附魔不是物品，本模组的每本附魔书都是原版附魔书塞了 StoredEnchantments，
                        // 原版创造栏不会自己列出来，所以这里给每本按满级生成一份，方便测试和搭展示存档。
                        EnchantFusion.ENCHANTMENTS.getEntries().forEach(entry -> {
                            Enchantment enchantment = entry.get();
                            output.accept(EnchantedBookItem.createForEnchantment(
                                    new EnchantmentInstance(enchantment, enchantment.getMaxLevel())));
                        });
                    })
                    .build()
    );
}
