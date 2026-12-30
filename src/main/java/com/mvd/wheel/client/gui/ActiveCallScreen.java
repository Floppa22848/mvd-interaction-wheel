package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.CallEndPacket;
import com.mvd.wheel.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ActiveCallScreen extends Screen {
    private final String otherName;
    private final boolean incoming;

    public ActiveCallScreen(String otherName, boolean incoming) {
        super(Component.literal("Звонок"));
        this.otherName = otherName == null ? "" : otherName;
        this.incoming = incoming;
    }

    @Override
    protected void init() {
        int cx = width / 2, cy = height / 2;
        addRenderableWidget(new PhoneButton(cx - 80, cy + 40, 160, 24,
                Component.literal("Сбросить"), b -> {
            ModNetwork.CHANNEL.sendToServer(new CallEndPacket());
            ClientSoundHelper.playError();
            onClose();
        }, PhoneStyle.TEXT_RED));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int w = Math.min(300, width - 20);
        int h = 160;
        int x = (width - w) / 2;
        int y = (height - h) / 2;
        PhoneStyle.drawPanel(g, x, y, w, h);
        g.drawCenteredString(font, incoming ? "Входящий звонок" : "Исходящий звонок", width / 2, y + 28, PhoneStyle.LIME);
        g.drawCenteredString(font, otherName, width / 2, y + 56, PhoneStyle.TEXT_WHITE);
        g.drawCenteredString(font, "Разговор...", width / 2, y + 76, PhoneStyle.TEXT_GRAY);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}