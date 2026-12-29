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
        passwordField = new EditBox(font, cx - 90, cy - 20, 180, 20, Component.literal("Пароль"));
        passwordField.setFormatter((text, pos) -> Component.literal("*".repeat(text.length())));
        addRenderableWidget(passwordField);

        addRenderableWidget(new Button.Builder(Component.literal("Войти / Зарегистрировать"), b ->
                ModNetwork.CHANNEL.sendToServer(new TabletAuthPacket(passwordField.getValue())))
                .bounds(cx - 90, cy + 12, 180, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int x = width / 2 - 140, y = height / 2 - 90;
        g.fill(x, y, x + 280, y + 180, 0xDD0B192C);
        g.drawCenteredString(font, "КПК МВД РФ", width / 2, y + 16, 0xFF4FC3F7);
        g.drawCenteredString(font, "Введите пароль (первый вход = регистрация)", width / 2, y + 34, 0xFFAAAAAA);
        if (!error.isEmpty()) {
            g.drawCenteredString(font, error, width / 2, height / 2 + 44, 0xFFFF5555);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}