package com.mvd.wheel.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public class PhoneSettingsScreen extends PhoneBaseScreen {
    public PhoneSettingsScreen() { super("Настройки"); }

    @Override
    protected void buildWidgets() {}

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        drawFrame(g, "Настройки");
        if (data == null) return;
        int y = by + 34;
        g.drawString(font, "SIM: " + (data.getString("PhoneNumber").isEmpty() ? "нет" : data.getString("PhoneNumber")), bx + 8, y, PhoneStyle.TEXT_WHITE);
        y += 14;
        g.drawString(font, "Карта: " + (data.getString("CardNumber").isEmpty() ? "нет" : data.getString("CardNumber")), bx + 8, y, PhoneStyle.TEXT_WHITE);
        y += 14;
        g.drawString(font, "Баланс: " + data.getInt("CardBalance") + "р", bx + 8, y, PhoneStyle.LIME);
        super.render(g, mouseX, mouseY, partialTick);
    }
}