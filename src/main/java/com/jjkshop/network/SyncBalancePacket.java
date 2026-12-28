package com.jjkshop.network;

import com.jjkshop.client.ClientShopData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncBalancePacket {

    private final long balance;

    public SyncBalancePacket(long balance) {
        this.balance = balance;
    }

    public SyncBalancePacket(FriendlyByteBuf buffer) {
        this.balance = buffer.readLong();
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeLong(this.balance);
    }

    public static void handle(SyncBalancePacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientShopData.setBalance(packet.balance)));
        context.setPacketHandled(true);
    }
}
