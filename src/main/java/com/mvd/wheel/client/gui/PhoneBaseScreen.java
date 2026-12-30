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

    protected PhoneBaseScreen(String title) { super(Component.literal(title)); }

    @Override
    protected void init() {
        bw = Math.min(240, width - 12);
        bh = Math.min(400, height - 10);
        bx = (width - bw) / 2;
        by = (height - bh) / 2;

        if (minecraft != null && minecraft.player != null) {
            ModNetwork.CHANNEL.sendToServer(new RequestWheelDataPacket(minecraft.player.getUUID()));
            data = ClientDocCache.get(minecraft.player.getUUID());
        }
        buildWidgets();
        addRenderableWidget(new PhoneButton(bx + bw / 2 - 50, by + bh - 24, 100, 18,
                Component.literal("Назад"), b -> {
            ClientSoundHelper.playWheelSelect();
            Minecraft.getInstance().setScreen(new PhoneScreen());
        }));
    }

    protected abstract void buildWidgets();

    public void onPhoneData(CompoundTag d) { this.data = d; }

    protected void drawFrame(GuiGraphics g, String title) {
        renderBackground(g);
        PhoneStyle.drawPanel(g, bx, by, bw, bh);
        String t = font.plainSubstrByWidth(title, bw - 12);
        g.drawCenteredString(font, t, bx + bw / 2, by + 7, PhoneStyle.LIME);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}