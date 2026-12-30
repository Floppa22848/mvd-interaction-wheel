package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientDocCache;
import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.RequestWheelDataPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

public abstract class PhoneBaseScreen extends Screen {
    protected int bw, bh, bx, by;
    protected CompoundTag data;
    private boolean requestedData = false;

    protected PhoneBaseScreen(String title) { super(Component.literal(title)); }

    @Override
    protected void init() {
        bw = Math.min(230, width - 12);
        bh = Math.min(390, height - 8);
        bx = (width - bw) / 2;
        by = (height - bh) / 2;

        if (minecraft != null && minecraft.player != null) {
            if (!requestedData) {
                requestedData = true;
                ModNetwork.CHANNEL.sendToServer(new RequestWheelDataPacket(minecraft.player.getUUID()));
            }
            CompoundTag cached = ClientDocCache.get(minecraft.player.getUUID());
            if (cached != null) data = cached;
        }
        buildWidgets();
        addRenderableWidget(new PhoneButton(bx + bw / 2 - 50, by + bh - 22, 100, 18,
                Component.literal("Назад"), b -> {
            ClientSoundHelper.playWheelSelect();
            Minecraft.getInstance().setScreen(new PhoneScreen());
        }));
    }

    protected abstract void buildWidgets();

    public void onPhoneData(CompoundTag d) {
        this.data = d;
        if (minecraft != null) {
            rebuildWidgets();
        }
    }

    protected void drawFrame(GuiGraphics g, String title) {
        renderBackground(g);
        PhoneStyle.drawPanel(g, bx, by, bw, bh);
        String t = font.plainSubstrByWidth(title, bw - 12);
        g.drawCenteredString(font, t, bx + bw / 2, by + 7, PhoneStyle.LIME);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}