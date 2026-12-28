package com.jjkshop.network;

import com.jjkshop.JJKShopMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class NetworkHandler {

    private static final String PROTOCOL_VERSION = "1";
    private static int nextId = 0;

    public static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
            .named(new ResourceLocation(JJKShopMod.MODID, "main"))
            .networkProtocolVersion(() -> PROTOCOL_VERSION)
            .clientAcceptedVersions(PROTOCOL_VERSION::equals)
            .serverAcceptedVersions(PROTOCOL_VERSION::equals)
            .simpleChannel();

    private NetworkHandler() {
    }

    public static void register() {
        CHANNEL.messageBuilder(SyncBalancePacket.class, nextId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SyncBalancePacket::encode)
                .decoder(SyncBalancePacket::new)
                .consumerMainThread(SyncBalancePacket::handle)
                .add();

        CHANNEL.messageBuilder(SyncShopPacket.class, nextId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SyncShopPacket::encode)
                .decoder(SyncShopPacket::new)
                .consumerMainThread(SyncShopPacket::handle)
                .add();

        CHANNEL.messageBuilder(BuyPacket.class, nextId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(BuyPacket::encode)
                .decoder(BuyPacket::new)
                .consumerMainThread(BuyPacket::handle)
                .add();

        CHANNEL.messageBuilder(SellPacket.class, nextId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(SellPacket::encode)
                .decoder(SellPacket::new)
                .consumerMainThread(SellPacket::handle)
                .add();

        CHANNEL.messageBuilder(RequestShopPacket.class, nextId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(RequestShopPacket::encode)
                .decoder(RequestShopPacket::new)
                .consumerMainThread(RequestShopPacket::handle)
                .add();
    }

    public static void sendToPlayer(Object message, ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

    public static void sendToServer(Object message) {
        CHANNEL.sendToServer(message);
    }
}
