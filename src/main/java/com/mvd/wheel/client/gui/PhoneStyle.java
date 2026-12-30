package com.mvd.wheel.client.gui;

import net.minecraft.client.gui.GuiGraphics;

public class PhoneStyle {
    public static final int BG_DARK = 0xEE0A140A;
    public static final int BG_DARKER = 0xFF050A05;
    public static final int BG_HEADER = 0xFF1A2E0F;
    public static final int BG_FIELD = 0xCC0B140A;
    public static final int LIME = 0xFFA3E635;
    public static final int LIME_DIM = 0xFF84CC16;
    public static final int LIME_BORDER = 0xFF4D7C0F;
    public static final int LIME_GLOW = 0x60A3E635;
    public static final int TEXT_WHITE = 0xFFF7FEE7;
    public static final int TEXT_GRAY = 0xFFA3B18A;
    public static final int TEXT_DIM = 0xFF708060;
    public static final int TEXT_YELLOW = 0xFFFACC15;
    public static final int TEXT_GREEN = 0xFF86EFAC;
    public static final int TEXT_RED = 0xFFF87171;

    public static void drawPanel(GuiGraphics g, int x, int y, int w, int h) {
        g.fillGradient(x, y, x + w, y + h, BG_DARK, BG_DARKER);
        g.fill(x, y, x + w, y + 22, BG_HEADER);
        drawBorder(g, x, y, w, h, LIME_DIM);
        drawCornerAccents(g, x, y, w, h, LIME);
        g.hLine(x + 1, x + w - 2, y + 22, LIME);
        g.fillGradient(x + 1, y + 23, x + w - 1, y + 27, LIME_GLOW, 0x00A3E635);
    }

    public static void drawBorder(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.hLine(x, x + w - 1, y, color);
        g.hLine(x, x + w - 1, y + h - 1, color);
        g.vLine(x, y, y + h - 1, color);
        g.vLine(x + w - 1, y, y + h - 1, color);
    }

    public static void drawCornerAccents(GuiGraphics g, int x, int y, int w, int h, int color) {
        int len = 10;
        g.hLine(x, x + len, y, color);
        g.vLine(x, y, y + len, color);
        g.hLine(x + w - len - 1, x + w - 1, y, color);
        g.vLine(x + w - 1, y, y + len, color);
        g.hLine(x, x + len, y + h - 1, color);
        g.vLine(x, y + h - len - 1, y + h - 1, color);
        g.hLine(x + w - len - 1, x + w - 1, y + h - 1, color);
        g.vLine(x + w - 1, y + h - len - 1, y + h - 1, color);
    }

    public static void drawField(GuiGraphics g, int x, int y, int w, int h, boolean focused) {
        g.fill(x, y, x + w, y + h, BG_FIELD);
        drawBorder(g, x, y, w, h, focused ? LIME : LIME_BORDER);
    }

    public static void drawCard(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x + 2, y + 2, x + w + 2, y + h + 2, 0x40000000);
        g.fillGradient(x, y, x + w, y + h, 0xCC102010, 0xCC071007);
        drawBorder(g, x, y, w, h, LIME_BORDER);
    }
}