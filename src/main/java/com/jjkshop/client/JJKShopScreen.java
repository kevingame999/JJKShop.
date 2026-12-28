package com.jjkshop.client;

import com.jjkshop.network.BuyPacket;
import com.jjkshop.network.NetworkHandler;
import com.jjkshop.network.RequestShopPacket;
import com.jjkshop.network.SellPacket;
import com.jjkshop.shop.ShopSlotData;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class JJKShopScreen extends Screen {

    private static final int PANEL_W = 364;
    private static final int PANEL_H = 238;
    private static final int CELL_W = 78;
    private static final int CELL_H = 62;
    private static final int GAP = 8;
    private static final int COLUMNS = 4;
    private static final int ROWS = 2;
    private static final int MAX_SLOTS = COLUMNS * ROWS;

    private static final int PANEL_BG = 0xF2131020;
    private static final int BORDER = 0xFF352B52;
    private static final int ACCENT = 0xFF9A6BFF;
    private static final int TEXT = 0xFFEDE7FF;
    private static final int MUTED = 0xFF9C93B8;
    private static final int GOLD = 0xFFFFC46B;
    private static final int CELL_BG = 0xFF1E1834;
    private static final int CELL_HOVER = 0xFF2B2344;
    private static final int BUTTON_BG = 0xFF2A2140;
    private static final int BUTTON_HOVER = 0xFF6B4BD6;

    private int left;
    private int top;

    public JJKShopScreen() {
        super(Component.translatable("gui.jjkshop.title"));
    }

    @Override
    protected void init() {
        super.init();
        this.left = (this.width - PANEL_W) / 2;
        this.top = (this.height - PANEL_H) / 2;
        NetworkHandler.sendToServer(new RequestShopPacket());
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0xB0000000);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);

        graphics.fill(this.left - 1, this.top - 1, this.left + PANEL_W + 1, this.top + PANEL_H + 1, BORDER);
        graphics.fill(this.left, this.top, this.left + PANEL_W, this.top + PANEL_H, PANEL_BG);
        graphics.fill(this.left, this.top, this.left + PANEL_W, this.top + 2, ACCENT);

        String title = this.title.getString();
        graphics.drawString(this.font, title, this.left + 16, this.top + 12, TEXT, false);

        String balance = Component.translatable("gui.jjkshop.balance").getString() + ": " + ClientShopData.getBalance();
        graphics.drawString(this.font, balance,
                this.left + PANEL_W - 16 - this.font.width(balance), this.top + 12, GOLD, false);

        String timer = Component.translatable("gui.jjkshop.restock").getString() + " " + ClientShopData.timer();
        graphics.drawString(this.font, timer, this.left + 16, this.top + 30, MUTED, false);

        List<ShopSlotData> slots = ClientShopData.getSlots();
        if (slots.isEmpty()) {
            String empty = Component.translatable("gui.jjkshop.empty").getString();
            graphics.drawString(this.font, empty,
                    this.left + (PANEL_W - this.font.width(empty)) / 2, this.top + 108, MUTED, false);
        }

        for (int i = 0; i < MAX_SLOTS; i++) {
            int cellX = this.left + 14 + (i % COLUMNS) * (CELL_W + GAP);
            int cellY = this.top + 56 + (i / COLUMNS) * (CELL_H + GAP);
            boolean hovered = inside(mouseX, mouseY, cellX, cellY, CELL_W, CELL_H);
            graphics.fill(cellX, cellY, cellX + CELL_W, cellY + CELL_H, hovered ? CELL_HOVER : CELL_BG);
            if (i < slots.size()) {
                renderSlot(graphics, slots.get(i), cellX, cellY, mouseX, mouseY);
            }
        }

        renderQuickSell(graphics, mouseX, mouseY);
    }

    private void renderSlot(GuiGraphics graphics, ShopSlotData slot, int cellX, int cellY, int mouseX, int mouseY) {
        if (slot.stacks.isEmpty()) {
            return;
        }

        ItemStack icon = slot.stacks.get(0);
        graphics.renderItem(icon, cellX + 5, cellY + 5);
        graphics.renderItemDecorations(this.font, icon, cellX + 5, cellY + 5);

        String name = this.font.plainSubstrByWidth(slot.displayName, CELL_W - 28);
        graphics.drawString(this.font, name, cellX + 24, cellY + 7, slot.rarityColor(), false);

        String price = slot.buyPrice + "c";
        graphics.drawString(this.font, price, cellX + 6, cellY + 26, GOLD, false);

        String stock = slot.remaining < 0 ? "\u221E" : "x" + slot.remaining;
        graphics.drawString(this.font, stock,
                cellX + CELL_W - 6 - this.font.width(stock), cellY + 26, MUTED, false);

        int buttonX = cellX + 5;
        int buttonY = cellY + CELL_H - 18;
        int buttonW = CELL_W - 10;
        int buttonH = 13;
        boolean soldOut = slot.remaining == 0;
        boolean hovered = !soldOut && inside(mouseX, mouseY, buttonX, buttonY, buttonW, buttonH);

        graphics.fill(buttonX, buttonY, buttonX + buttonW, buttonY + buttonH,
                hovered ? BUTTON_HOVER : BUTTON_BG);

        String label = Component.translatable(soldOut ? "gui.jjkshop.sold_out" : "gui.jjkshop.buy").getString();
        graphics.drawString(this.font, label,
                buttonX + (buttonW - this.font.width(label)) / 2, buttonY + 3,
                soldOut ? 0xFF6B6480 : TEXT, false);
    }

    private void renderQuickSell(GuiGraphics graphics, int mouseX, int mouseY) {
        int x = this.left + 14;
        int y = this.top + PANEL_H - 36;
        int w = PANEL_W - 28;
        int h = 24;

        boolean hovered = inside(mouseX, mouseY, x, y, w, h);
        graphics.fill(x, y, x + w, y + h, hovered ? 0xFF3A2A5C : 0xFF221A3A);

        ItemStack held = this.minecraft == null || this.minecraft.player == null
                ? ItemStack.EMPTY
                : this.minecraft.player.getMainHandItem();
        if (!held.isEmpty()) {
            graphics.renderItem(held, x + 4, y + 4);
        }

        String label = Component.translatable("gui.jjkshop.quick_sell").getString();
        graphics.drawString(this.font, label, x + 26, y + 4, TEXT, false);

        String hint = held.isEmpty()
                ? Component.translatable("gui.jjkshop.empty_hand").getString()
                : held.getHoverName().getString();
        graphics.drawString(this.font, this.font.plainSubstrByWidth(hint, w - 34), x + 26, y + 14, MUTED, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            List<ShopSlotData> slots = ClientShopData.getSlots();

            for (int i = 0; i < Math.min(slots.size(), MAX_SLOTS); i++) {
                int cellX = this.left + 14 + (i % COLUMNS) * (CELL_W + GAP);
                int cellY = this.top + 56 + (i / COLUMNS) * (CELL_H + GAP);
                if (inside(mouseX, mouseY, cellX + 5, cellY + CELL_H - 18, CELL_W - 10, 13)) {
                    if (slots.get(i).remaining != 0) {
                        NetworkHandler.sendToServer(new BuyPacket(i, 1));
                    }
                    return true;
                }
            }

            int x = this.left + 14;
            int y = this.top + PANEL_H - 36;
            if (inside(mouseX, mouseY, x, y, PANEL_W - 28, 24)) {
                NetworkHandler.sendToServer(new SellPacket());
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private static boolean inside(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
