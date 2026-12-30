package com.mvd.wheel.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;

public class PhoneButton extends Button {
    private final int accent;

    public PhoneButton(int x, int y, int w, int h, Component text, OnPress onPress) {
        this(x, y, w, h, text, onPress, PhoneStyle.LIME);
    }

    public PhoneButton(int x, int y, int w, int h, Component text, OnPress onPress, int accent) {
        super(x, y, w, h, text, onPress, DEFAULT_NARRATION);
        this.accent = accent;
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        boolean hover = isHoveredOrFocused();
        int bg = active ? (hover ? 0xCC1A3A1A : 0xCC0F2512) : 0xCC1A1A1A;
        int border = active ? (hover ? 0xFFFFFFFF : accent) : 0xFF444444;
        g.fill(getX() + 1, getY() + 1, getX() + width + 1, getY() + height + 1, 0x40000000);
        g.fill(getX(), getY(), getX() + width, getY() + height, bg);
        PhoneStyle.drawBorder(g, getX(), getY(), width, height, border);
        if (hover && active) g.fill(getX() + 1, getY() + 1, getX() + width - 1, getY() + 2, accent);
        g.drawCenteredString(Minecraft.getInstance().font, getMessage(),
                getX() + width / 2, getY() + (height - 8) / 2,
                active ? PhoneStyle.TEXT_WHITE : 0xFF888888);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput out) {
        out.add(NarratedElementType.TITLE, this.getMessage());
    }

    @Override
    public void playDownSound(SoundManager soundManager) {}
}