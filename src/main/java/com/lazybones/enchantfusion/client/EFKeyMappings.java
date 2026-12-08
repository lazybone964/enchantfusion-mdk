package com.lazybones.enchantfusion.client;

import com.lazybones.enchantfusion.EnchantFusion;
import com.lazybones.enchantfusion.config.EFConfig;
import com.lazybones.enchantfusion.network.EFNetwork;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

/**
 * 铁砧里的"互斥附魔开关"按键。
 *
 * <p>默认是 V，不是 F：F 是原版的交换副手，撞键之后每次开合铁砧都会顺手换一次副手。
 * 想要 F 的话在"选项 → 控制 → 按键绑定"里自己改，这里只负责注册。
 *
 * <p><b>为什么不用 {@code consumeClick()}</b>：原版只在没有界面的时候才把按键记进
 * {@code KeyMapping.clickCount}（见 {@code KeyboardHandler.keyPress} 里包着
 * {@code KeyMapping.click(...)} 的那个 {@code if (minecraft.screen == null)}），
 * 所以界面开着时 {@code consumeClick()} 永远是 false，按键等于失效。
 * 这里改成直接吃 {@link ScreenEvent.KeyPressed.Post}，靠 {@code matches} 比对，不依赖 clickCount。
 */
@Mod.EventBusSubscriber(modid = EnchantFusion.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class EFKeyMappings {

    public static final KeyMapping TOGGLE_CONFLICT = new KeyMapping(
            "key.enchantfusion.toggle_conflict",
            KeyConflictContext.GUI,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            "key.categories.enchantfusion");

    private EFKeyMappings() {
    }

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(TOGGLE_CONFLICT);
    }

    @Mod.EventBusSubscriber(modid = EnchantFusion.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class Handler {

        private Handler() {
        }

        @SubscribeEvent
        public static void onKeyPressed(ScreenEvent.KeyPressed.Post event) {
            if (!(event.getScreen() instanceof AnvilScreen screen)) {
                return;
            }
            if (!TOGGLE_CONFLICT.matches(event.getKeyCode(), event.getScanCode())) {
                return;
            }
            // 正在改名框里打字时，V 就该是字母 V，不能拿去切模式
            if (screen.getFocused() instanceof EditBox box && box.canConsumeInput()) {
                return;
            }
            // 服务器在配置里禁用了切换，就别把包发过去白跑一趟
            if (!EFConfig.allowConflictToggle()) {
                if (Minecraft.getInstance().player != null) {
                    Minecraft.getInstance().player.displayClientMessage(
                            Component.translatable("message.enchantfusion.conflict_locked"), true);
                }
                return;
            }
            EFNetwork.CHANNEL.sendToServer(new EFNetwork.ToggleConflictMessage());
        }
    }
}