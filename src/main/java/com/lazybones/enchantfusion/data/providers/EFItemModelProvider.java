package com.lazybones.enchantfusion.data.providers;

import net.minecraft.data.DataGenerator;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import com.lazybones.enchantfusion.EnchantFusion;

public class EFItemModelProvider extends ItemModelProvider {
    public EFItemModelProvider(DataGenerator gen, ExistingFileHelper helper) {
        super(gen.getPackOutput(), EnchantFusion.MOD_ID, helper);
    }

    @Override
    protected void registerModels() {
        singleTexture(EnchantFusion.FUSION_MEDIUM.getId().getPath(),
                mcLoc("item/generated"),
                "layer0", modLoc("item/fusion_medium"));

        singleTexture(EnchantFusion.COPY_MEDIUM.getId().getPath(),
                mcLoc("item/generated"),
                "layer0", modLoc("item/copy_medium"));
        //拆解介质模型【新增】
        singleTexture(EnchantFusion.DECOMPOSE_MEDIUM.getId().getPath(),
                mcLoc("item/generated"),
                "layer0", modLoc("item/decompose_medium"));
        singleTexture(EnchantFusion.EXP_ORB_TIER1.getId().getPath(),
                mcLoc("item/generated"),
                "layer0", modLoc("item/exp_orb_tier1"));
        singleTexture(EnchantFusion.EXP_ORB_TIER2.getId().getPath(),
                mcLoc("item/generated"),
                "layer0", modLoc("item/exp_orb_tier2"));
        singleTexture(EnchantFusion.EXP_ORB_TIER3.getId().getPath(),
                mcLoc("item/generated"),
                "layer0", modLoc("item/exp_orb_tier3"));
        singleTexture(EnchantFusion.EXP_ORB_TIER4.getId().getPath(),
                mcLoc("item/generated"),
                "layer0", modLoc("item/exp_orb_tier4"));
        singleTexture(EnchantFusion.EXP_ORB_TIER5.getId().getPath(),
                mcLoc("item/generated"),
                "layer0", modLoc("item/exp_orb_tier5"));
    }
}
