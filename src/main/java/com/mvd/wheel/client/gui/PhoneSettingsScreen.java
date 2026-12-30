package com.mvd.wheel.client.gui;

import net.minecraft.client.gui.GuiGraphics;

public class PhoneSettingsScreen extends PhoneBaseScreen {
    public PhoneSettingsScreen() { super("Настройки"); }
    @Override protected void buildWidgets() {}

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        drawFrame(g, "Настройки");
        if (data == null) return;
        int y = by + 34;
        PhoneStyle.drawCard(g, bx + 8, y - 6, bw - 16, 70);
        g.drawString(font, "SIM: " + (data.getString("PhoneNumber").isEmpty() ? "нет" : data.getString("PhoneNumber")), bx + 14, y, PhoneStyle.TEXT_WHITE);
        g.drawString(font, "Карта: " + (data.getString("CardNumber").isEmpty() ? "нет" : data.getString("CardNumber")), bx + 14, y + 14, PhoneStyle.TEXT_WHITE);
        g.drawString(font, "Баланс: " + data.getInt("CardBalance") + "р", bx + 14, y + 28, PhoneStyle.LIME);
        super.render(g, mouseX, mouseY, partialTick);
    }
}