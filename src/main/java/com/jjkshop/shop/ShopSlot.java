package com.jjkshop.shop;

public class ShopSlot {

    public final ShopEntry entry;
    public int remaining;

    public ShopSlot(ShopEntry entry) {
        this.entry = entry;
        this.remaining = entry.stock <= 0 ? -1 : entry.stock;
    }

    public ShopSlotData toData() {
        return new ShopSlotData(this.entry.id, this.entry.name(), this.entry.stacks,
                this.entry.buyPrice, this.entry.rarity, this.remaining, this.entry.stock);
    }
}
