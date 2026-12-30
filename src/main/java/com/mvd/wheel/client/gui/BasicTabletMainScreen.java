package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientSoundHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class BasicTabletMainScreen extends Screen {
    private final String rank; private int panelX, panelY, panelW, panelH;
    public BasicTabletMainScreen(String rank) { super(Component.literal("Базовый КПК")); this.rank = rank == null || rank.isEmpty() ? "Без звания" : rank; }
    @Override protected void init() {
        panelW = Math.min(380, width - 16); panelH = Math.min(300, height - 16); panelX = (width - panelW) / 2; panelY = (height - panelH) / 2;
        int cx = width / 2; int bw = Math.min(240, panelW - 40); int y = panelY + 92; int step = 30;
        addRenderableWidget(new StyledButton(cx - bw / 2, y, bw, 24, Component.literal("Штрафы"), b -> { ClientSoundHelper.playWheelSelect(); Minecraft.getInstance().setScreen(new BasicPlayersScreen(0, rank)); })); y += step;
        addRenderableWidget(new StyledButton(cx - bw / 2, y, bw, 24, Component.literal("Розыск"), b -> { ClientSoundHelper.playWheelSelect(); Minecraft.getInstance().setScreen(new BasicPlayersScreen(1, rank)); })); y += step;
        addRenderableWidget(new StyledButton(cx - bw / 2, y, bw, 24, Component.literal("Аннулировать права"), b -> { ClientSoundHelper.playWheelSelect(); Minecraft.getInstance().setScreen(new BasicPlayersScreen(2, rank)); })); y += step;
        addRenderableWidget(new StyledButton(cx - bw / 2, y, bw, 24, Component.literal("Аннулировать лицензию на оружие"), b -> { ClientSoundHelper.playWheelSelect(); Minecraft.getInstance().setScreen(new BasicPlayersScreen(3, rank)); })); y += step;
        addRenderableWidget(new StyledButton(cx - 60, panelY + panelH - 30, 120, 22, Component.literal("Закрыть"), b -> onClose()));
            addRenderableWidget(new StyledButton(width / 2 - 70, height - 40, 140, 20,
                net.minecraft.network.chat.Component.literal("Розыск"), b -> {
            com.mvd.wheel.client.ClientSoundHelper.playWheelSelect();
            net.minecraft.client.Minecraft.getInstance().setScreen(new com.mvd.wheel.client.gui.BasicWantedViewScreen(rank));
        }));
}
    private ResourceLocation skin() {
        var p = Minecraft.getInstance().player;
        return p != null ? p.getSkinTextureLocation() : DefaultPlayerSkin.getDefaultSkin();
    }
    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g); UiStyle.drawPanel(g, panelX, panelY, panelW, panelH);
        g.drawCenteredString(font, "Базовый КПК", width / 2, panelY + 8, UiStyle.CYAN);
        var p = Minecraft.getInstance().player;
        String owner = p != null ? p.getName().getString() : "—";
        int faceSize = 24; int fx = panelX + 16; int fy = panelY + 40;
        g.fill(fx - 2, fy - 2, fx + faceSize + 2, fy + faceSize + 2, 0xFF222222);
        PlayerFaceRenderer.draw(g, skin(), fx, fy, faceSize);
        g.drawString(font, "Владелец: " + owner, fx + faceSize + 10, fy + 2, UiStyle.TEXT_WHITE);
        g.drawString(font, "Звание: " + rank, fx + faceSize + 10, fy + 14, UiStyle.TEXT_YELLOW);
        super.render(g, mouseX, mouseY, partialTick);
    }
    @Override public boolean isPauseScreen() { return false; }
}