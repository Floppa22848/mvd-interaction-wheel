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
        bw = Math.min(220, width - 14);
        bh = Math.min(380, height - 12);
        bx = (width - bw) / 2;
        by = (height - bh) / 2;

        if (minecraft != null && minecraft.player != null) {
            ModNetwork.CHANNEL.sendToServer(new RequestWheelDataPacket(minecraft.player.getUUID()));
            data = ClientDocCache.get(minecraft.player.getUUID());
        }
        addRenderableWidget(new StyledButton(bx + bw / 2 - 60, by + bh - 26, 120, 18,
                Component.literal("Назад"), b -> {
            ClientSoundHelper.playWheelSelect();
            Minecraft.getInstance().setScreen(new PhoneScreen());
        }));
        buildWidgets();
    }

    protected abstract void buildWidgets();

    public void onPhoneData(CompoundTag d) {
        this.data = d;
        rebuildWidgets();
    }

    protected void drawFrame(GuiGraphics g, String title) {
        renderBackground(g);
        g.fill(bx, by, bx + bw, by + bh, 0xFF0A140A);
        PhoneStyle.drawBorder(g, bx, by, bw, bh, PhoneStyle.LIME_DIM);
        g.fill(bx, by, bx + bw, by + 20, PhoneStyle.BG_HEADER);
        g.hLine(bx, bx + bw - 1, by + 20, PhoneStyle.LIME);
        String t = font.plainSubstrByWidth(title, bw - 8);
        g.drawCenteredString(font, t, bx + bw / 2, by + 6, PhoneStyle.LIME);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}