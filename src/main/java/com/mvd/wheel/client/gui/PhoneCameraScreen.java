package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.CameraHelper;
import com.mvd.wheel.client.ClientSoundHelper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public class PhoneCameraScreen extends PhoneBaseScreen {
    public PhoneCameraScreen() { super("Камера"); }

    @Override
    protected void buildWidgets() {
        addRenderableWidget(new PhoneButton(bx + bw / 2 - 60, by + 100, 120, 22,
                Component.literal("Сделать фото"), b -> {
            ClientSoundHelper.playPageTurn();
            CameraHelper.requestPhoto(new PhoneCameraScreen());
        }));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        drawFrame(g, "Камера");
        PhoneStyle.drawCard(g, bx + 8, by + 28, bw - 16, 52);
        g.drawString(font, "Фото сохраняются в", bx + 14, by + 36, PhoneStyle.TEXT_GRAY);
        g.drawString(font, "screenshots/", bx + 14, by + 48, PhoneStyle.TEXT_DIM);
        String last = CameraHelper.getLastPhotoName();
        if (last != null && !last.isEmpty()) {
            g.drawString(font, font.plainSubstrByWidth("Последнее: " + last, bw - 24), bx + 14, by + 64, PhoneStyle.TEXT_GREEN);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }
}