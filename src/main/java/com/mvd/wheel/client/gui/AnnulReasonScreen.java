package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.AnnulDocumentPacket;
import com.mvd.wheel.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.UUID;

public class AnnulReasonScreen extends Screen {
    private final List<UUID> uuids; private final List<String> names;
    private final UUID targetUuid; private final String targetName; private final int docType;
    private final int basicMode; private final String basicRank;
    private EditBox reasonField; private String errorMsg = "";
    private int panelX, panelY, panelW, panelH;

    public AnnulReasonScreen(List<UUID> uuids, List<String> names, UUID targetUuid, String targetName, int docType, int basicMode, String basicRank) {
        super(Component.literal("Аннулирование документа"));
        this.uuids = uuids; this.names = names; this.targetUuid = targetUuid; this.targetName = targetName;
        this.docType = docType; this.basicMode = basicMode; this.basicRank = basicRank;
    }
    private static String titleFor(int t) { return switch (t) { case 0 -> "Паспорт"; case 1 -> "Права"; case 2 -> "Лицензия на оружие"; case 3 -> "Удостоверение"; default -> "Документ"; }; }
    @Override protected void init() {
        panelW = Math.min(360, width - 20); panelH = 190; panelX = (width - panelW) / 2; panelY = (height - panelH) / 2;
        reasonField = new EditBox(font, panelX + 16, panelY + 76, panelW - 32, 14, Component.literal("Причина"));
        reasonField.setMaxLength(128); reasonField.setBordered(false); addRenderableWidget(reasonField);
        int bw = (panelW - 40) / 2;
        addRenderableWidget(new StyledButton(panelX + 12, panelY + 116, bw, 22, Component.literal("Подтвердить"), b -> confirm()));
        addRenderableWidget(new StyledButton(panelX + 28 + bw, panelY + 116, bw, 22, Component.literal("Назад"), b -> { ClientSoundHelper.playWheelSelect(); goBack(); }));
    }
    private void confirm() {
        String reason = reasonField.getValue().trim();
        if (reason.isEmpty()) { errorMsg = "Укажите причину"; ClientSoundHelper.playError(); return; }
        ModNetwork.CHANNEL.sendToServer(new AnnulDocumentPacket(targetUuid, docType, reason));
        ClientSoundHelper.playStamp();
        goBack();
    }
    private void goBack() {
        if (basicMode >= 0) Minecraft.getInstance().setScreen(new BasicPlayersScreen(basicMode, basicRank));
        else Minecraft.getInstance().setScreen(new TabletDocSelectScreen(uuids, names, targetUuid, targetName));
    }
    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g); UiStyle.drawPanel(g, panelX, panelY, panelW, panelH);
        g.drawCenteredString(font, "Аннулирование документа", width / 2, panelY + 8, UiStyle.CYAN);
        g.drawCenteredString(font, titleFor(docType) + " — " + targetName, width / 2, panelY + 36, UiStyle.TEXT_YELLOW);
        g.drawString(font, "Причина аннулирования:", panelX + 16, panelY + 62, UiStyle.TEXT_GRAY);
        UiStyle.drawField(g, panelX + 14, panelY + 74, panelW - 28, 18, reasonField.isFocused());
        if (!errorMsg.isEmpty()) g.drawCenteredString(font, errorMsg, width / 2, panelY + 150, UiStyle.TEXT_RED);
        super.render(g, mouseX, mouseY, partialTick);
    }
    @Override public boolean isPauseScreen() { return false; }
}