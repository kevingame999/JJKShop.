package com.jjkshop.shop;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class CatalogEntry {

    @SerializedName("item_id")
    public String itemId;

    @SerializedName("count")
    public int count = 1;

    @SerializedName("buy_price")
    public long buyPrice = 1L;

    @SerializedName("sell_price")
    public long sellPrice = 0L;

    @SerializedName("rarity")
    public String rarity = "common";

    @SerializedName("weight")
    public int weight = 10;

    @SerializedName("stock")
    public int stock = 1;

    @SerializedName("display_name")
    public String displayName;

    @SerializedName("combo")
    public List<ComboPart> combo;

    public static class ComboPart {

        @SerializedName("item_id")
        public String itemId;

        @SerializedName("count")
        public int count = 1;
    }
}
