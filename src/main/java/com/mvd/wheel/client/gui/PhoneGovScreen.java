package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.BindGovCardPacket;
import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.PayFinePacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;

public class PhoneGovScreen extends PhoneBaseScreen {
    public PhoneGovScreen() { super("Гос Услуги"); }

    @Override
    protected void buildWidgets() {
        if (data == null) return;
        boolean bound = data.getBoolean("GovCardBound");
        if (!bound) {
            addRenderableWidget(new PhoneButton(bx + bw / 2 - 70, by + 84, 140, 20,
                    Component.literal("Привязать карту"), b -> {
                ModNetwork.CHANNEL.sendToServer(new BindGovCardPacket());
                ClientSoundHelper.playStamp();
            }));
            return;
        }
        ListTag fines = data.getList("Fines", 10);
        int startY = by + 86;
        int shown = 0;
        for (int i = 0; i < fines.size() && shown < 4; i++) {
            CompoundTag f = fines.getCompound(i);
            if (f.getBoolean("Paid")) continue;
            final int idx = i;
            addRenderableWidget(new PhoneButton(bx + bw - 66, startY + shown * 20, 56, 16,
                    Component.literal("Оплатить"), b -> {
                ModNetwork.CHANNEL.sendToServer(new PayFinePacket(idx));
                ClientSoundHelper.playStamp();
            }));
            shown++;
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        drawFrame(g, "Гос Услуги — Штрафы");
        if (data == null) { super.render(g, mouseX, mouseY, partialTick); return; }
        int y = by + 26;
        String card = data.getString("CardNumber");
        boolean bound = data.getBoolean("GovCardBound");
        PhoneStyle.drawCard(g, bx + 8, y, bw - 16, 44);
        if (card == null || card.isEmpty()) {
            g.drawString(font, "Нет карты", bx + 14, y + 8, PhoneStyle.TEXT_GRAY);
            g.drawString(font, "Создайте в БульбаБанке", bx + 14, y + 22, PhoneStyle.TEXT_DIM);
        } else {
            g.drawString(font, font.plainSubstrByWidth("Карта: " + card, bw - 24), bx + 14, y + 8, PhoneStyle.TEXT_WHITE);
            g.drawString(font, "Баланс: " + data.getInt("CardBalance") + "р", bx + 14, y + 22, PhoneStyle.LIME);
            g.drawString(font, bound ? "Статус: привязана" : "Статус: не привязана", bx + 14, y + 32,
                    bound ? PhoneStyle.TEXT_GREEN : PhoneStyle.TEXT_YELLOW);
        }
        if (bound) {
            ListTag fines = data.getList("Fines", 10);
            int lineY = by + 86;
            int shown = 0;
            for (int i = 0; i < fines.size() && shown < 4; i++) {
                CompoundTag f = fines.getCompound(i);
                if (f.getBoolean("Paid")) continue;
                String label = font.plainSubstrByWidth(f.getString("Article") + " | " + f.getString("Amount") + "р", bw - 86);
                g.drawString(font, label, bx + 10, lineY + 3, PhoneStyle.TEXT_WHITE);
                lineY += 20;
                shown++;
            }
            if (shown == 0) g.drawString(font, "Неоплаченных штрафов нет", bx + 10, by + 86, PhoneStyle.TEXT_GREEN);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }
}