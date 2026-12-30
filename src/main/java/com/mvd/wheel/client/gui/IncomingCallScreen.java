package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.CallResponsePacket;
import com.mvd.wheel.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.UUID;

public class IncomingCallScreen extends Screen {
    private final String fromName;
    private final String fromNumber;
    private final UUID fromUuid;
    private boolean responded = false;

    public IncomingCallScreen(String fromName, String fromNumber, UUID fromUuid) {
        super(Component.literal("Входящий звонок"));
        this.fromName = fromName == null ? "" : fromName;
        this.fromNumber = fromNumber == null ? "" : fromNumber;
        this.fromUuid = fromUuid;
    }

    @Override
    protected void init() {
        int cx = width / 2, cy = height / 2;
        addRenderableWidget(new PhoneButton(cx - 110, cy + 40, 100, 22,
                Component.literal("Принять"), b -> respond(true), PhoneStyle.TEXT_GREEN));
        addRenderableWidget(new PhoneButton(cx + 10, cy + 40, 100, 22,
                Component.literal("Отклонить"), b -> respond(false), PhoneStyle.TEXT_RED));
        ClientSoundHelper.playTabletBeep();
    }

    private void respond(boolean accepted) {
        if (responded) return;
        responded = true;
        ModNetwork.CHANNEL.sendToServer(new CallResponsePacket(fromUuid, accepted));
        onClose();
    }

    @Override
    public void onClose() {
        if (!responded) {
            responded = true;
            ModNetwork.CHANNEL.sendToServer(new CallResponsePacket(fromUuid, false));
        }
        super.onClose();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int w = Math.min(320, width - 20);
        int h = 180;
        int x = (width - w) / 2;
        int y = (height - h) / 2;
        PhoneStyle.drawPanel(g, x, y, w, h);
        g.drawCenteredString(font, "ВХОДЯЩИЙ ЗВОНОК", width / 2, y + 28, PhoneStyle.LIME);
        g.drawCenteredString(font, fromName, width / 2, y + 56, PhoneStyle.TEXT_WHITE);
        g.drawCenteredString(font, fromNumber, width / 2, y + 74, PhoneStyle.TEXT_GRAY);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}