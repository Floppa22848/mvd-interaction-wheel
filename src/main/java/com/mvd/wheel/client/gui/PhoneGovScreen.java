package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientSoundHelper;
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
        ListTag fines = data.getList("Fines", 10);
        int startY = by + 86;
        int shown = 0;
        for (int i = 0; i < fines.size() && shown < 4; i++) {
            CompoundTag f = fines.getCompound(i);
            if (f.getBoolean("Paid")) continue;
            final int idx = i;
            addRenderableWidget(new PhoneButton(bx + bw - 68, startY + shown * 22, 58, 18,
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
        if (data == null) return;
        int y = by + 28;
        String card = data.getString("CardNumber");
        PhoneStyle.drawCard(g, bx + 8, y, bw - 16, 46);
        if (card == null || card.isEmpty()) {
            g.drawString(font, "Привяжите карту в БульбаБанке", bx + 14, y + 14, PhoneStyle.TEXT_YELLOW);
        } else {
            g.drawString(font, font.plainSubstrByWidth("Карта: " + card, bw - 24), bx + 14, y + 8, PhoneStyle.TEXT_GRAY);
            g.drawString(font, "Баланс: " + data.getInt("CardBalance") + "р", bx + 14, y + 24, PhoneStyle.LIME);
        }
        ListTag fines = data.getList("Fines", 10);
        int lineY = by + 86;
        int shown = 0;
        for (int i = 0; i < fines.size() && shown < 4; i++) {
            CompoundTag f = fines.getCompound(i);
            if (f.getBoolean("Paid")) continue;
            String label = font.plainSubstrByWidth(f.getString("Article") + " | " + f.getString("Amount") + "р", bw - 88);
            g.drawString(font, label, bx + 10, lineY + 5, PhoneStyle.TEXT_WHITE);
            lineY += 22;
            shown++;
        }
        if (shown == 0) g.drawString(font, "Неоплаченных штрафов нет", bx + 10, lineY, PhoneStyle.TEXT_GREEN);
        super.render(g, mouseX, mouseY, partialTick);
    }
}