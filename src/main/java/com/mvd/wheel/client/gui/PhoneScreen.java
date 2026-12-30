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
    private boolean simRequested = false;
    private boolean simRequested = false;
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
        bodyW = Math.min(240, width - 10);
        bodyH = Math.min(400, height - 6);
        bodyX = (width - bodyW) / 2;
        bodyY = (height - bodyH) / 2;
        scrX = bodyX + 8;
        scrY = bodyY + 22;
        scrW = bodyW - 16;
        scrH = bodyH - 44;

        sbX = scrX + 4;
        sbY = scrY + 16;
        sbW = scrW - 8;
        sbH = 16;

        searchField = new EditBox(font, sbX + 3, sbY + 2, sbW - 6, 12, Component.literal("Поиск..."));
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

    private int navY() { return scrY + scrH - 14; }
    private int gridTop() { return scrY + 54; }
    private int iconSize() { return 20; }
    private int rowGap() {
        int avail = navY() - 4 - gridTop();
        return Math.max(32, Math.min(42, avail / 3));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);

        g.fill(bodyX, bodyY, bodyX + bodyW, bodyY + bodyH, 0xFF0C140C);
        PhoneStyle.drawBorder(g, bodyX, bodyY, bodyW, bodyH, PhoneStyle.LIME_BORDER);
        g.fill(bodyX + bodyW / 2 - 14, bodyY + 8, bodyX + bodyW / 2 + 14, bodyY + 11, 0xFF2B3A2B);
        g.fill(bodyX + bodyW / 2 + 22, bodyY + 7, bodyX + bodyW / 2 + 27, bodyY + 12, 0xFF0C3A1A);

        g.fillGradient(scrX, scrY, scrX + scrW, scrY + scrH / 2, 0xFF14532D, 0xFF3F6212);
        g.fillGradient(scrX, scrY + scrH / 2, scrX + scrW, scrY + scrH, 0xFF65A30D, 0xFF1A2E05);

        // Status bar: time left, SIM center/right, battery far right
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        g.drawString(font, time, scrX + 4, scrY + 3, 0xFFFFFFFF);
        String sim = resolvePhoneNumber();
        String simLabel = sim.isEmpty() ? "Нет SIM" : "SIM: " + sim;
        simLabel = font.plainSubstrByWidth(simLabel, scrW - 52);
        g.drawString(font, simLabel, scrX + 34, scrY + 3, sim.isEmpty() ? PhoneStyle.TEXT_RED : 0xFFD9F99D);
        g.fill(scrX + scrW - 14, scrY + 5, scrX + scrW - 4, scrY + 10, 0xFFFFFFFF);
        g.fill(scrX + scrW - 12, scrY + 7, scrX + scrW - 6, scrY + 8, PhoneStyle.LIME);

        // Search bar
        g.fill(sbX, sbY, sbX + sbW, sbY + sbH, 0xFFF7FEE7);
        PhoneStyle.drawBorder(g, sbX, sbY, sbW, sbH, PhoneStyle.LIME_DIM);
        if (searchField != null && searchField.getValue().isEmpty()) {
            g.drawString(font, "Поиск...", sbX + 3, sbY + 4, 0xFF708060);
        }

        // Clock + day compact
        String day = switch (LocalDate.now().getDayOfWeek()) {
            case MONDAY -> "ПОНЕДЕЛЬНИК";
            case TUESDAY -> "ВТОРНИК";
            case WEDNESDAY -> "СРЕДА";
            case THURSDAY -> "ЧЕТВЕРГ";
            case FRIDAY -> "ПЯТНИЦА";
            case SATURDAY -> "СУББОТА";
            case SUNDAY -> "ВОСКРЕСЕНЬЕ";
        };
        g.drawCenteredString(font, time, scrX + scrW / 2, scrY + 34, 0xFFFFFFFF);
        g.drawCenteredString(font, day, scrX + scrW / 2, scrY + 45, 0xFFE0F2D0);

        int cols = 3, rows = 3;
        int iconSize = iconSize();
        int cellW = (scrW - 6) / cols;
        int gridTop = gridTop();
        int rowGap = rowGap();

        boolean any = false;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int idx = r * cols + c;
                if (idx >= APP_NAMES.length || !isAppVisible(idx)) continue;
                any = true;
                int ix = scrX + 3 + c * cellW + (cellW - iconSize) / 2;
                int iy = gridTop + r * rowGap;
                boolean hovered = mouseX >= ix && mouseX <= ix + iconSize
                        && mouseY >= iy && mouseY <= iy + iconSize;

                g.fill(ix + 1, iy + 1, ix + iconSize + 1, iy + iconSize + 1, 0x66000000);
                g.fill(ix, iy, ix + iconSize, iy + iconSize, APP_COLORS[idx]);
                if (hovered) PhoneStyle.drawBorder(g, ix, iy, iconSize, iconSize, 0xFFFFFFFF);
                drawAppGlyph(g, idx, ix, iy, iconSize);

                String name = font.plainSubstrByWidth(APP_NAMES[idx], cellW + 2);
                g.drawCenteredString(font, name, scrX + 3 + c * cellW + cellW / 2,
                        iy + iconSize + 2, 0xFFFFFFFF);
            }
        }
        if (!any) {
            g.drawCenteredString(font, "Ничего не найдено", scrX + scrW / 2, gridTop + 16, PhoneStyle.TEXT_GRAY);
        }

        // Nav bar
        int navY = navY();
        g.fill(scrX, navY, scrX + scrW, scrY + scrH, 0xAA050A05);
        g.hLine(scrX, scrX + scrW - 1, navY, PhoneStyle.LIME_BORDER);
        g.drawCenteredString(font, "<", scrX + scrW / 6, navY + 3, 0xFFFFFFFF);
        g.drawCenteredString(font, "O", scrX + scrW / 2, navY + 3, 0xFFFFFFFF);
        g.drawCenteredString(font, "[]", scrX + scrW - scrW / 6, navY + 3, 0xFFFFFFFF);

        // SIM lock overlay only over grid
        if (sim.trim().isEmpty()) {
            g.fill(scrX, gridTop - 4, scrX + scrW, navY, 0xCC050A05);
            g.drawCenteredString(font, "Нет SIM-карты", scrX + scrW / 2, gridTop + 24, PhoneStyle.TEXT_RED);
            g.drawCenteredString(font, "Получите SIM в банкомате", scrX + scrW / 2, gridTop + 38, PhoneStyle.TEXT_GRAY);
            g.drawCenteredString(font, "Тест: /mvd sim 12345678", scrX + scrW / 2, gridTop + 54, PhoneStyle.TEXT_DIM);
        }

        super.render(g, mouseX, mouseY, partialTick);
    }

    private void drawAppGlyph(GuiGraphics g, int idx, int ix, int iy, int size) {
        int cx = ix + size / 2, cy = iy + size / 2;
        switch (idx) {
            case 0 -> {
                g.fill(cx - 4, cy - 5, cx + 4, cy + 5, 0xFFFFFFFF);
                g.fill(cx - 2, cy - 3, cx + 2, cy - 2, 0xFF365314);
                g.fill(cx - 2, cy, cx + 2, cy + 1, 0xFF365314);
            }
            case 1 -> {
                g.fill(cx - 6, cy - 3, cx + 6, cy + 3, 0xFFFDE047);
                g.fill(cx - 6, cy - 1, cx + 6, cy + 1, 0xFF4D7C0F);
            }
            case 2 -> {
                g.fill(cx - 5, cy - 4, cx + 5, cy + 4, 0xFF1A2E05);
                g.fill(cx - 3, cy - 2, cx + 3, cy + 2, 0xFFA3E635);
                g.fill(cx - 1, cy, cx + 1, cy + 1, 0xFF14532D);
            }
            case 3 -> {
                g.fill(cx - 5, cy - 4, cx + 5, cy + 4, 0xFFECFCCB);
                g.fill(cx - 5, cy + 1, cx + 5, cy + 4, 0xFF3F6212);
                g.fill(cx - 2, cy - 3, cx + 2, cy, 0xFFFDE047);
            }
            case 4 -> {
                g.fill(cx - 5, cy - 4, cx + 5, cy + 3, 0xFFFFFFFF);
                g.fill(cx - 3, cy - 2, cx + 3, cy, 0xFF65A30D);
                g.fill(cx - 2, cy + 2, cx + 2, cy + 4, 0xFFFFFFFF);
            }
            case 5 -> {
                g.fill(cx - 4, cy - 4, cx + 4, cy + 4, 0xFFD9F99D);
                g.fill(cx - 3, cy - 3, cx - 1, cy + 3, 0xFF4D7C0F);
                g.fill(cx + 1, cy - 3, cx + 3, cy + 3, 0xFF4D7C0F);
            }
            case 6 -> {
                g.fill(cx - 4, cy - 4, cx + 4, cy + 4, 0xFFA3B18A);
                g.fill(cx - 2, cy - 2, cx + 2, cy + 2, 0xFF1A2E05);
            }
            case 7 -> {
                g.fill(cx - 4, cy - 4, cx + 4, cy + 4, 0xFF3F6212);
                g.fill(cx - 1, cy - 3, cx + 1, cy + 2, 0xFFFDE047);
            }
        }
    }

    private int appAt(double mx, double my) {
        int cols = 3, rows = 3;
        int iconSize = iconSize();
        int cellW = (scrW - 6) / cols;
        int gridTop = gridTop();
        int rowGap = rowGap();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int idx = r * cols + c;
                if (idx >= APP_NAMES.length || !isAppVisible(idx)) continue;
                int ix = scrX + 3 + c * cellW + (cellW - iconSize) / 2;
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
            int navY = navY();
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