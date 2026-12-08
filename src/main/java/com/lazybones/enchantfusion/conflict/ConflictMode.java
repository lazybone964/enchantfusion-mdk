package com.lazybones.enchantfusion.conflict;

import com.lazybones.enchantfusion.EnchantFusion;
import com.lazybones.enchantfusion.config.EFConfig;
import com.lazybones.enchantfusion.network.EFNetwork;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;

/**
 * 铁砧"允许互斥附魔合并"的开关。
 *
 * <p>默认关闭 = 原版口径：书 + 书合并时，互斥的附魔会被原版直接丢掉，不会并进同一本。
 * 打开后书 + 书合并忽略互斥，两本书的附魔会全部并进一本——融合配方要求"同一本书里同时有
 * 锋利 / 亡灵杀手 / 节肢杀手"这种原料，所以做融合之前必须先开这个模式。
 *
 * <p>状态按玩家存：服务端写进玩家的 PersistentData（重进游戏也保留），
 * 客户端留一份镜像。铁砧的预览两边各算一次，口径必须一致，
 * 否则会出现"点下去才突然有产物"的假象。
 */
public final class ConflictMode {

    private static final String TAG = "enchantfusion_conflicts_allowed";

    /** 客户端镜像，只由同步包写入 */
    private static boolean clientAllowed = false;

    private ConflictMode() {
    }

    public static boolean isAllowed(Player player) {
        if (player == null) {
            return false;
        }
        if (player.level().isClientSide()) {
            return clientAllowed;
        }
        return player instanceof ServerPlayer serverPlayer && serverValue(serverPlayer);
    }

    /** 没设置过的玩家按配置的默认值走 */
    public static boolean serverValue(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        if (!data.contains(TAG)) {
            return EFConfig.conflictModeDefault();
        }
        return data.getBoolean(TAG);
    }

    public static void setServerValue(ServerPlayer player, boolean allowed) {
        player.getPersistentData().putBoolean(TAG, allowed);
    }

    /**
     * 服务端统一的"改状态"入口：写数据 + 回推客户端 + 重算已经开着的铁砧。
     * 少了最后一步，玩家在铁砧界面里切换之后产物不会立刻变，得动一下槽位才刷新。
     */
    public static void apply(ServerPlayer player, boolean allowed) {
        setServerValue(player, allowed);
        EnchantFusion.LOGGER.info("Conflict merge mode for {} -> {}",
                player.getGameProfile().getName(), allowed);
        EFNetwork.syncTo(player);
        if (player.containerMenu instanceof AnvilMenu anvil) {
            anvil.createResult();
            anvil.broadcastChanges();
        }
    }

    /** @return 切换后的状态；配置里禁用了切换时原样返回当前值 */
    public static boolean toggle(ServerPlayer player) {
        if (!EFConfig.allowConflictToggle()) {
            return serverValue(player);
        }
        boolean next = !serverValue(player);
        apply(player, next);
        return next;
    }

    public static void setClientAllowed(boolean allowed) {
        clientAllowed = allowed;
    }
}