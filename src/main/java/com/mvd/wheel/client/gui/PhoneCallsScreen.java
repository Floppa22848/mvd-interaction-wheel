package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientSoundHelper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

public class PhoneCallsScreen extends PhoneBaseScreen {
    private EditBox numberField;
    private String status = "";

    public PhoneCallsScreen() { super("Звонки"); }

    @Override
    protected void buildWidgets() {
        numberField = new EditBox(font, bx + 6, by + 40, bw - 12, 12, Component.literal("Номер"));
        numberField.setMaxLength(8);
        numberField.setBordered(false);
        addRenderableWidget(numberField);
        addRenderableWidget(new StyledButton(bx + bw / 2 - 60, by + 64, 120, 20,
                Component.literal("Позвонить"), b -> {
            boolean hasSvc = net.minecraftforge.fml.ModList.get().isLoaded("voicechat");
            status = hasSvc ? "Вызов через Simple Voice Chat: " + numberField.getValue() : "SVC не установлен";
            ClientSoundHelper.playTabletBeep();
        }));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        drawFrame(g, "Звонки");
        g.drawString(font, "Номер:", bx + 6, by + 32, PhoneStyle.TEXT_GRAY);
        PhoneStyle.drawField(g, bx + 4, by + 40, bw - 8, 16, numberField != null && numberField.isFocused());
        if (!status.isEmpty()) {
            g.drawCenteredString(font, font.plainSubstrByWidth(status, bw - 8), bx + bw / 2, by + 96, PhoneStyle.TEXT_YELLOW);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }
}