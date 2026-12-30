package com.mvd.wheel.client.gui;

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

public class PhoneMaxScreen extends PhoneBaseScreen {
    private EditBox toField, msgField;
    private ListTag messages = new ListTag();

    public PhoneMaxScreen() { super("Max"); }

    @Override
    protected void buildWidgets() {
        ModNetwork.CHANNEL.sendToServer(new RequestMessagesPacket());
        toField = new EditBox(font, bx + 6, by + 28, bw - 12, 12, Component.literal("Номер"));
        toField.setMaxLength(8);
        toField.setBordered(false);
        addRenderableWidget(toField);
        msgField = new EditBox(font, bx + 6, by + 48, bw - 50, 12, Component.literal("Сообщение"));
        msgField.setMaxLength(120);
        msgField.setBordered(false);
        addRenderableWidget(msgField);
        addRenderableWidget(new StyledButton(bx + bw - 44, by + 46, 36, 16,
                Component.literal(">"), b -> {
            ModNetwork.CHANNEL.sendToServer(new SendMessagePacket(toField.getValue().trim(), msgField.getValue().trim()));
            ClientSoundHelper.playPageTurn();
            msgField.setValue("");
        }));
    }

    public void onMessages(ListTag list) {
        this.messages = list == null ? new ListTag() : list;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        drawFrame(g, "Max");
        g.drawString(font, "Кому:", bx + 6, by + 22, PhoneStyle.TEXT_GRAY);
        PhoneStyle.drawField(g, bx + 4, by + 28, bw - 8, 16, toField != null && toField.isFocused());
        g.drawString(font, "Текст:", bx + 6, by + 42, PhoneStyle.TEXT_GRAY);
        PhoneStyle.drawField(g, bx + 4, by + 48, bw - 8, 16, msgField != null && msgField.isFocused());

        int y = by + 70;
        int max = Math.min(8, messages.size());
        for (int i = messages.size() - 1, shown = 0; i >= 0 && shown < max; i--, shown++) {
            CompoundTag t = messages.getCompound(i);
            String s = t.getString("From") + " -> " + t.getString("To") + ": " + t.getString("Text");
            s = font.plainSubstrByWidth(s, bw - 16);
            g.drawString(font, s, bx + 6, y, PhoneStyle.TEXT_WHITE);
            y += 11;
        }
        super.render(g, mouseX, mouseY, partialTick);
    }
}