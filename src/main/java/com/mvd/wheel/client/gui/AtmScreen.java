package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientDocCache;
import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.AtmActionPacket;
import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.RequestWheelDataPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

public class AtmScreen extends Screen {
    private int panelX, panelY, panelW, panelH;
    private CompoundTag data;
    private boolean requested = false;
    private EditBox amountField;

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
        int bw = Math.min(220, panelW - 40);
        int bx = cx - bw / 2;

        int y = panelY + 74;
        int step = 24;

        amountField = new EditBox(font, panelX + 16, y - 26, panelW - 32, 14, Component.literal("Сумма"));
        amountField.setMaxLength(7);
        amountField.setBordered(false);
        addRenderableWidget(amountField);

        addRenderableWidget(new StyledButton(bx, y, bw, 20,
                Component.literal("Внести всё"), b -> {
            ModNetwork.CHANNEL.sendToServer(new AtmActionPacket(0, 0));
            ClientSoundHelper.playStamp();
        }));

        addRenderableWidget(new StyledButton(bx, y + step, bw, 20,
                Component.literal("Обналичить всё"), b -> {
            ModNetwork.CHANNEL.sendToServer(new AtmActionPacket(3, 0));
            ClientSoundHelper.playWheelSelect();
        }));

        addRenderableWidget(new StyledButton(bx, y + step * 2 + 4, bw / 2 - 2, 20,
                Component.literal("Снять"), b -> {
            int amt = 0;
            try { amt = Integer.parseInt(amountField.getValue().trim()); } catch (Exception ignored) {}
            if (amt <= 0) { ClientSoundHelper.playError(); return; }
            ModNetwork.CHANNEL.sendToServer(new AtmActionPacket(1, amt));
            ClientSoundHelper.playWheelSelect();
            amountField.setValue("");
        }));

        addRenderableWidget(new StyledButton(bx + bw / 2 + 2, y + step * 2 + 4, bw / 2 - 2, 20,
                Component.literal("Получить SIM"), b -> {
            ModNetwork.CHANNEL.sendToServer(new AtmActionPacket(2, 0));
            ClientSoundHelper.playTabletBeep();
        }));

        addRenderableWidget(new StyledButton(cx - 60, panelY + panelH - 26, 120, 20,
                Component.literal("Закрыть"), b -> onClose()));
    }

    public void onData(CompoundTag d) {
        this.data = d;
        rebuildWidgets();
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
            g.drawString(font, font.plainSubstrByWidth("Карта: " + (card.isEmpty() ? "не создана" : card), panelW - 28), panelX + 14, y, UiStyle.TEXT_WHITE);
            g.drawString(font, "Баланс: " + bal + " ₽", panelX + 14, y + 14, UiStyle.TEXT_GREEN);
            g.drawString(font, "SIM: " + (sim.isEmpty() ? "нет" : sim), panelX + 14, y + 28,
                    sim.isEmpty() ? UiStyle.TEXT_GRAY : UiStyle.TEXT_GREEN);
        }
        int fieldY = panelY + 74 - 26;
        g.drawString(font, "Сумма для снятия:", panelX + 16, fieldY - 10, UiStyle.TEXT_GRAY);
        UiStyle.drawField(g, panelX + 14, fieldY, panelW - 28, 18, amountField != null && amountField.isFocused());
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}