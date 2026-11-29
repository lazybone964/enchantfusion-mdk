package com.lazybones.enchantfusion.tab;

import com.lazybones.enchantfusion.EnchantFusion;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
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
                    })
                    .build()
    );
}
