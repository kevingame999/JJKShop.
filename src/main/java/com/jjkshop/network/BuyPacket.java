package com.jjkshop.network;

import com.jjkshop.shop.ShopManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class BuyPacket {

    private final int slot;
    private final int amount;

    public BuyPacket(int slot, int amount) {
        this.slot = slot;
        this.amount = amount;
    }

    public BuyPacket(FriendlyByteBuf buffer) {
        this.slot = buffer.readVarInt();
        this.amount = buffer.readVarInt();
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.slot);
        buffer.writeVarInt(this.amount);
    }

    public static void handle(BuyPacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                ShopManager.get().buy(player, packet.slot, packet.amount);
            }
        });
        context.setPacketHandled(true);
    }
}
