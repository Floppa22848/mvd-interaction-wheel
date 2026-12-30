package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientSoundHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class PhoneAppScreen extends Screen {
    private final int appId;
    private final String appName;

    public PhoneAppScreen(int appId, String appName) {
        super(Component.literal(appName));
        this.appId = appId;
        this.appName = appName;
    }

    @Override
    protected void init() {
        int cx = width / 2;
        addRenderableWidget(new StyledButton(cx - 70, height / 2 + 52, 140, 22,
                Component.literal("Назад в меню"), b -> {
            ClientSoundHelper.playWheelSelect();
            Minecraft.getInstance().setScreen(new PhoneScreen());
        }));
        addRenderableWidget(new StyledButton(cx - 50, height / 2 + 80, 100, 20,
                Component.literal("Закрыть"), b -> onClose()));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int bw = Math.min(230, width - 16);
        int bh = Math.min(390, height - 12);
        int bx = (width - bw) / 2;
        int by = (height - bh) / 2;
        UiStyle.drawPanel(g, bx, by, bw, bh);
        g.drawCenteredString(font, appName, width / 2, by + 10, UiStyle.CYAN);
        g.drawCenteredString(font, "Приложение готовится к запуску...", width / 2, height / 2 - 10, UiStyle.TEXT_WHITE);
        g.drawCenteredString(font, "(БульбаБанк / ГосУслуги / Камера / Галерея / Max)", width / 2, height / 2 + 10, UiStyle.TEXT_GRAY);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}