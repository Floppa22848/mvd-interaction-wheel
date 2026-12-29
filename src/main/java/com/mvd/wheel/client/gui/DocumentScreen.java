package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientDocCache;
import com.mvd.wheel.utils.DocValidator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public class DocumentScreen extends Screen {
    private final Player target;
    private final int docType; // 0 passport, 1 license, 2 weapon
    private CompoundTag data;

    public DocumentScreen(Player target, int docType) {
        super(Component.literal(switch (docType) {
            case 0 -> "Паспорт РФ";
            case 1 -> "Водительское удостоверение";
            case 2 -> "Лицензия на оружие";
            default -> "Документ";
        }));
        this.target = target;
        this.docType = docType;
    }

    @Override
    protected void init() {
        CompoundTag all = ClientDocCache.get(target.getUUID());
        if (all != null) {
            data = switch (docType) {
                case 0 -> all.getCompound("Passport");
                case 1 -> all.getCompound("License");
                case 2 -> all.getCompound("WeaponLicense");
                default -> all.getCompound("Passport");
            };
        }
    }

    private ResourceLocation getSkin() {
        if (target instanceof AbstractClientPlayer acp) return acp.getSkinTextureLocation();
        return DefaultPlayerSkin.getDefaultSkin(target.getUUID());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int w = Math.min(380, width - 16);
        int h = Math.min(270, height - 16);
        int x = (width - w) / 2;
        int y = (height - h) / 2;

        if (docType == 0) {
            // Passport: dark burgundy cover + paper inside
            g.fill(x, y, x + w, y + h, 0xFF6B1E1E);
            g.fill(x + 6, y + 6, x + w - 6, y + h - 6, 0xFFF3E9D2);
            g.fill(x + 6, y + 6, x + w - 6, y + 38, 0xFF7A2020);
            g.drawCenteredString(font, "РОССИЙСКАЯ ФЕДЕРАЦИЯ", width / 2, y + 11, 0xFFF3E9D2);
            g.drawCenteredString(font, "ПАСПОРТ ГРАЖДАНИНА РФ", width / 2, y + 24, 0xFFFFFFFF);
        } else if (docType == 1) {
            // License: readable light card
            g.fill(x, y, x + w, y + h, 0xFF1C4F82);
            g.fill(x + 6, y + 6, x + w - 6, y + h - 6, 0xFFF8FBFF);
            g.fill(x + 6, y + 6, x + w - 6, y + 38, 0xFF2B6CB0);
            g.drawCenteredString(font, "РОССИЙСКАЯ ФЕДЕРАЦИЯ", width / 2, y + 11, 0xFFFFFFFF);
            g.drawCenteredString(font, "ВОДИТЕЛЬСКОЕ УДОСТОВЕРЕНИЕ", width / 2, y + 24, 0xFFFFFFFF);
        } else {
            // Weapon license
            g.fill(x, y, x + w, y + h, 0xFF3B4A3F);
            g.fill(x + 6, y + 6, x + w - 6, y + h - 6, 0xFFF2F5EE);
            g.fill(x + 6, y + 6, x + w - 6, y + 38, 0xFF344E41);
            g.drawCenteredString(font, "РОССИЙСКАЯ ФЕДЕРАЦИЯ", width / 2, y + 11, 0xFFE8F5E9);
            g.drawCenteredString(font, "ЛИЦЕНЗИЯ НА ОРУЖИЕ", width / 2, y + 24, 0xFFFFFFFF);
        }

        // Photo frame (top right)
        int faceSize = 28;
        int faceX = x + w - faceSize - 14;
        int faceY = y + 44;
        g.fill(faceX - 2, faceY - 2, faceX + faceSize + 2, faceY + faceSize + 2, 0xFF222222);
        PlayerFaceRenderer.draw(g, getSkin(), faceX, faceY, faceSize);

        if (data == null || data.isEmpty()) {
            g.drawCenteredString(font, "Нет данных", width / 2, height / 2, 0xFF333333);
            return;
        }

        int textCol = 0xFF1A1A1A;
        int line = y + 46;
        boolean expired = false;

        if (docType == 0) {
            draw(g, x + 14, line, "Серия: " + data.getString("Series"), textCol); line += 16;
            draw(g, x + 14, line, "Фамилия: " + data.getString("Surname"), textCol); line += 16;
            draw(g, x + 14, line, "Имя: " + data.getString("Name"), textCol); line += 16;
            draw(g, x + 14, line, "Отчество: " + data.getString("Patronymic"), textCol); line += 16;
            draw(g, x + 14, line, "Пол: " + data.getString("Gender"), textCol); line += 16;
            draw(g, x + 14, line, "Дата рождения: " + data.getString("BirthDate"), textCol); line += 16;
            draw(g, x + 14, line, "Место рождения: " + data.getString("BirthPlace"), textCol); line += 16;
            draw(g, x + 14, line, "Кем выдан: " + data.getString("IssuedBy"), textCol); line += 16;
            draw(g, x + 14, line, "Дата выдачи: " + data.getString("IssueDate"), textCol); line += 16;
            draw(g, x + 14, line, "Срок действия: бессрочно", textCol);
        } else if (docType == 1) {
            expired = DocValidator.isExpired(data.getString("ExpiryDate"));
            draw(g, x + 14, line, "Серия/номер: " + data.getString("Series"), textCol); line += 18;
            draw(g, x + 14, line, "ФИО: " + data.getString("FullName"), textCol); line += 18;
            draw(g, x + 14, line, "Дата рождения: " + data.getString("BirthDate"), textCol); line += 18;
            draw(g, x + 14, line, "Категории: " + data.getString("Categories"), textCol); line += 18;
            draw(g, x + 14, line, "Дата выдачи: " + data.getString("IssueDate"), textCol); line += 18;
            draw(g, x + 14, line, "Действительно до: " + data.getString("ExpiryDate"),
                    expired ? 0xFFCC0000 : textCol); line += 18;
            draw(g, x + 14, line, "Кем выдано: " + data.getString("IssuedBy"), textCol);
        } else {
            expired = DocValidator.isExpired(data.getString("ExpiryDate"));
            draw(g, x + 14, line, "Серия/номер: " + data.getString("Series"), textCol); line += 18;
            draw(g, x + 14, line, "ФИО: " + data.getString("FullName"), textCol); line += 18;
            draw(g, x + 14, line, "Дата рождения: " + data.getString("BirthDate"), textCol); line += 18;
            draw(g, x + 14, line, "Тип оружия: " + data.getString("WeaponType"), textCol); line += 18;
            draw(g, x + 14, line, "Дата выдачи: " + data.getString("IssueDate"), textCol); line += 18;
            draw(g, x + 14, line, "Действительно до: " + data.getString("ExpiryDate"),
                    expired ? 0xFFCC0000 : textCol); line += 18;
            draw(g, x + 14, line, "Кем выдано: " + data.getString("IssuedBy"), textCol);
        }

        // Stamp
        int stampX = x + w - 86;
        int stampY = y + h - 64;
        if (docType == 0) {
            drawStamp(g, stampX, stampY, "МВД РФ", 0xCCB22222);
        } else if (docType == 1) {
            if (expired) drawStamp(g, stampX, stampY, "ПРОСРОЧЕНО", 0xFFCC0000);
            else drawStamp(g, stampX, stampY, "ДЕЙСТВИТЕЛЬНО", 0xCC2E7D32);
        } else {
            if (expired) drawStamp(g, stampX, stampY, "ПРОСРОЧЕНО", 0xFFCC0000);
            else drawStamp(g, stampX, stampY, "РАЗРЕШЕНО", 0xCC2E7D32);
        }

        // Owner line
        g.drawCenteredString(font, "Владелец: " + target.getName().getString(),
                width / 2, y + h - 18, 0xFF333333);
    }

    private void drawStamp(GuiGraphics g, int x, int y, String text, int color) {
        int tw = font.width(text) + 8;
        g.fill(x, y, x + tw, y + 18, (color & 0x00FFFFFF) | 0x22000000);
        UiStyle.drawBorder(g, x, y, tw, 18, color);
        g.drawString(font, text, x + 4, y + 5, color);
    }

    private void draw(GuiGraphics g, int x, int y, String text, int color) {
        g.drawString(font, text, x, y, color);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}