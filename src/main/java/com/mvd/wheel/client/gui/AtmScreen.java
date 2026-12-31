package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientDocCache;
import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.AtmActionPacket;
import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.RequestWheelDataPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

public class AtmScreen extends Screen {
    private int panelX, panelY, panelW, panelH;
    private CompoundTag data;
    private boolean requested = false;

    public AtmScreen() {
        super(Component.literal("Банкомат"));
    }

    @Override
    protected void init() {
        panelW = Math.min(360, width - 16);
        panelH = height - 16;
        panelX = (width - panelW) / 2;
        panelY = 8;

        if (!requested && minecraft != null && minecraft.player != null) {
            requested = true;
            ModNetwork.CHANNEL.sendToServer(new RequestWheelDataPacket(minecraft.player.getUUID()));
            data = ClientDocCache.get(minecraft.player.getUUID());
        }

        int cx = width / 2;
        int bw = Math.min(240, panelW - 40);
        int bx = cx - bw / 2;
        int y = panelY + 78;
        int step = 26;

        addRenderableWidget(new StyledButton(bx, y, bw, 22,
                Component.literal("Внести наличные"), b -> {
            ModNetwork.CHANNEL.sendToServer(new AtmActionPacket(0, 0));
            ClientSoundHelper.playStamp();
        }));

        addRenderableWidget(new StyledButton(bx, y + step, bw, 22,
                Component.literal("Снять 50 ₽"), b -> {
            ModNetwork.CHANNEL.sendToServer(new AtmActionPacket(1, 50));
            ClientSoundHelper.playWheelSelect();
        }));
        addRenderableWidget(new StyledButton(bx, y + step * 2, bw, 22,
                Component.literal("Снять 100 ₽"), b -> {
            ModNetwork.CHANNEL.sendToServer(new AtmActionPacket(1, 100));
            ClientSoundHelper.playWheelSelect();
        }));
        addRenderableWidget(new StyledButton(bx, y + step * 3, bw, 22,
                Component.literal("Снять 500 ₽"), b -> {
            ModNetwork.CHANNEL.sendToServer(new AtmActionPacket(1, 500));
            ClientSoundHelper.playWheelSelect();
        }));
        addRenderableWidget(new StyledButton(bx, y + step * 4, bw, 22,
                Component.literal("Снять 1000 ₽"), b -> {
            ModNetwork.CHANNEL.sendToServer(new AtmActionPacket(1, 1000));
            ClientSoundHelper.playWheelSelect();
        }));
        addRenderableWidget(new StyledButton(bx, y + step * 5, bw, 22,
                Component.literal("Снять 5000 ₽"), b -> {
            ModNetwork.CHANNEL.sendToServer(new AtmActionPacket(1, 5000));
            ClientSoundHelper.playWheelSelect();
        }));

        addRenderableWidget(new StyledButton(bx, y + step * 6, bw, 22,
                Component.literal("Получить SIM-карту"), b -> {
            ModNetwork.CHANNEL.sendToServer(new AtmActionPacket(2, 0));
            ClientSoundHelper.playTabletBeep();
        }));

        addRenderableWidget(new StyledButton(cx - 60, panelY + panelH - 28, 120, 20,
                Component.literal("Закрыть"), b -> onClose()));
    }

    public void onData(CompoundTag d) {
        this.data = d;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        UiStyle.drawPanel(g, panelX, panelY, panelW, panelH);
        g.drawCenteredString(font, "БАНКОМАТ", width / 2, panelY + 8, UiStyle.CYAN);

        int y = panelY + 32;
        if (data == null) {
            g.drawString(font, "Загрузка данных...", panelX + 14, y, UiStyle.TEXT_GRAY);
        } else {
            String card = data.getString("CardNumber");
            int bal = data.getInt("CardBalance");
            String sim = data.getString("PhoneNumber");
            g.drawString(font, "Карта: " + (card.isEmpty() ? "не создана" : card), panelX + 14, y, UiStyle.TEXT_WHITE);
            g.drawString(font, "Баланс: " + bal + " ₽", panelX + 14, y + 14, UiStyle.TEXT_GREEN);
            g.drawString(font, "SIM: " + (sim.isEmpty() ? "нет" : sim), panelX + 14, y + 28,
                    sim.isEmpty() ? UiStyle.TEXT_GRAY : UiStyle.TEXT_GREEN);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}