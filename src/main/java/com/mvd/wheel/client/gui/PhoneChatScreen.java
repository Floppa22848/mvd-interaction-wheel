package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientDocCache;
import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.RequestMessagesPacket;
import com.mvd.wheel.network.SendMessagePacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;

public class PhoneChatScreen extends PhoneBaseScreen {
    private final String otherNumber;
    private final String otherName;
    private ListTag allMessages = new ListTag();
    private EditBox msgField;
    private PhoneButton sendBtn;

    public PhoneChatScreen(String otherNumber, String otherName) {
        super("Чат");
        this.otherNumber = otherNumber == null ? "" : otherNumber;
        this.otherName = otherName == null ? otherNumber : otherName;
    }

    @Override
    protected void buildWidgets() {
        msgField = new EditBox(font, bx + 10, by + bh - 70 + 2, bw - 20, 12, Component.literal("Сообщение"));
        msgField.setMaxLength(120);
        msgField.setBordered(false);
        msgField.setTextColor(0xFFF7FEE7);
        addRenderableWidget(msgField);
        sendBtn = new PhoneButton(bx + bw / 2 - 50, by + bh - 46, 100, 18,
                Component.literal("Отправить"), b -> {
            String text = msgField.getValue().trim();
            if (text.isEmpty()) return;
            ModNetwork.CHANNEL.sendToServer(new SendMessagePacket(otherNumber, text));
            ClientSoundHelper.playPageTurn();
            msgField.setValue("");
        });
        addRenderableWidget(sendBtn);
        ModNetwork.CHANNEL.sendToServer(new RequestMessagesPacket());
    }

    @Override
    public void onPhoneData(CompoundTag d) { this.data = d; }

    public void onMessages(ListTag list) {
        this.allMessages = list == null ? new ListTag() : list;
    }

    private String myNumber() {
        if (data != null) {
            String n = data.getString("PhoneNumber");
            if (n != null && !n.isEmpty()) return n;
        }
        if (minecraft != null && minecraft.player != null) {
            CompoundTag c = ClientDocCache.get(minecraft.player.getUUID());
            if (c != null) return c.getString("PhoneNumber");
        }
        return "";
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        drawFrame(g, "Чат: " + otherName);
        String me = myNumber();
        int y = by + 32;
        int maxShow = Math.min(8, allMessages.size());
        int start = Math.max(0, allMessages.size() - maxShow);
        for (int i = start; i < allMessages.size(); i++) {
            CompoundTag t = allMessages.getCompound(i);
            String from = t.getString("From");
            String to = t.getString("To");
            if (!(from.equals(otherNumber) && to.equals(me)) && !(from.equals(me) && to.equals(otherNumber))) continue;
            boolean mine = from.equals(me);
            String text = (mine ? "Вы: " : otherName + ": ") + t.getString("Text");
            text = font.plainSubstrByWidth(text, bw - 20);
            g.drawString(font, text, bx + 10, y, mine ? PhoneStyle.LIME : PhoneStyle.TEXT_WHITE);
            y += 12;
        }
        PhoneStyle.drawField(g, bx + 8, by + bh - 70, bw - 16, 16, msgField != null && msgField.isFocused());
        super.render(g, mouseX, mouseY, partialTick);
    }
}