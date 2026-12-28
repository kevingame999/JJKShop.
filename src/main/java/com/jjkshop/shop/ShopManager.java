package com.jjkshop.shop;

import com.jjkshop.Config;
import com.jjkshop.economy.Economy;
import com.jjkshop.network.NetworkHandler;
import com.jjkshop.network.SyncShopPacket;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class ShopManager {

    private static final ShopManager INSTANCE = new ShopManager();

    private final List<ShopSlot> rotation = new ArrayList<>();
    private final RandomSource random = RandomSource.create();
    private int ticksUntilRestock;
    private int restockTicks = 20 * 60 * 5;

    private ShopManager() {
    }

    public static ShopManager get() {
        return INSTANCE;
    }

    public void onServerStarted(MinecraftServer server) {
        ShopCatalog.load();
        this.restockTicks = Math.max(20, Config.RESTOCK_MINUTES.get() * 60 * 20);
        this.ticksUntilRestock = this.restockTicks;
        rotate(server);
    }

    public void tick(MinecraftServer server) {
        if (server == null) {
            return;
        }
        if (--this.ticksUntilRestock > 0) {
            return;
        }
        this.ticksUntilRestock = this.restockTicks;
        rotate(server);
    }

    public void restock(MinecraftServer server) {
        this.ticksUntilRestock = this.restockTicks;
        rotate(server);
    }

    private void rotate(MinecraftServer server) {
        this.rotation.clear();
        List<ShopEntry> pool = new ArrayList<>(ShopCatalog.entries());

        if (!pool.isEmpty()) {
            int min = Math.max(1, Math.min(ShopCatalog.minSlots(), pool.size()));
            int max = Math.max(min, Math.min(ShopCatalog.maxSlots(), pool.size()));
            int slots = min + this.random.nextInt(max - min + 1);

            for (int i = 0; i < slots && !pool.isEmpty(); i++) {
                ShopEntry picked = pickWeighted(pool);
                if (picked == null) {
                    break;
                }
                pool.remove(picked);
                this.rotation.add(new ShopSlot(picked));
            }
        }

        broadcast(server);

        if (server != null && Config.ANNOUNCE_RESTOCK.get()) {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                player.displayClientMessage(Component.translatable("message.jjkshop.restocked"), false);
            }
        }
    }

    private ShopEntry pickWeighted(List<ShopEntry> pool) {
        int total = 0;
        for (ShopEntry entry : pool) {
            total += Math.max(1, entry.weight);
        }
        if (total <= 0) {
            return null;
        }

        int roll = this.random.nextInt(total);
        for (ShopEntry entry : pool) {
            roll -= Math.max(1, entry.weight);
            if (roll < 0) {
                return entry;
            }
        }
        return pool.get(pool.size() - 1);
    }

    public List<ShopSlotData> snapshot() {
        List<ShopSlotData> data = new ArrayList<>(this.rotation.size());
        for (ShopSlot slot : this.rotation) {
            data.add(slot.toData());
        }
        return data;
    }

    public void sendSnapshotTo(ServerPlayer player) {
        NetworkHandler.sendToPlayer(new SyncShopPacket(snapshot(), secondsUntilRestock()), player);
    }

    public void broadcast(MinecraftServer server) {
        if (server == null) {
            return;
        }
        SyncShopPacket packet = new SyncShopPacket(snapshot(), secondsUntilRestock());
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            NetworkHandler.sendToPlayer(packet, player);
        }
    }

    public int secondsUntilRestock() {
        return (int) Math.ceil(this.ticksUntilRestock / 20.0D);
    }

    public void buy(ServerPlayer player, int slotIndex, int amount) {
        if (slotIndex < 0 || slotIndex >= this.rotation.size()) {
            return;
        }
        ShopSlot slot = this.rotation.get(slotIndex);
        if (slot.remaining == 0) {
            player.displayClientMessage(Component.translatable("message.jjkshop.out_of_stock"), true);
            return;
        }

        int count = Math.max(1, amount);
        if (slot.remaining > 0) {
            count = Math.min(count, slot.remaining);
        }
        long total = slot.entry.buyPrice * count;

        if (!Economy.spend(player, total)) {
            player.displayClientMessage(Component.translatable("message.jjkshop.not_enough"), true);
            return;
        }

        for (ItemStack stack : slot.entry.stacks) {
            ItemStack give = stack.copy();
            give.setCount(stack.getCount() * count);
            if (!player.getInventory().add(give)) {
                player.drop(give, false);
            }
        }

        if (slot.remaining > 0) {
            slot.remaining -= count;
        }

        player.displayClientMessage(
                Component.translatable("message.jjkshop.bought", slot.entry.name(), count, total), true);
        broadcast(player.getServer());
    }

    public void sellHeld(ServerPlayer player) {
        ItemStack held = player.getMainHandItem();
        if (held.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.jjkshop.empty_hand"), true);
            return;
        }

        ShopEntry match = null;
        for (ShopEntry entry : ShopCatalog.entries()) {
            if (entry.sellPrice > 0L && entry.matches(held)) {
                match = entry;
                break;
            }
        }

        if (match == null) {
            player.displayClientMessage(Component.translatable("message.jjkshop.not_sellable"), true);
            return;
        }

        int count = held.getCount();
        long total = match.sellPrice * count;
        Component name = held.getHoverName();

        player.getInventory().setItem(player.getInventory().selected, ItemStack.EMPTY);
        Economy.addCoins(player, total);
        player.displayClientMessage(Component.translatable("message.jjkshop.sold", name, count, total), true);
    }
}
