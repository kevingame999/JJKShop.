package com.jjkshop.network;

import com.jjkshop.client.ClientShopData;
import com.jjkshop.shop.ShopSlotData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.List;
import java.util.function.Supplier;

public class SyncShopPacket {

    private final List<ShopSlotData> slots;
    private final int secondsUntilRestock;

    public SyncShopPacket(List<ShopSlotData> slots, int secondsUntilRestock) {
        this.slots = slots;
        this.secondsUntilRestock = secondsUntilRestock;
    }

    public SyncShopPacket(FriendlyByteBuf buffer) {
        this.slots = buffer.readList(ShopSlotData::decode);
        this.secondsUntilRestock = buffer.readVarInt();
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeCollection(this.slots, (buf, slot) -> slot.encode(buf));
        buffer.writeVarInt(this.secondsUntilRestock);
    }

    public static void handle(SyncShopPacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientShopData.setSlots(packet.slots, packet.secondsUntilRestock)));
        context.setPacketHandled(true);
    }
}
