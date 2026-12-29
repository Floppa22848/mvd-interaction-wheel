package com.mvd.wheel.client.gui;

import com.mvd.wheel.network.BasicTabletAuthPacket;
import com.mvd.wheel.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class BasicTabletLoginScreen extends Screen {
    private EditBox passwordField; private String error = "";
    private int fieldX, fieldY, fieldW, panelX, panelY, panelW, panelH;
    public BasicTabletLoginScreen() { super(Component.literal("Базовый КПК")); }
    public void setError(String msg) { this.error = msg; }
    @Override protected void init() {
        panelW = Math.min(360, width - 20); panelH = 180; panelX = (width - panelW) / 2; panelY = (height - panelH) / 2;
        fieldW = Math.min(220, panelW - 40); fieldX = (width - fieldW) / 2; fieldY = panelY + 82;
        passwordField = new EditBox(font, fieldX + 6, fieldY + 3, fieldW - 12, 13, Component.literal("Пароль")); passwordField.setMaxLength(32); passwordField.setBordered(false); addRenderableWidget(passwordField);
        addRenderableWidget(new StyledButton(fieldX, panelY + 112, fieldW, 22, Component.literal("Войти"), b -> ModNetwork.CHANNEL.sendToServer(new BasicTabletAuthPacket(passwordField.getValue()))));
    }
    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g); UiStyle.drawPanel(g, panelX, panelY, panelW, panelH);
        g.drawCenteredString(font, "Базовый КПК", width / 2, panelY + 8, UiStyle.CYAN);
        g.drawCenteredString(font, "Вход по паролю базы правительственного уровня", width / 2, panelY + 36, UiStyle.TEXT_GRAY);
        g.drawCenteredString(font, "Пароль:", width / 2, panelY + 68, UiStyle.TEXT_WHITE);
        UiStyle.drawField(g, fieldX, fieldY, fieldW, 19, passwordField.isFocused());
        if (!error.isEmpty()) g.drawCenteredString(font, error, width / 2, panelY + 144, UiStyle.TEXT_RED);
        super.render(g, mouseX, mouseY, partialTick);
    }
    @Override public boolean isPauseScreen() { return false; }
}