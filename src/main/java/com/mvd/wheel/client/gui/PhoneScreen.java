package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientDocCache;
import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.RequestWheelDataPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class PhoneScreen extends Screen {
    private int bodyX, bodyY, bodyW, bodyH;
    private int scrX, scrY, scrW, scrH;
    private int sbX, sbY, sbW, sbH;
    private String phoneNumber = "";
    private EditBox searchField;

    private static final String[] APP_NAMES = {
            "Гос Услуги", "БульбаБанк", "Камера", "Галерея",
            "Max", "Звонки", "Настройки", "МВД"
    };
    private static final int[] APP_COLORS = {
            0xFF65A30D, 0xFF4D7C0F, 0xFF3F6212, 0xFF365314,
            0xFF84CC16, 0xFFA3E635, 0xFF3F6212, 0xFF4D7C0F
    };

    public PhoneScreen() {
        super(Component.literal("Смартфон"));
    }

    @Override
    protected void init() {
        bodyW = Math.min(240, width - 12);
        bodyH = Math.min(400, height - 10);
        bodyX = (width - bodyW) / 2;
        bodyY = (height - bodyH) / 2;
        scrX = bodyX + 10;
        scrY = bodyY + 26;
        scrW = bodyW - 20;
        scrH = bodyH - 52;

        sbX = scrX + 6;
        sbY = scrY + 14;
        sbW = scrW - 12;
        sbH = 18;

        searchField = new EditBox(font, sbX + 4, sbY + 3, sbW - 8, 12, Component.literal("Поиск..."));
        searchField.setMaxLength(32);
        searchField.setBordered(false);
        searchField.setTextColor(0xFF365314);
        addRenderableWidget(searchField);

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

    private boolean isAppVisible(int idx) {
        if (searchField == null) return true;
        String f = searchField.getValue().trim().toLowerCase(Locale.ROOT);
        return f.isEmpty() || APP_NAMES[idx].toLowerCase(Locale.ROOT).contains(f);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);

        g.fill(bodyX, bodyY, bodyX + bodyW, bodyY + bodyH, 0xFF0C140C);
        PhoneStyle.drawBorder(g, bodyX, bodyY, bodyW, bodyH, PhoneStyle.LIME_BORDER);
        g.fill(bodyX + bodyW / 2 - 16, bodyY + 10, bodyX + bodyW / 2 + 16, bodyY + 13, 0xFF2B3A2B);
        g.fill(bodyX + bodyW / 2 + 26, bodyY + 9, bodyX + bodyW / 2 + 31, bodyY + 14, 0xFF0C3A1A);

        g.fillGradient(scrX, scrY, scrX + scrW, scrY + scrH / 2, 0xFF14532D, 0xFF3F6212);
        g.fillGradient(scrX, scrY + scrH / 2, scrX + scrW, scrY + scrH, 0xFF65A30D, 0xFF1A2E05);

        // Stars
        g.fill(scrX + 18, scrY + 30, scrX + 20, scrY + 32, 0x88FFFFFF);
        g.fill(scrX + scrW - 30, scrY + 26, scrX + scrW - 28, scrY + 28, 0x88FFFFFF);
        g.fill(scrX + scrW - 50, scrY + 52, scrX + scrW - 48, scrY + 54, 0x66FFFFFF);
        g.fill(scrX + 36, scrY + 58, scrX + 38, scrY + 60, 0x66FFFFFF);

        // Status bar
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        g.drawString(font, time, scrX + 6, scrY + 2, 0xFFFFFFFF);
        g.fill(scrX + scrW - 18, scrY + 4, scrX + scrW - 6, scrY + 10, 0xFFFFFFFF);
        g.fill(scrX + scrW - 16, scrY + 6, scrX + scrW - 8, scrY + 8, PhoneStyle.LIME);

        // Search background
        g.fill(sbX, sbY, sbX + sbW, sbY + sbH, 0xFFF7FEE7);
        PhoneStyle.drawBorder(g, sbX, sbY, sbW, sbH, PhoneStyle.LIME_DIM);
        if (searchField != null && searchField.getValue().isEmpty()) {
            g.drawString(font, "Поиск...", sbX + 4, sbY + 5, 0xFF708060);
        }

        String day = switch (LocalDate.now().getDayOfWeek()) {
            case MONDAY -> "ПОНЕДЕЛЬНИК";
            case TUESDAY -> "ВТОРНИК";
            case WEDNESDAY -> "СРЕДА";
            case THURSDAY -> "ЧЕТВЕРГ";
            case FRIDAY -> "ПЯТНИЦА";
            case SATURDAY -> "СУББОТА";
            case SUNDAY -> "ВОСКРЕСЕНЬЕ";
        };
        g.drawCenteredString(font, time, scrX + scrW / 2, scrY + 38, 0xFFFFFFFF);
        g.drawCenteredString(font, day, scrX + scrW / 2, scrY + 52, 0xFFE0F2D0);

        int cols = 3, rows = 3;
        int iconSize = 24;
        int cellW = (scrW - 8) / cols;
        int gridTop = scrY + 70;
        int rowGap = 48;

        boolean any = false;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int idx = r * cols + c;
                if (idx >= APP_NAMES.length || !isAppVisible(idx)) continue;
                any = true;
                int ix = scrX + 4 + c * cellW + (cellW - iconSize) / 2;
                int iy = gridTop + r * rowGap;
                boolean hovered = mouseX >= ix && mouseX <= ix + iconSize
                        && mouseY >= iy && mouseY <= iy + iconSize;

                g.fill(ix + 1, iy + 1, ix + iconSize + 1, iy + iconSize + 1, 0x66000000);
                g.fill(ix, iy, ix + iconSize, iy + iconSize, APP_COLORS[idx]);
                if (hovered) PhoneStyle.drawBorder(g, ix, iy, iconSize, iconSize, 0xFFFFFFFF);
                drawAppGlyph(g, idx, ix, iy, iconSize);

                String name = font.plainSubstrByWidth(APP_NAMES[idx], cellW + 2);
                g.drawCenteredString(font, name, scrX + 4 + c * cellW + cellW / 2,
                        iy + iconSize + 4, 0xFFFFFFFF);
            }
        }
        if (!any) {
            g.drawCenteredString(font, "Ничего не найдено", scrX + scrW / 2, gridTop + 20, PhoneStyle.TEXT_GRAY);
        }

        int navY = scrY + scrH - 18;
        g.fill(scrX, navY, scrX + scrW, scrY + scrH, 0x99000000);
        g.drawCenteredString(font, "<", scrX + scrW / 6, navY + 5, 0xFFFFFFFF);
        g.drawCenteredString(font, "O", scrX + scrW / 2, navY + 5, 0xFFFFFFFF);
        g.drawCenteredString(font, "[]", scrX + scrW - scrW / 6, navY + 5, 0xFFFFFFFF);

        if (resolvePhoneNumber().trim().isEmpty()) {
            g.fill(scrX, scrY + 62, scrX + scrW, scrY + scrH - 18, 0xCC050A05);
            g.drawCenteredString(font, "Нет SIM-карты", scrX + scrW / 2, scrY + scrH / 2 - 26, PhoneStyle.TEXT_RED);
            g.drawCenteredString(font, "Получите SIM в банкомате", scrX + scrW / 2, scrY + scrH / 2 - 10, PhoneStyle.TEXT_GRAY);
            g.drawCenteredString(font, "Тест: /mvd sim 12345678", scrX + scrW / 2, scrY + scrH / 2 + 8, PhoneStyle.TEXT_DIM);
        } else {
            String simLine = font.plainSubstrByWidth("SIM: " + resolvePhoneNumber(), scrW - 8);
            g.drawString(font, simLine, scrX + 6, navY - 10, 0xFFD9F99D);
        }

        super.render(g, mouseX, mouseY, partialTick);
    }

    private void drawAppGlyph(GuiGraphics g, int idx, int ix, int iy, int size) {
        int cx = ix + size / 2, cy = iy + size / 2;
        switch (idx) {
            case 0 -> {
                g.fill(cx - 5, cy - 6, cx + 5, cy + 6, 0xFFFFFFFF);
                g.fill(cx - 3, cy - 3, cx + 3, cy - 2, 0xFF365314);
                g.fill(cx - 3, cy, cx + 3, cy + 1, 0xFF365314);
            }
            case 1 -> {
                g.fill(cx - 7, cy - 4, cx + 7, cy + 4, 0xFFFDE047);
                g.fill(cx - 7, cy - 1, cx + 7, cy + 1, 0xFF4D7C0F);
            }
            case 2 -> {
                g.fill(cx - 6, cy - 4, cx + 6, cy + 5, 0xFF1A2E05);
                g.fill(cx - 3, cy - 2, cx + 3, cy + 3, 0xFFA3E635);
                g.fill(cx - 1, cy, cx + 1, cy + 1, 0xFF14532D);
            }
            case 3 -> {
                g.fill(cx - 6, cy - 4, cx + 6, cy + 5, 0xFFECFCCB);
                g.fill(cx - 6, cy + 1, cx + 6, cy + 5, 0xFF3F6212);
                g.fill(cx - 2, cy - 3, cx + 2, cy + 1, 0xFFFDE047);
            }
            case 4 -> {
                g.fill(cx - 6, cy - 4, cx + 6, cy + 4, 0xFFFFFFFF);
                g.fill(cx - 4, cy - 2, cx + 4, cy, 0xFF65A30D);
                g.fill(cx - 2, cy + 2, cx + 2, cy + 5, 0xFFFFFFFF);
            }
            case 5 -> {
                g.fill(cx - 5, cy - 5, cx + 5, cy + 5, 0xFFD9F99D);
                g.fill(cx - 3, cy - 3, cx - 1, cy + 3, 0xFF4D7C0F);
                g.fill(cx + 1, cy - 3, cx + 3, cy + 3, 0xFF4D7C0F);
            }
            case 6 -> {
                g.fill(cx - 5, cy - 5, cx + 5, cy + 5, 0xFFA3B18A);
                g.fill(cx - 2, cy - 2, cx + 2, cy + 2, 0xFF1A2E05);
            }
            case 7 -> {
                g.fill(cx - 5, cy - 5, cx + 5, cy + 4, 0xFF3F6212);
                g.fill(cx - 1, cy - 3, cx + 1, cy + 2, 0xFFFDE047);
            }
        }
    }

    private int appAt(double mx, double my) {
        int cols = 3, rows = 3;
        int iconSize = 24;
        int cellW = (scrW - 8) / cols;
        int gridTop = scrY + 70;
        int rowGap = 48;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int idx = r * cols + c;
                if (idx >= APP_NAMES.length || !isAppVisible(idx)) continue;
                int ix = scrX + 4 + c * cellW + (cellW - iconSize) / 2;
                int iy = gridTop + r * rowGap;
                if (mx >= ix && mx <= ix + iconSize && my >= iy && my <= iy + iconSize) return idx;
            }
        }
        return -1;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) return true;
        if (button == 0) {
            int navY = scrY + scrH - 18;
            if (mouseY >= navY && mouseY <= scrY + scrH && mouseX <= scrX + scrW / 3) {
                ClientSoundHelper.playWheelSelect();
                onClose();
                return true;
            }
            int app = appAt(mouseX, mouseY);
            if (app >= 0) {
                if (resolvePhoneNumber().trim().isEmpty()) {
                    ClientSoundHelper.playError();
                    return true;
                }
                ClientSoundHelper.playPageTurn();
                switch (app) {
                    case 0 -> minecraft.setScreen(new PhoneGovScreen());
                    case 1 -> minecraft.setScreen(new PhoneBankScreen());
                    case 2 -> minecraft.setScreen(new PhoneCameraScreen());
                    case 3 -> minecraft.setScreen(new PhoneGalleryScreen());
                    case 4 -> minecraft.setScreen(new PhoneMaxScreen());
                    case 5 -> minecraft.setScreen(new PhoneCallsScreen());
                    case 6 -> minecraft.setScreen(new PhoneSettingsScreen());
                    default -> minecraft.setScreen(new PhoneMvdScreen());
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isPauseScreen() { return false; }
}