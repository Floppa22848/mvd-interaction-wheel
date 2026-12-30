package com.mvd.wheel.client.gui;

import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.WantedListRequestPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;

public class PhoneMvdScreen extends PhoneBaseScreen {
    private ListTag wanted = new ListTag();

    public PhoneMvdScreen() { super("МВД"); }

    @Override
    protected void buildWidgets() {
        ModNetwork.CHANNEL.sendToServer(new WantedListRequestPacket());
    }

    public void onWanted(ListTag list) {
        this.wanted = list == null ? new ListTag() : list;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        drawFrame(g, "МВД — Розыск");
        int y = by + 30;
        if (wanted.isEmpty()) {
            g.drawString(font, "Список пуст", bx + 8, y, PhoneStyle.TEXT_GRAY);
        }
        int max = Math.min(8, wanted.size());
        for (int i = 0; i < max; i++) {
            CompoundTag t = wanted.getCompound(i);
            String s = t.getString("Name") + " — " + t.getString("Reason");
            s = font.plainSubstrByWidth(s, bw - 16);
            g.drawString(font, s, bx + 8, y, PhoneStyle.TEXT_WHITE);
            y += 11;
        }
        super.render(g, mouseX, mouseY, partialTick);
    }
}