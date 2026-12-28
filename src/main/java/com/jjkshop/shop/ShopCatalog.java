package com.jjkshop.shop;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.jjkshop.Config;
import com.jjkshop.JJKShopMod;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ShopCatalog {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final List<ShopEntry> ENTRIES = new ArrayList<>();
    private static int minSlots = -1;
    private static int maxSlots = -1;

    private ShopCatalog() {
    }

    public static void load() {
        ENTRIES.clear();
        minSlots = -1;
        maxSlots = -1;

        Path path = FMLPaths.CONFIGDIR.get().resolve("jjkshop_items.json");
        if (!Files.exists(path)) {
            copyDefault(path);
        }
        if (!Files.exists(path)) {
            return;
        }

        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();

            if (root.has("min_slots")) {
                minSlots = root.get("min_slots").getAsInt();
            }
            if (root.has("max_slots")) {
                maxSlots = root.get("max_slots").getAsInt();
            }

            JsonArray items = root.getAsJsonArray("items");
            int skipped = 0;
            if (items != null) {
                for (JsonElement element : items) {
                    CatalogEntry config = GSON.fromJson(element, CatalogEntry.class);
                    ShopEntry entry = ShopEntry.resolve(config);
                    if (entry == null) {
                        skipped++;
                        continue;
                    }
                    ENTRIES.add(entry);
                }
            }
            JJKShopMod.LOGGER.info("JJK Item Shop loaded {} entries ({} skipped)", ENTRIES.size(), skipped);
        } catch (Exception exception) {
            JJKShopMod.LOGGER.error("Could not read jjkshop_items.json", exception);
        }
    }

    private static void copyDefault(Path target) {
        try (InputStream stream = ShopCatalog.class.getResourceAsStream("/jjkshop_items.json")) {
            if (stream == null) {
                JJKShopMod.LOGGER.warn("No bundled default catalog found in the jar");
                return;
            }
            Files.createDirectories(target.getParent());
            Files.copy(stream, target);
        } catch (Exception exception) {
            JJKShopMod.LOGGER.error("Could not write the default jjkshop_items.json", exception);
        }
    }

    public static List<ShopEntry> entries() {
        return Collections.unmodifiableList(ENTRIES);
    }

    public static int minSlots() {
        return minSlots > 0 ? minSlots : Config.MIN_SLOTS.get();
    }

    public static int maxSlots() {
        return maxSlots > 0 ? maxSlots : Config.MAX_SLOTS.get();
    }
}
