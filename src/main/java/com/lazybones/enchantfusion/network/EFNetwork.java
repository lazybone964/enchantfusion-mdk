package com.lazybones.enchantfusion.network;

import com.lazybones.enchantfusion.EnchantFusion;
import com.lazybones.enchantfusion.conflict.ConflictMode;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

/**
 * 只干一件事：把"互斥附魔合并"这个开关在客户端和服务端之间对齐。
 * 开关本身很小（一个 boolean），没必要为它上配置同步那一套。
 */
public final class EFNetwork {

    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
            .named(ResourceLocation.parse(EnchantFusion.MOD_ID + ":main"))
            .networkProtocolVersion(() -> PROTOCOL)
            .clientAcceptedVersions(PROTOCOL::equals)
            .serverAcceptedVersions(PROTOCOL::equals)
            .simpleChannel();

    private EFNetwork() {
    }

    public static void register() {
        int id = 0;
        CHANNEL.messageBuilder(ToggleConflictMessage.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ToggleConflictMessage::encode)
                .decoder(ToggleConflictMessage::decode)
                .consumerMainThread(ToggleConflictMessage::handle)
                .add();
        CHANNEL.messageBuilder(SyncConflictMessage.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SyncConflictMessage::encode)
                .decoder(SyncConflictMessage::decode)
                .consumerMainThread(SyncConflictMessage::handle)
                .add();
    }

    /** 把服务端的当前状态推给某个玩家（登录时、以及每次切换后都发一次） */
    public static void syncTo(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new SyncConflictMessage(ConflictMode.serverValue(player)));
    }

    /** 客户端按键 → 服务端翻转 → 回推结果 */
    public record ToggleConflictMessage() {

        public static void encode(ToggleConflictMessage message, FriendlyByteBuf buf) {
        }

        public static ToggleConflictMessage decode(FriendlyByteBuf buf) {
            return new ToggleConflictMessage();
        }

        public static void handle(ToggleConflictMessage message, Supplier<NetworkEvent.Context> ctx) {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) {
                return;
            }
            // 翻转、回推、重算铁砧都在 apply 里做
            ConflictMode.toggle(player);
        }
    }

    /** 服务端 → 客户端的状态镜像 */
    public record SyncConflictMessage(boolean allowed) {

        public static void encode(SyncConflictMessage message, FriendlyByteBuf buf) {
            buf.writeBoolean(message.allowed());
        }

        public static SyncConflictMessage decode(FriendlyByteBuf buf) {
            return new SyncConflictMessage(buf.readBoolean());
        }

        public static void handle(SyncConflictMessage message, Supplier<NetworkEvent.Context> ctx) {
            // 处理器里不直接碰 Minecraft 类，免得专用服务端加载这个类时去解析客户端类
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
                    () -> () -> com.lazybones.enchantfusion.client.ClientConflictSync.onSync(message.allowed())));
        }
    }
}