package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.CreateCardPacket;
import com.mvd.wheel.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;

public class PhoneBankScreen extends PhoneBaseScreen {
    private int page = 0;

    public PhoneBankScreen() { super("БульбаБанк"); }

    @Override
    protected void buildWidgets() {
        if (data == null || data.getString("CardNumber").isEmpty()) {
            addRenderableWidget(new StyledButton(bx + bw / 2 - 70, by + 90, 140, 20,
                    Component.literal("Создать карту"), b -> {
                ModNetwork.CHANNEL.sendToServer(new CreateCardPacket());
                ClientSoundHelper.playStamp();
            }));
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        drawFrame(g, "БульбаБанк");
        if (data == null) return;
        int x = bx + 8, y = by + 28;
        String card = data.getString("CardNumber");
        int bal = data.getInt("CardBalance");
        if (card == null || card.isEmpty()) {
            g.drawString(font, "Карта не создана", x, y, PhoneStyle.TEXT_GRAY);
        } else {
            g.drawString(font, font.plainSubstrByWidth("Карта: " + card, bw - 16), x, y, PhoneStyle.TEXT_WHITE);
            g.drawString(font, "Баланс: " + bal + " р", x, y + 12, PhoneStyle.LIME);
        }
        g.drawString(font, "История:", x, y + 28, PhoneStyle.TEXT_GRAY);
        ListTag hist = data.getList("CardHistory", 10);
        int lineY = y + 40;
        int maxLines = Math.min(10, hist.size());
        for (int i = hist.size() - 1, shown = 0; i >= 0 && shown < maxLines; i--, shown++) {
            CompoundTag t = hist.getCompound(i);
            String s = (t.getBoolean("Incoming") ? "+" : "-") + t.getInt("Amount") + "р | " + t.getString("Desc");
            s = font.plainSubstrByWidth(s, bw - 16);
            g.drawString(font, s, x, lineY, t.getBoolean("Incoming") ? PhoneStyle.TEXT_GREEN : PhoneStyle.TEXT_RED);
            lineY += 10;
        }
        super.render(g, mouseX, mouseY, partialTick);
    }
}