package com.mvd.wheel.client.gui;

import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.TabletAuthPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class TabletLoginScreen extends Screen {
    private EditBox passwordField;
    private String error = "";

    public TabletLoginScreen() {
        super(Component.literal("КПК МВД — Вход"));
    }

    public void setError(String msg) { this.error = msg; }

    @Override
    protected void init() {
        int cx = width / 2, cy = height / 2;
        int pw = Math.min(200, width - 40);
        passwordField = new EditBox(font, cx - pw / 2, cy - 16, pw, 18, Component.literal("Пароль"));
        passwordField.setMaxLength(32);
        addRenderableWidget(passwordField);

        addRenderableWidget(new Button.Builder(Component.literal("Войти / Зарегистрировать"), b ->
                ModNetwork.CHANNEL.sendToServer(new TabletAuthPacket(passwordField.getValue())))
                .bounds(cx - pw / 2, cy + 12, pw, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int panelW = Math.min(320, width - 24);
        int panelH = 150;
        int x = (width - panelW) / 2;
        int y = (height - panelH) / 2;
        g.fill(x, y, x + panelW, y + panelH, 0xDD0B192C);
        g.fill(x, y, x + panelW, y + 22, 0xEE12304A);

        g.drawCenteredString(font, "КПК МВД РФ", width / 2, y + 7, 0xFF4FC3F7);
        g.drawCenteredString(font, "Введите пароль (первый вход = регистрация)", width / 2, y + 34, 0xFFAAAAAA);
        g.drawCenteredString(font, "Пароль (минимум 4 символа)", width / 2, height / 2 - 30, 0xFFCCCCCC);

        if (!error.isEmpty()) {
            g.drawCenteredString(font, error, width / 2, height / 2 + 42, 0xFFFF5555);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}