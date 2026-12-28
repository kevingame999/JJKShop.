package com.jjkshop.shop;

import com.jjkshop.JJKShopMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ShopEntry {

    public final String id;
    public final String displayName;
    public final List<ItemStack> stacks;
    public final long buyPrice;
    public final long sellPrice;
    public final String rarity;
    public final int weight;
    public final int stock;
    public final boolean combo;

    public ShopEntry(String id, String displayName, List<ItemStack> stacks, long buyPrice,
                     long sellPrice, String rarity, int weight, int stock, boolean combo) {
        this.id = id;
        this.displayName = displayName;
        this.stacks = stacks;
        this.buyPrice = buyPrice;
        this.sellPrice = sellPrice;
        this.rarity = rarity;
        this.weight = weight;
        this.stock = stock;
        this.combo = combo;
    }

    public static ShopEntry resolve(CatalogEntry config) {
        if (config == null) {
            return null;
        }

        List<ItemStack> stacks = new ArrayList<>();
        StringBuilder id = new StringBuilder();
        boolean isCombo = config.combo != null && !config.combo.isEmpty();

        if (isCombo) {
            for (CatalogEntry.ComboPart part : config.combo) {
                Item item = findItem(part.itemId);
                if (item == null) {
                    JJKShopMod.LOGGER.warn("Skipping combo '{}': unknown item {}", config.displayName, part.itemId);
                    return null;
                }
                stacks.add(new ItemStack(item, Math.max(1, part.count)));
            }
            id.append("combo");
            for (CatalogEntry.ComboPart part : config.combo) {
                id.append('+').append(part.itemId);
            }
        } else {
            Item item = findItem(config.itemId);
            if (item == null) {
                JJKShopMod.LOGGER.warn("Skipping shop entry: unknown item '{}'", config.itemId);
                return null;
            }
            stacks.add(new ItemStack(item, Math.max(1, config.count)));
            id.append(config.itemId);
        }

        String rarityName = config.rarity == null ? "common" : config.rarity.toLowerCase(Locale.ROOT);

        return new ShopEntry(id.toString(), config.displayName, stacks,
                Math.max(0L, config.buyPrice), Math.max(0L, config.sellPrice),
                rarityName, Math.max(1, config.weight), config.stock, isCombo);
    }

    private static Item findItem(String id) {
        if (id == null) {
            return null;
        }
        ResourceLocation location = ResourceLocation.tryParse(id);
        if (location == null || !ForgeRegistries.ITEMS.containsKey(location)) {
            return null;
        }
        Item item = ForgeRegistries.ITEMS.getValue(location);
        return item == null || item == Items.AIR ? null : item;
    }

    public String name() {
        if (this.displayName != null && !this.displayName.isEmpty()) {
            return this.displayName;
        }
        if (this.stacks.isEmpty()) {
            return this.id;
        }
        String base = this.stacks.get(0).getHoverName().getString();
        return this.combo ? base + " +" + (this.stacks.size() - 1) : base;
    }

    public boolean matches(ItemStack stack) {
        if (this.combo || stack.isEmpty() || this.stacks.isEmpty()) {
            return false;
        }
        return ItemStack.isSameItem(this.stacks.get(0), stack);
    }
}
