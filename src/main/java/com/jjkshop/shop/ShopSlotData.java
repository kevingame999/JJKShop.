package com.jjkshop.shop;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Locale;

public class ShopSlotData {

    public final String entryId;
    public final String displayName;
    public final List<ItemStack> stacks;
    public final long buyPrice;
    public final String rarity;
    public final int remaining;
    public final int maxStock;

    public ShopSlotData(String entryId, String displayName, List<ItemStack> stacks, long buyPrice,
                        String rarity, int remaining, int maxStock) {
        this.entryId = entryId;
        this.displayName = displayName;
        this.stacks = stacks;
        this.buyPrice = buyPrice;
        this.rarity = rarity;
        this.remaining = remaining;
        this.maxStock = maxStock;
    }

    public int rarityColor() {
        String key = this.rarity == null ? "common" : this.rarity.toLowerCase(Locale.ROOT);
        switch (key) {
            case "rare":
                return 0xFF6FB6FF;
            case "epic":
                return 0xFFC08BFF;
            case "legendary":
                return 0xFFFFC46B;
            default:
                return 0xFFE8E3F5;
        }
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeUtf(this.entryId, 128);
        buffer.writeUtf(this.displayName, 128);
        buffer.writeCollection(this.stacks, (buf, stack) -> buf.writeItem(stack));
        buffer.writeVarLong(this.buyPrice);
        buffer.writeUtf(this.rarity == null ? "common" : this.rarity, 16);
        buffer.writeVarInt(this.remaining);
        buffer.writeVarInt(this.maxStock);
    }

    public static ShopSlotData decode(FriendlyByteBuf buffer) {
        String entryId = buffer.readUtf(128);
        String displayName = buffer.readUtf(128);
        List<ItemStack> stacks = buffer.readList(buf -> buf.readItem());
        long buyPrice = buffer.readVarLong();
        String rarity = buffer.readUtf(16);
        int remaining = buffer.readVarInt();
        int maxStock = buffer.readVarInt();
        return new ShopSlotData(entryId, displayName, stacks, buyPrice, rarity, remaining, maxStock);
    }
}
