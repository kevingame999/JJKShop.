package com.jjkshop;

import net.minecraftforge.common.ForgeConfigSpec;

public final class Config {

    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.IntValue RESTOCK_MINUTES;
    public static final ForgeConfigSpec.IntValue MIN_SLOTS;
    public static final ForgeConfigSpec.IntValue MAX_SLOTS;
    public static final ForgeConfigSpec.IntValue STARTING_COINS;
    public static final ForgeConfigSpec.BooleanValue ANNOUNCE_RESTOCK;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("JJK Item Shop settings").push("shop");

        RESTOCK_MINUTES = builder
                .comment("Minutes between automatic restocks.")
                .defineInRange("restockMinutes", 5, 1, 720);
        MIN_SLOTS = builder
                .comment("Minimum number of item slots in a rotation.")
                .defineInRange("minSlots", 6, 1, 27);
        MAX_SLOTS = builder
                .comment("Maximum number of item slots in a rotation.")
                .defineInRange("maxSlots", 8, 1, 27);
        STARTING_COINS = builder
                .comment("Coins granted the first time a player joins.")
                .defineInRange("startingCoins", 250, 0, Integer.MAX_VALUE);
        ANNOUNCE_RESTOCK = builder
                .comment("Send a chat message when the shop restocks.")
                .define("announceRestock", true);

        builder.pop();
        SPEC = builder.build();
    }

    private Config() {
    }
}
