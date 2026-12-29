package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.WantedActionPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.UUID;

public class BasicWantedAddScreen extends Screen {
    private final List<UUID> uuids; private final List<String> names;
    private final UUID targetUuid; private final String targetName; private final String rank;
    private EditBox reasonField; private String errorMsg = "";
    private int panelX, panelY, panelW, panelH;

    public BasicWantedAddScreen(List<UUID> uuids, List<String> names, UUID targetUuid, String targetName, String rank) {
        super(Component.literal("Базовый КПК — Розыск"));
        this.uuids = uuids; this.names = names; this.targetUuid = targetUuid; this.targetName = targetName; this.rank = rank;
    }
    @Override protected void init() {
        panelW = Math.min(360, width - 20); panelH = 190; panelX = (width - panelW) / 2; panelY = (height - panelH) / 2;
        reasonField = new EditBox(font, panelX + 16, panelY + 76, panelW - 32, 14, Component.literal("Причина"));
        reasonField.setMaxLength(128); reasonField.setBordered(false); addRenderableWidget(reasonField);
        int bw = (panelW - 40) / 2;
        addRenderableWidget(new StyledButton(panelX + 12, panelY + 116, bw, 22, Component.literal("Объявить"), b -> confirm()));
        addRenderableWidget(new StyledButton(panelX + 28 + bw, panelY + 116, bw, 22, Component.literal("Назад"), b -> { ClientSoundHelper.playWheelSelect(); Minecraft.getInstance().setScreen(new BasicPlayersScreen(1, rank)); }));
    }
    private void confirm() {
        String reason = reasonField.getValue().trim();
        if (reason.isEmpty()) { errorMsg = "Укажите причину"; ClientSoundHelper.playError(); return; }
        ModNetwork.CHANNEL.sendToServer(new WantedActionPacket(targetUuid, targetName, reason, 0));
        ClientSoundHelper.playStamp();
        Minecraft.getInstance().setScreen(new BasicPlayersScreen(1, rank));
    }
    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g); UiStyle.drawPanel(g, panelX, panelY, panelW, panelH);
        g.drawCenteredString(font, "Базовый КПК — Розыск", width / 2, panelY + 8, UiStyle.CYAN);
        g.drawCenteredString(font, "Гражданин: " + targetName, width / 2, panelY + 36, UiStyle.TEXT_YELLOW);
        g.drawString(font, "Причина розыска:", panelX + 16, panelY + 62, UiStyle.TEXT_GRAY);
        UiStyle.drawField(g, panelX + 14, panelY + 74, panelW - 28, 18, reasonField.isFocused());
        if (!errorMsg.isEmpty()) g.drawCenteredString(font, errorMsg, width / 2, panelY + 150, UiStyle.TEXT_RED);
        super.render(g, mouseX, mouseY, partialTick);
    }
    @Override public boolean isPauseScreen() { return false; }
}