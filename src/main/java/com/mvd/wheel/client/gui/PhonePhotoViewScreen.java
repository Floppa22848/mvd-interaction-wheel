package com.mvd.wheel.client.gui;

import com.mojang.blaze3d.platform.NativeImage;
import com.mvd.wheel.client.ClientSoundHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.io.File;
import java.io.FileInputStream;

public class PhonePhotoViewScreen extends Screen {
    private final File file;
    private ResourceLocation textureId;

    public PhonePhotoViewScreen(File file) {
        super(Component.literal(file.getName()));
        this.file = file;
    }

    @Override
    protected void init() {
        try (FileInputStream in = new FileInputStream(file)) {
            NativeImage img = NativeImage.read(in);
            int id = (int) (System.nanoTime() & 0x7FFFFFFF);
            textureId = new ResourceLocation("mvdwheel", "photo_" + id);
            Minecraft.getInstance().getTextureManager().register(textureId, new DynamicTexture(img));
        } catch (Exception e) {
            e.printStackTrace();
        }
        addRenderableWidget(new StyledButton(width / 2 - 60, height - 40, 120, 20,
                Component.literal("Назад"), b -> {
            ClientSoundHelper.playWheelSelect();
            Minecraft.getInstance().setScreen(new PhoneGalleryScreen());
        }));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        if (textureId != null) {
            int w = Math.min(width - 40, 320);
            int h = Math.min(height - 80, 240);
            int x = (width - w) / 2;
            int y = (height - h) / 2 - 20;
            g.blit(textureId, x, y, 0, 0, w, h, w, h);
            PhoneStyle.drawBorder(g, x, y, w, h, PhoneStyle.LIME);
        } else {
            g.drawCenteredString(font, "Не удалось загрузить фото", width / 2, height / 2, PhoneStyle.TEXT_RED);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}