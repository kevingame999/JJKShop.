package com.jjkshop.economy;

import com.jjkshop.network.NetworkHandler;
import com.jjkshop.network.SyncBalancePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public final class Economy {

    private Economy() {
    }

    public static long getCoins(Player player) {
        return player.getCapability(ICoinHolder.CAPABILITY).map(ICoinHolder::getCoins).orElse(0L);
    }

    public static void setCoins(Player player, long amount) {
        player.getCapability(ICoinHolder.CAPABILITY).ifPresent(holder -> {
            holder.setCoins(amount);
            sync(player);
        });
    }

    public static void addCoins(Player player, long amount) {
        player.getCapability(ICoinHolder.CAPABILITY).ifPresent(holder -> {
            holder.addCoins(amount);
            sync(player);
        });
    }

    public static boolean spend(Player player, long amount) {
        boolean paid = player.getCapability(ICoinHolder.CAPABILITY)
                .map(holder -> holder.spend(amount))
                .orElse(false);
        if (paid) {
            sync(player);
        }
        return paid;
    }

    public static void sync(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            NetworkHandler.sendToPlayer(new SyncBalancePacket(getCoins(player)), serverPlayer);
        }
    }
}
