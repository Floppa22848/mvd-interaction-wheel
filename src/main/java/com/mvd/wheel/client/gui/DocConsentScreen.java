package com.mvd.wheel.client.gui;

import com.mvd.wheel.network.DocConsentResponsePacket;
import com.mvd.wheel.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.UUID;

public class DocConsentScreen extends Screen {
    private final String requesterName;
    private final UUID requesterUuid;
    private final int docType;
    private boolean responded = false;

    public DocConsentScreen(String requesterName, UUID requesterUuid, int docType) {
        super(Component.literal("Запрос на показ документа"));
        this.requesterName = requesterName;
        this.requesterUuid = requesterUuid;
        this.docType = docType;
    }

    private static String docTitle(int type) {
        return switch (type) {
            case 0 -> "Паспорт РФ";
            case 1 -> "Водительское удостоверение";
            case 2 -> "Лицензия на оружие";
            case 3 -> "Удостоверение Гос. Служащего";
            default -> "Документ";
        };
    }

    @Override
    protected void init() {
        int cx = width / 2, cy = height / 2;
        addRenderableWidget(new StyledButton(cx - 110, cy + 34, 100, 22,
                Component.literal("Да"), b -> respond(true)));
        addRenderableWidget(new StyledButton(cx + 10, cy + 34, 100, 22,
                Component.literal("Нет"), b -> respond(false), true));
    }

    private void respond(boolean allow) {
        if (responded) return;
        responded = true;
        ModNetwork.CHANNEL.sendToServer(new DocConsentResponsePacket(requesterUuid, docType, allow));
        onClose();
    }

    @Override
    public void onClose() {
        if (!responded) {
            responded = true;
            ModNetwork.CHANNEL.sendToServer(new DocConsentResponsePacket(requesterUuid, docType, false));
        }
        super.onClose();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int panelW = Math.min(380, width - 20);
        int panelH = 190;
        int panelX = (width - panelW) / 2;
        int panelY = (height - panelH) / 2;
        UiStyle.drawPanel(g, panelX, panelY, panelW, panelH);

        g.drawCenteredString(font, "Запрос на показ документа", width / 2, panelY + 8, UiStyle.CYAN);
        g.drawCenteredString(font, "Игрок " + requesterName + " просит показать:", width / 2, panelY + 52, UiStyle.TEXT_WHITE);
        g.drawCenteredString(font, "«" + docTitle(docType) + "»", width / 2, panelY + 72, UiStyle.TEXT_YELLOW);
        g.drawCenteredString(font, "Разрешить?", width / 2, panelY + 96, UiStyle.TEXT_GRAY);

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}