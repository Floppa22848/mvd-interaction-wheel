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

public class WantedReasonScreen extends Screen {
    private final List<UUID> uuids;
    private final List<String> names;
    private final UUID targetUuid;
    private final String targetName;
    private final Screen returnTo;
    private EditBox reasonField;
    private String error = "";
    private int panelX, panelY, panelW, panelH;

    public WantedReasonScreen(List<UUID> uuids, List<String> names, UUID targetUuid, String targetName, Screen returnTo) {
        super(Component.literal("Причина розыска"));
        this.uuids = uuids;
        this.names = names;
        this.targetUuid = targetUuid;
        this.targetName = targetName;
        this.returnTo = returnTo;
    }

    private void goBack() {
        ClientSoundHelper.playWheelSelect();
        if (returnTo != null) Minecraft.getInstance().setScreen(returnTo);
        else Minecraft.getInstance().setScreen(new TabletDocSelectScreen(uuids, names, targetUuid, targetName));
    }

    @Override
    protected void init() {
        panelW = Math.min(360, width - 16);
        panelH = 180;
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;

        reasonField = new EditBox(font, panelX + 16, panelY + 66, panelW - 32, 14, Component.literal("Причина"));
        reasonField.setMaxLength(80);
        reasonField.setBordered(false);
        addRenderableWidget(reasonField);

        addRenderableWidget(new StyledButton(width / 2 - 100, panelY + 96, 95, 20,
                Component.literal("В розыск"), b -> submit()));
        addRenderableWidget(new StyledButton(width / 2 + 5, panelY + 96, 95, 20,
                Component.literal("Отмена"), b -> goBack()));
    }

    private void submit() {
        String reason = reasonField.getValue().trim();
        if (reason.isEmpty()) {
            error = "Укажите причину";
            ClientSoundHelper.playError();
            return;
        }
        ModNetwork.CHANNEL.sendToServer(new WantedActionPacket(targetUuid, targetName, reason, 0));
        ClientSoundHelper.playStamp();
        goBack();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        UiStyle.drawPanel(g, panelX, panelY, panelW, panelH);
        g.drawCenteredString(font, "Добавить в розыск", width / 2, panelY + 8, UiStyle.CYAN);
        g.drawCenteredString(font, targetName, width / 2, panelY + 34, UiStyle.TEXT_YELLOW);
        g.drawString(font, "Причина:", panelX + 16, panelY + 52, UiStyle.TEXT_GRAY);
        UiStyle.drawField(g, panelX + 14, panelY + 64, panelW - 28, 18, reasonField.isFocused());
        if (!error.isEmpty()) g.drawCenteredString(font, error, width / 2, panelY + 124, UiStyle.TEXT_RED);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}