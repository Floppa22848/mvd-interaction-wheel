package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.DocFont;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class PrintedFineScreen extends Screen {
    private final String text;
    public PrintedFineScreen(ItemStack stack) {
        super(Component.literal("Распечатанный штраф"));
        this.text = stack.getOrCreateTag().getString("FineText");
    }
    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int w = Math.min(420, width - 20); int h = Math.min(300, height - 20);
        int x = (width - w) / 2; int y = (height - h) / 2;
        g.fill(x, y, x + w, y + h, 0xFF8A8A8A);
        g.fill(x + 4, y + 4, x + w - 4, y + h - 4, 0xFFF5F0E1);
        DocFont.drawCentered(g, "РАСПЕЧАТАННЫЙ ШТРАФ", width / 2, y + 14, 0xFF1A1A1A);
        if (text == null || text.isEmpty()) { DocFont.drawCentered(g, "Пустой бланк", width / 2, height / 2, 0xFF333333); return; }
        String[] lines = text.split("\n");
        int ly = y + 38;
        for (String line : lines) {
            if (ly > y + h - 16) break;
            DocFont.draw(g, line, x + 14, ly, 0xFF1A1A1A);
            ly += 13;
        }
    }
    @Override public boolean isPauseScreen() { return false; }
}