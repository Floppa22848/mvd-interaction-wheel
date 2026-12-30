package com.mvd.wheel.client.gui;

import com.mvd.wheel.capability.ModCapabilities;
import com.mvd.wheel.client.ClientDocCache;
import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.RequestWheelDataPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class PhoneScreen extends Screen {
    private int bodyX, bodyY, bodyW, bodyH;
    private int scrX, scrY, scrW, scrH;
    private String phoneNumber = "";
    private String toast = "";
    private long toastUntil = 0;

    private static final String[] APP_NAMES = {
            "Гос Услуги", "БульбаБанк", "Камера", "Галерея",
            "Max", "Звонки", "Настройки", "МВД"
    };
    private static final int[] APP_COLORS = {
            0xFF1971C2, 0xFF2F9E44, 0xFF15AABF, 0xFF7048E8,
            0xFFE8590C, 0xFF37B24D, 0xFF495057, 0xFF1C7ED6
    };

    public PhoneScreen() {
        super(Component.literal("Смартфон"));
    }

    @Override
    protected void init() {
        bodyW = Math.min(230, width - 12);
        bodyH = Math.min(390, height - 10);
        bodyX = (width - bodyW) / 2;
        bodyY = (height - bodyH) / 2;
        scrX = bodyX + 10;
        scrY = bodyY + 26;
        scrW = bodyW - 20;
        scrH = bodyH - 52;

        if (minecraft != null && minecraft.player != null) {
            ModNetwork.CHANNEL.sendToServer(new RequestWheelDataPacket(minecraft.player.getUUID()));
            CompoundTag cached = ClientDocCache.get(minecraft.player.getUUID());
            if (cached != null) phoneNumber = cached.getString("PhoneNumber");
        }
    }

    public void onSelfData(CompoundTag data) {
        if (data != null) {
            phoneNumber = data.getString("PhoneNumber");
            if (minecraft != null && minecraft.player != null) {
                ClientDocCache.set(minecraft.player.getUUID(), data);
            }
        }
    }

    private String resolvePhoneNumber() {
        if (phoneNumber != null && !phoneNumber.trim().isEmpty()) return phoneNumber;
        if (minecraft != null && minecraft.player != null) {
            CompoundTag cached = ClientDocCache.get(minecraft.player.getUUID());
            if (cached != null) {
                String n = cached.getString("PhoneNumber");
                if (n != null && !n.trim().isEmpty()) {
                    phoneNumber = n;
                    return n;
                }
            }
        }
        return phoneNumber == null ? "" : phoneNumber;
    }

    private void showToast(String msg) {
        toast = msg;
        toastUntil = System.currentTimeMillis() + 2500;
        ClientSoundHelper.playError();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);

        // Phone body
        g.fill(bodyX, bodyY, bodyX + bodyW, bodyY + bodyH, 0xFF15171C);
        UiStyle.drawBorder(g, bodyX, bodyY, bodyW, bodyH, 0xFF343A46);
        // Top speaker + camera
        g.fill(bodyX + bodyW / 2 - 16, bodyY + 10, bodyX + bodyW / 2 + 16, bodyY + 13, 0xFF2B3038);
        g.fill(bodyX + bodyW / 2 + 26, bodyY + 9, bodyX + bodyW / 2 + 31, bodyY + 14, 0xFF0C2A45);

        // Screen wallpaper gradient
        g.fillGradient(scrX, scrY, scrX + scrW, scrY + scrH / 2, 0xFF3B5BDB, 0xFF74C0FC);
        g.fillGradient(scrX, scrY + scrH / 2, scrX + scrW, scrY + scrH, 0xFFFF922B, 0xFF1C3D5A);

        // Search bar
        int sbX = scrX + 6, sbY = scrY + 8, sbW = scrW - 12, sbH = 18;
        g.fill(sbX, sbY, sbX + sbW, sbY + sbH, 0xFFF8F9FA);
        UiStyle.drawBorder(g, sbX, sbY, sbW, sbH, 0xFFCED4DA);
        g.drawString(font, "Поиск...", sbX + 6, sbY + 5, 0xFF495057);
        // Magnifier
        g.fill(sbX + sbW - 14, sbY + 5, sbX + sbW - 10, sbY + 9, 0xFF495057);
        g.fill(sbX + sbW - 11, sbY + 9, sbX + sbW - 9, sbY + 12, 0xFF495057);

        // Clock + day
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        String day = switch (java.time.LocalDate.now().getDayOfWeek()) {
            case MONDAY -> "ПОНЕДЕЛЬНИК";
            case TUESDAY -> "ВТОРНИК";
            case WEDNESDAY -> "СРЕДА";
            case THURSDAY -> "ЧЕТВЕРГ";
            case FRIDAY -> "ПЯТНИЦА";
            case SATURDAY -> "СУББОТА";
            case SUNDAY -> "ВОСКРЕСЕНЬЕ";
        };
        g.pose().pushPose();
        g.pose().translate(0, 0, 2);
        g.drawCenteredString(font, time, scrX + scrW / 2, scrY + 34, 0xFFFFFFFF);
        g.drawCenteredString(font, day, scrX + scrW / 2, scrY + 48, 0xFFE0E0E0);
        g.pose().popPose();

        // App grid 4x2
        int cols = 4, rows = 2;
        int iconSize = 22;
        int cellW = (scrW - 12) / cols;
        int gridTop = scrY + 76;
        int rowGap = 46;

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int idx = r * cols + c;
                int ix = scrX + 6 + c * cellW + (cellW - iconSize) / 2;
                int iy = gridTop + r * rowGap;
                boolean hovered = mouseX >= ix && mouseX <= ix + iconSize
                        && mouseY >= iy && mouseY <= iy + iconSize;

                // Icon shadow + body
                g.fill(ix + 1, iy + 1, ix + iconSize + 1, iy + iconSize + 1, 0x66000000);
                int col = APP_COLORS[idx];
                g.fill(ix, iy, ix + iconSize, iy + iconSize, col);
                if (hovered) UiStyle.drawBorder(g, ix, iy, iconSize, iconSize, 0xFFFFFFFF);

                // Simple glyphs
                drawAppGlyph(g, idx, ix, iy, iconSize);

                // Label
                String name = APP_NAMES[idx];
                String shortName = font.plainSubstrByWidth(name, cellW + 4);
                g.drawCenteredString(font, shortName, scrX + 6 + c * cellW + cellW / 2,
                        iy + iconSize + 4, 0xFFFFFFFF);
            }
        }

        // Bottom nav bar (< O [])
        int navY = scrY + scrH - 18;
        g.fill(scrX, navY, scrX + scrW, scrY + scrH, 0x99000000);
        g.drawCenteredString(font, "<", scrX + scrW / 6, navY + 5, 0xFFFFFFFF);
        g.drawCenteredString(font, "O", scrX + scrW / 2, navY + 5, 0xFFFFFFFF);
        g.drawCenteredString(font, "[]", scrX + scrW - scrW / 6, navY + 5, 0xFFFFFFFF);

        // SIM lock overlay
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            g.fill(scrX, scrY + 62, scrX + scrW, scrY + scrH - 18, 0xCC050A10);
            g.drawCenteredString(font, "Нет SIM-карты", scrX + scrW / 2, scrY + scrH / 2 - 28, 0xFFFF5555);
            g.drawCenteredString(font, "Получите SIM-карту в банкомате", scrX + scrW / 2, scrY + scrH / 2 - 10, 0xFFCCCCCC);
            g.drawCenteredString(font, "Тест: /mvd sim 12345678", scrX + scrW / 2, scrY + scrH / 2 + 8, 0xFFAAAAAA);
        } else {
            g.drawString(font, "SIM: " + phoneNumber, scrX + 6, navY - 10, 0xFFCCCCCC);
        }

        // Toast
        if (System.currentTimeMillis() < toastUntil && !toast.isEmpty()) {
            g.drawCenteredString(font, toast, scrX + scrW / 2, scrY + scrH - 34, 0xFFFFCC00);
        }
    }

    private void drawAppGlyph(GuiGraphics g, int idx, int ix, int iy, int size) {
        int cx = ix + size / 2, cy = iy + size / 2;
        switch (idx) {
            case 0 -> { // ГосУслуги: белый лист
                g.fill(cx - 5, cy - 6, cx + 5, cy + 6, 0xFFFFFFFF);
                g.fill(cx - 3, cy - 3, cx + 3, cy - 2, 0xFF1971C2);
                g.fill(cx - 3, cy, cx + 3, cy + 1, 0xFF1971C2);
            }
            case 1 -> { // БульбаБанк: карта
                g.fill(cx - 7, cy - 4, cx + 7, cy + 4, 0xFFFFD43B);
                g.fill(cx - 7, cy - 1, cx + 7, cy + 1, 0xFF2F9E44);
            }
            case 2 -> { // Камера: объектив
                g.fill(cx - 6, cy - 4, cx + 6, cy + 5, 0xFF343A40);
                g.fill(cx - 3, cy - 2, cx + 3, cy + 3, 0xFF74C0FC);
                g.fill(cx - 1, cy, cx + 1, cy + 1, 0xFF1C7ED6);
            }
            case 3 -> { // Галерея: горы
                g.fill(cx - 6, cy - 4, cx + 6, cy + 5, 0xFFE5DBFF);
                g.fill(cx - 6, cy + 1, cx + 6, cy + 5, 0xFF5F3DC4);
                g.fill(cx - 2, cy - 3, cx + 2, cy + 1, 0xFFFFD43B);
            }
            case 4 -> { // Max: конверт/чат
                g.fill(cx - 6, cy - 4, cx + 6, cy + 4, 0xFFFFFFFF);
                g.fill(cx - 4, cy - 2, cx + 4, cy, 0xFFE8590C);
                g.fill(cx - 2, cy + 2, cx + 2, cy + 5, 0xFFFFFFFF);
            }
            case 5 -> { // Звонки: трубка
                g.fill(cx - 5, cy - 5, cx + 5, cy + 5, 0xFFD3F9D8);
                g.fill(cx - 3, cy - 3, cx - 1, cy + 3, 0xFF37B24D);
                g.fill(cx + 1, cy - 3, cx + 3, cy + 3, 0xFF37B24D);
            }
            case 6 -> { // Настройки: шестерёнка
                g.fill(cx - 5, cy - 5, cx + 5, cy + 5, 0xFFADB5BD);
                g.fill(cx - 2, cy - 2, cx + 2, cy + 2, 0xFF343A40);
            }
            case 7 -> { // МВД: щит/звезда
                g.fill(cx - 5, cy - 5, cx + 5, cy + 4, 0xFF1C7ED6);
                g.fill(cx - 1, cy - 3, cx + 1, cy + 2, 0xFFFFD43B);
            }
        }
    }

    private int appAt(double mx, double my) {
        int cols = 4, rows = 2;
        int iconSize = 22;
        int cellW = (scrW - 12) / cols;
        int gridTop = scrY + 76;
        int rowGap = 46;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int idx = r * cols + c;
                int ix = scrX + 6 + c * cellW + (cellW - iconSize) / 2;
                int iy = gridTop + r * rowGap;
                if (mx >= ix && mx <= ix + iconSize && my >= iy && my <= iy + iconSize) return idx;
            }
        }
        return -1;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int navY = scrY + scrH - 18;
            // Back nav
            if (mouseY >= navY && mouseY <= scrY + scrH && mouseX <= scrX + scrW / 3) {
                ClientSoundHelper.playWheelSelect();
                onClose();
                return true;
            }
            int app = appAt(mouseX, mouseY);
            if (app >= 0) {
                if (resolvePhoneNumber().trim().isEmpty()) { showToast("Нет SIM-карты! /mvd sim 12345678");
                    return true;
                }
                ClientSoundHelper.playPageTurn();
                minecraft.setScreen(new PhoneAppScreen(app, APP_NAMES[app]));
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}