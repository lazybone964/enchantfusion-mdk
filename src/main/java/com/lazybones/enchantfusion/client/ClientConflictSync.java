package com.lazybones.enchantfusion.client;

import com.lazybones.enchantfusion.conflict.ConflictMode;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;

/**
 * 同步包落到客户端之后要做的事：更新镜像、重算本地预览、在快捷栏上方提示当前模式。
 *
 * <p>提示放在收到同步包时弹，而不是按下按键时弹，这样显示的一定是服务端真正记下的状态。
 * 重算预览是必要的：铁砧的产物格两边各算一次，本地镜像变了却不重算，
 * 玩家会看到"按了没反应"，直到动一下物品才刷新。
 */
public final class ClientConflictSync {

    private ClientConflictSync() {
    }

    public static void onSync(boolean allowed) {
        ConflictMode.setClientAllowed(allowed);
        Player player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        if (player.containerMenu instanceof AnvilMenu anvil) {
            anvil.createResult();
        }
        player.displayClientMessage(Component.translatable(allowed
                ? "message.enchantfusion.conflict_allowed"
                : "message.enchantfusion.conflict_strict"), true);
    }
}