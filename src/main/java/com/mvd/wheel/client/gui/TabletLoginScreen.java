package com.mvd.wheel.client.gui;

import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.TabletAuthPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class TabletLoginScreen extends Screen {
    private EditBox passwordField;
    private String error = "";
    private int fieldX, fieldY, fieldW;
    private int panelX, panelY, panelW, panelH;

    public TabletLoginScreen() {
        super(Component.literal("База данных МВД РФ"));
    }

    public void setError(String msg) { this.error = msg; }

    @Override
    protected void init() {
        panelW = Math.min(360, width - 24);
        panelH = 200;
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;

        fieldW = Math.min(240, panelW - 40);
        fieldX = (width - fieldW) / 2;
        fieldY = panelY + 92;

        passwordField = new EditBox(font, fieldX + 6, fieldY + 1, fieldW - 12, 16, Component.literal("Пароль"));
        passwordField.setMaxLength(32);
        passwordField.setBordered(false);
        addRenderableWidget(passwordField);

        addRenderableWidget(new StyledButton(fieldX, panelY + 124, fieldW, 22,
                Component.literal("Войти"), b ->
                ModNetwork.CHANNEL.sendToServer(new TabletAuthPacket(passwordField.getValue()))));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        UiStyle.drawPanel(g, panelX, panelY, panelW, panelH);

        g.drawCenteredString(font, "База данных МВД РФ", width / 2, panelY + 8, UiStyle.CYAN);
        g.drawCenteredString(font, "Авторизация", width / 2, panelY + 38, UiStyle.TEXT_GRAY);
        g.drawCenteredString(font, "Введите пароль (первый вход = регистрация)", width / 2, panelY + 54, UiStyle.TEXT_DIM);
        g.drawCenteredString(font, "Пароль:", width / 2, panelY + 76, UiStyle.TEXT_WHITE);

        UiStyle.drawField(g, fieldX, fieldY, fieldW, 18, passwordField.isFocused());

        if (!error.isEmpty()) {
            g.drawCenteredString(font, error, width / 2, panelY + 158, UiStyle.TEXT_RED);
        }

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}