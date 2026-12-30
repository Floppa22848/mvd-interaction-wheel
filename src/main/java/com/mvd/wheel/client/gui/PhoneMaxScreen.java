package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientDocCache;
import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.RequestMessagesPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PhoneMaxScreen extends PhoneBaseScreen {
    private ListTag allMessages = new ListTag();
    private final List<PhoneButton> chatButtons = new ArrayList<>();

    public PhoneMaxScreen() { super("Max"); }

    @Override
    protected void buildWidgets() {
        addRenderableWidget(new PhoneButton(bx + 10, by + 28, bw - 20, 20,
                Component.literal("Выбрать игрока"), b -> {
            ClientSoundHelper.playWheelSelect();
            Minecraft.getInstance().setScreen(new PhoneContactsScreen(false));
        }));
        ModNetwork.CHANNEL.sendToServer(new RequestMessagesPacket());
        updateChatButtons();
    }

    public void onMessages(ListTag list) {
        this.allMessages = list == null ? new ListTag() : list;
        updateChatButtons();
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

    private void updateChatButtons() {
        for (PhoneButton b : chatButtons) removeWidget(b);
        chatButtons.clear();
        String me = myNumber();
        if (me.isEmpty()) return;

        Map<String, String> chats = new LinkedHashMap<>();
        for (int i = 0; i < allMessages.size(); i++) {
            CompoundTag t = allMessages.getCompound(i);
            String from = t.getString("From");
            String to = t.getString("To");
            String other = from.equals(me) ? to : from;
            if (other.isEmpty() || other.equals(me)) continue;
            String name = chats.getOrDefault(other, null);
            if (name == null) {
                if (from.equals(other)) name = t.getString("FromName");
                if (name == null || name.isEmpty()) name = other;
                chats.put(other, name);
            }
        }
        int i = 0;
        for (Map.Entry<String, String> e : chats.entrySet()) {
            if (i >= 6) break;
            final String num = e.getKey();
            final String name = e.getValue();
            String label = name + " (" + num + ")";
            label = font.plainSubstrByWidth(label, bw - 28);
            PhoneButton b = new PhoneButton(bx + 10, by + 56 + i * 24, bw - 20, 20,
                    Component.literal(label), btn -> {
                ClientSoundHelper.playPageTurn();
                Minecraft.getInstance().setScreen(new PhoneChatScreen(num, name));
            });
            chatButtons.add(b);
            addRenderableWidget(b);
            i++;
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        drawFrame(g, "Max — Чаты");
        if (chatButtons.isEmpty()) {
            g.drawCenteredString(font, "Чатов пока нет", bx + bw / 2, by + 90, PhoneStyle.TEXT_GRAY);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }
}