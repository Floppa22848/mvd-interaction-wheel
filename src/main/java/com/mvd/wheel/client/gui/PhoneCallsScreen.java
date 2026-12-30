package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.CallRequestPacket;
import com.mvd.wheel.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

public class PhoneCallsScreen extends PhoneBaseScreen {
    private final String presetNumber;
    private EditBox numberField;
    private String status = "";

    public PhoneCallsScreen() { this(null); }
    public PhoneCallsScreen(String presetNumber) {
        super("Звонки");
        this.presetNumber = presetNumber;
    }

    @Override
    protected void buildWidgets() {
        numberField = new EditBox(font, bx + 10, by + 40 + 2, bw - 20, 12, Component.literal("Номер"));
        numberField.setMaxLength(8);
        numberField.setBordered(false);
        numberField.setTextColor(0xFFF7FEE7);
        if (presetNumber != null) numberField.setValue(presetNumber);
        addRenderableWidget(numberField);

        addRenderableWidget(new PhoneButton(bx + bw / 2 - 60, by + 68, 120, 20,
                Component.literal("Позвонить"), b -> {
            String num = numberField.getValue().trim();
            if (num.isEmpty()) { status = "Введите номер"; return; }
            ModNetwork.CHANNEL.sendToServer(new CallRequestPacket(num));
            status = "Вызов на " + num + "...";
            ClientSoundHelper.playTabletBeep();
        }));

        addRenderableWidget(new PhoneButton(bx + bw / 2 - 70, by + 94, 140, 20,
                Component.literal("Выбрать из списка"), b -> {
            ClientSoundHelper.playWheelSelect();
            minecraft.setScreen(new PhoneContactsScreen(true));
        }));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        drawFrame(g, "Звонки");
        g.drawString(font, "Номер:", bx + 10, by + 32, PhoneStyle.TEXT_GRAY);
        PhoneStyle.drawField(g, bx + 8, by + 40, bw - 16, 16, numberField != null && numberField.isFocused());
        if (!status.isEmpty()) {
            g.drawCenteredString(font, font.plainSubstrByWidth(status, bw - 12), bx + bw / 2, by + 122, PhoneStyle.TEXT_YELLOW);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }
}