package com.mvd.wheel.client.gui;

import net.minecraft.client.gui.GuiGraphics;

public class UiStyle {
    public static final int BG_DARK = 0xDD0A1420;
    public static final int BG_DARKER = 0xEE050A10;
    public static final int BG_HEADER = 0xEE0E2238;
    public static final int BG_FIELD = 0xCC000000;
    public static final int CYAN = 0xFF00E5FF;
    public static final int CYAN_DIM = 0xFF4FC3F7;
    public static final int CYAN_BORDER = 0xFF2A6A8A;
    public static final int CYAN_GLOW = 0x6000E5FF;
    public static final int TEXT_WHITE = 0xFFFFFFFF;
    public static final int TEXT_GRAY = 0xFFAAAAAA;
    public static final int TEXT_DIM = 0xFF777777;
    public static final int TEXT_YELLOW = 0xFFFFD54F;
    public static final int TEXT_GREEN = 0xFF66FF99;
    public static final int TEXT_RED = 0xFFFF5555;

    public static void drawPanel(GuiGraphics g, int x, int y, int w, int h) {
        g.fillGradient(x, y, x + w, y + h, BG_DARK, BG_DARKER);
        g.fill(x, y, x + w, y + 24, BG_HEADER);
        drawBorder(g, x, y, w, h, CYAN_DIM);
        drawCornerAccents(g, x, y, w, h, CYAN);
        g.hLine(x + 1, x + w - 2, y + 24, CYAN);
        g.fillGradient(x + 1, y + 25, x + w - 1, y + 30, CYAN_GLOW, 0x0000E5FF);
    }

    public static void drawBorder(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.hLine(x, x + w - 1, y, color);
        g.hLine(x, x + w - 1, y + h - 1, color);
        g.vLine(x, y, y + h - 1, color);
        g.vLine(x + w - 1, y, y + h - 1, color);
    }

    public static void drawCornerAccents(GuiGraphics g, int x, int y, int w, int h, int color) {
        int len = 12;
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
        drawBorder(g, x, y, w, h, focused ? CYAN : CYAN_BORDER);
    }
}