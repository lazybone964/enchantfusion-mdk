package com.lazybones.enchantfusion.client;

import com.lazybones.enchantfusion.EnchantFusion;
import com.lazybones.enchantfusion.conflict.ConflictMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 铁砧界面下方写一行当前模式，省得玩家每次都要按一下才想起来自己开没开。
 * 颜色也跟着变：绿色=允许合并，灰色=原版规则。
 *
 * <p>位置不是写死的像素，而是相对这个界面自己算的：
 * <ul>
 *   <li>横向：GUI 左边界 + 居中，跟着界面走</li>
 *   <li>纵向：GUI 上边界 + {@code getYSize()} + 2，也就是贴着这个界面自己的底边</li>
 * </ul>
 * 所以别的模组把铁砧界面改大改小（改 imageHeight、加槽位）都能跟得上；
 * 原版"界面尺寸"设置（GUI Scale）改的是缩放倍数不是界面本身，坐标天然不受影响。
 * 唯一保底处理的是界面底边已经贴到屏幕底部的情况——那时候改画到界面上方。
 */
@Mod.EventBusSubscriber(modid = EnchantFusion.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AnvilConflictOverlay {

    private static final int MARGIN = 2;
    private static final int LINE_HEIGHT = 9;

    private AnvilConflictOverlay() {
    }

    @SubscribeEvent
    public static void onRender(ScreenEvent.Render.Post event) {
        if (!(event.getScreen() instanceof AnvilScreen screen)) {
            return;
        }
        Player player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        boolean allowed = ConflictMode.isAllowed(player);
        Component text = Component.translatable(allowed
                ? "gui.enchantfusion.conflict_allowed"
                : "gui.enchantfusion.conflict_strict");

        Font font = Minecraft.getInstance().font;
        int x = screen.getGuiLeft() + (screen.getXSize() - font.width(text)) / 2;

        int below = screen.getGuiTop() + screen.getYSize() + MARGIN;
        int y = below + LINE_HEIGHT <= screen.height ? below : screen.getGuiTop() - LINE_HEIGHT - MARGIN;

        event.getGuiGraphics().drawString(font, text, x, y, allowed ? 0x55FF55 : 0x909090, true);
    }
}