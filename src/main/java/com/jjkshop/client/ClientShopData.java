package com.jjkshop.client;

import com.jjkshop.shop.ShopSlotData;

import java.util.Collections;
import java.util.List;

public final class ClientShopData {

    private static long balance;
    private static List<ShopSlotData> slots = Collections.emptyList();
    private static long restockAt;

    private ClientShopData() {
    }

    public static void setBalance(long value) {
        balance = value;
    }

    public static long getBalance() {
        return balance;
    }

    public static void setSlots(List<ShopSlotData> newSlots, int secondsUntilRestock) {
        slots = newSlots;
        restockAt = System.currentTimeMillis() + Math.max(0, secondsUntilRestock) * 1000L;
    }

    public static List<ShopSlotData> getSlots() {
        return slots;
    }

    public static int secondsLeft() {
        long remaining = restockAt - System.currentTimeMillis();
        return remaining <= 0L ? 0 : (int) (remaining / 1000L);
    }

    public static String timer() {
        int total = secondsLeft();
        return String.format("%02d:%02d", total / 60, total % 60);
    }
}
