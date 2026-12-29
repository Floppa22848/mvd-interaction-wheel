package com.mvd.wheel.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;

public class StyledButton extends Button {
    private final boolean danger;

    public StyledButton(int x, int y, int w, int h, Component text, OnPress onPress) {
        this(x, y, w, h, text, onPress, false);
    }

    public StyledButton(int x, int y, int w, int h, Component text, OnPress onPress, boolean danger) {
        super(x, y, w, h, text, onPress, DEFAULT_NARRATION);
        this.danger = danger;
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        boolean hover = isHoveredOrFocused();
        int bg;
        int border;
        if (!active) {
            bg = 0xCC1A1A1A;
            border = 0xFF444444;
        } else if (hover) {
            bg = 0xCC1A3A5C;
            border = danger ? 0xFFFF5555 : UiStyle.CYAN;
        } else {
            bg = 0xCC0E2238;
            border = danger ? 0xFFCC3333 : UiStyle.CYAN_DIM;
        }
        g.fill(getX(), getY(), getX() + width, getY() + height, bg);
        UiStyle.drawBorder(g, getX(), getY(), width, height, border);
        if (hover && active) {
            g.fill(getX() + 1, getY() + 1, getX() + width - 1, getY() + 2, UiStyle.CYAN_GLOW);
        }
        g.drawCenteredString(Minecraft.getInstance().font, getMessage(),
                getX() + width / 2, getY() + (height - 8) / 2,
                active ? UiStyle.TEXT_WHITE : 0xFF888888);
    }

    @Override
    public void playDownSound(SoundManager soundManager) {
        // sounds are handled by onPress callbacks
    }
}