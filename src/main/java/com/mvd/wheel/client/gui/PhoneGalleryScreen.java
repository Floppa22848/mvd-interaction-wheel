package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.CameraHelper;
import com.mvd.wheel.client.ClientSoundHelper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class PhoneGalleryScreen extends PhoneBaseScreen {
    private final List<File> photos = new ArrayList<>();

    public PhoneGalleryScreen() { super("Галерея"); }

    @Override
    protected void buildWidgets() {
        photos.clear();
        File dir = CameraHelper.getPhotoDir();
        if (dir.exists() && dir.isDirectory()) {
            File[] files = dir.listFiles((d, name) -> name.endsWith(".png"));
            if (files != null) for (File f : files) photos.add(f);
        }
        int maxShow = Math.min(5, photos.size());
        for (int i = 0; i < maxShow; i++) {
            final File f = photos.get(i);
            String name = font.plainSubstrByWidth(f.getName(), bw - 30);
            addRenderableWidget(new StyledButton(bx + 10, by + 40 + i * 24, bw - 20, 20,
                    Component.literal(name), b -> {
                ClientSoundHelper.playPageTurn();
                minecraft.setScreen(new PhonePhotoViewScreen(f));
            }));
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        drawFrame(g, "Галерея");
        if (photos.isEmpty()) {
            g.drawCenteredString(font, "Фото пока нет", bx + bw / 2, by + 80, PhoneStyle.TEXT_GRAY);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }
}