package com.mvd.wheel.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class DocFont {
    public static final ResourceLocation ID = new ResourceLocation("mvdwheel", "doc");

    public static Component text(String s) {
        return Component.literal(s).withStyle(style -> style.withFont(ID));
    }

    public static void draw(GuiGraphics g, String s, int x, int y, int color) {
        g.drawString(Minecraft.getInstance().font, text(s), x, y, color, false);
    }

    public static void drawCentered(GuiGraphics g, String s, int centerX, int y, int color) {
        Component c = text(s);
        int w = Minecraft.getInstance().font.width(c);
        g.drawString(Minecraft.getInstance().font, c, centerX - w / 2, y, color, false);
    }

    public static int width(String s) {
        return Minecraft.getInstance().font.width(text(s));
    }
}