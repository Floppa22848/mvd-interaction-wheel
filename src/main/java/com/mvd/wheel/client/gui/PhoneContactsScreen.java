package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.PhoneDirectoryRequestPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class PhoneContactsScreen extends PhoneBaseScreen {
    private final boolean forCall;
    private ListTag directory = new ListTag();
    private final List<PhoneButton> contactButtons = new ArrayList<>();

    public PhoneContactsScreen(boolean forCall) {
        super(forCall ? "Звонки — Контакты" : "Max — Контакты");
        this.forCall = forCall;
    }

    @Override
    protected void buildWidgets() {
        ModNetwork.CHANNEL.sendToServer(new PhoneDirectoryRequestPacket());
        updateContactButtons();
    }

    public void onDirectory(ListTag list) {
        this.directory = list == null ? new ListTag() : list;
        updateContactButtons();
    }

    private void updateContactButtons() {
        for (PhoneButton b : contactButtons) removeWidget(b);
        contactButtons.clear();
        int shown = 0;
        for (int i = 0; i < directory.size() && shown < 7; i++) {
            CompoundTag t = directory.getCompound(i);
            String name = t.getString("Name");
            String num = t.getString("Number");
            if (num == null || num.isEmpty()) continue;
            final String fNum = num;
            final String fName = name;
            String label = name + " (" + num + ")";
            label = font.plainSubstrByWidth(label, bw - 28);
            PhoneButton b = new PhoneButton(bx + 10, by + 54 + shown * 24, bw - 20, 20,
                    Component.literal(label), btn -> {
                ClientSoundHelper.playWheelSelect();
                if (forCall) {
                    Minecraft.getInstance().setScreen(new PhoneCallsScreen(fNum));
                } else {
                    Minecraft.getInstance().setScreen(new PhoneChatScreen(fNum, fName));
                }
            });
            contactButtons.add(b);
            addRenderableWidget(b);
            shown++;
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        drawFrame(g, forCall ? "Выберите контакт для звонка" : "Выберите контакт для чата");
        if (contactButtons.isEmpty()) {
            g.drawCenteredString(font, "Нет доступных контактов", bx + bw / 2, by + 90, PhoneStyle.TEXT_GRAY);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }
}