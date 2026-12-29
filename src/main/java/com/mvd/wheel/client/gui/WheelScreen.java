package com.mvd.wheel.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mvd.wheel.client.ClientDocCache;
import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.RequestWheelDataPacket;
import com.mvd.wheel.utils.DocValidator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.joml.Matrix4f;

public class WheelScreen extends Screen {
    public final Player target;
    private int hoveredSector = -1;

    private static final double[][] SECTORS = {
            {-135, -45}, // 0 Паспорт
            {-45, 45},   // 1 Права
            {45, 135},   // 2 Оружие
            {135, 225}   // 3 Закрыть
    };
    private static final String[] LABELS = {"Паспорт", "Права", "Оружие", "Закрыть"};
    private static final int[] COLORS = {0xAA8B2222, 0xAA1C4F82, 0xAA344E41, 0xAA444444};

    public WheelScreen(Player target) {
        super(Component.literal("Колесо взаимодействий"));
        this.target = target;
    }

    @Override
    protected void init() {
        ModNetwork.CHANNEL.sendToServer(new RequestWheelDataPacket(target.getUUID()));
    }

    public void onDataReceived() {}

    private int getSector(double mouseX, double mouseY) {
        int cx = width / 2, cy = height / 2;
        double dx = mouseX - cx, dy = mouseY - cy;
        double dist = Math.sqrt(dx * dx + dy * dy);
        if (dist < 32 || dist > 105) return -1;
        double ang = Math.toDegrees(Math.atan2(dy, dx));
        if (ang < -135) ang += 360;
        for (int i = 0; i < SECTORS.length; i++) {
            if (ang >= SECTORS[i][0] && ang < SECTORS[i][1]) return i;
        }
        return -1;
    }

    private void drawSector(GuiGraphics g, double a0, double a1, int rIn, int rOut, int color) {
        int cx = width / 2, cy = height / 2;
        float r = ((color >> 16) & 0xFF) / 255f;
        float gr = ((color >> 8) & 0xFF) / 255f;
        float b = (color & 0xFF) / 255f;
        float al = ((color >> 24) & 0xFF) / 255f;
        Matrix4f m = g.pose().last().pose();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder buf = Tesselator.getInstance().getBuilder();
        buf.begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
        int steps = 24;
        for (int i = 0; i <= steps; i++) {
            double ang = Math.toRadians(a0 + (a1 - a0) * i / steps);
            float cos = (float) Math.cos(ang), sin = (float) Math.sin(ang);
            buf.vertex(m, cx + cos * rOut, cy + sin * rOut, 0).color(r, gr, b, al).endVertex();
            buf.vertex(m, cx + cos * rIn, cy + sin * rIn, 0).color(r, gr, b, al).endVertex();
        }
        Tesselator.getInstance().end();
        RenderSystem.disableBlend();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int cx = width / 2, cy = height / 2;
        int sec = getSector(mouseX, mouseY);
        if (sec != hoveredSector) {
            if (sec != -1) ClientSoundHelper.playWheelSelect();
            hoveredSector = sec;
        }

        drawSector(g, 0, 360, 0, 30, 0xCC101820);
        for (int i = 0; i < SECTORS.length; i++) {
            int col = COLORS[i];
            if (i == hoveredSector) col = (col & 0xFFFFFF) | 0xFF000000;
            drawSector(g, SECTORS[i][0], SECTORS[i][1], 34, 100, col);
        }

        g.drawCenteredString(font, target.getName(), cx, cy - 4, 0xFFFFFF);

        CompoundTag all = ClientDocCache.get(target.getUUID());
        for (int i = 0; i < LABELS.length; i++) {
            double mid = Math.toRadians((SECTORS[i][0] + SECTORS[i][1]) / 2.0);
            int lx = (int) (cx + Math.cos(mid) * 68);
            int ly = (int) (cy + Math.sin(mid) * 68);
            boolean expired = false;
            if (all != null && i == 1) expired = DocValidator.isExpired(all.getCompound("License").getString("ExpiryDate"));
            if (all != null && i == 2) expired = DocValidator.isExpired(all.getCompound("WeaponLicense").getString("ExpiryDate"));
            g.drawCenteredString(font, LABELS[i], lx, ly - 4, 0xFFFFFF);
            if (expired) {
                g.drawCenteredString(font, "ПРОСРОЧЕНО", lx, ly + 8, 0xFFFF4444);
            }
        }
        g.drawCenteredString(font, "Цель: " + target.getName().getString(), cx, 10, 0xAAAAAA);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int sec = getSector(mouseX, mouseY);
            CompoundTag all = ClientDocCache.get(target.getUUID());
            if (sec >= 0 && sec <= 2) {
                String tag = sec == 0 ? "Passport" : (sec == 1 ? "License" : "WeaponLicense");
                if (all != null && !all.getCompound(tag).isEmpty()) {
                    ClientSoundHelper.playPageTurn();
                    minecraft.setScreen(new DocumentScreen(target, sec));
                } else {
                    ClientSoundHelper.playError();
                }
                return true;
            } else if (sec == 3) {
                onClose();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}