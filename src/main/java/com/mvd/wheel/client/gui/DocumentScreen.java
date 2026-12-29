package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientDocCache;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

public class DocumentScreen extends Screen {
    private final Player target;
    private final boolean passport;
    private CompoundTag data;

    public DocumentScreen(Player target, boolean passport) {
        super(Component.literal(passport ? "Паспорт РФ" : "Водительское удостоверение"));
        this.target = target;
        this.passport = passport;
    }

    @Override
    protected void init() {
        CompoundTag all = ClientDocCache.get(target.getUUID());
        if (all != null) {
            data = passport ? all.getCompound("Passport") : all.getCompound("License");
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int w = Math.min(360, width - 20);
        int h = 260;
        int x = (width - w) / 2;
        int y = (height - h) / 2;

        if (passport) {
            // paper-like passport
            g.fill(x, y, x + w, y + h, 0xFF6B1E1E);
            g.fill(x + 6, y + 6, x + w - 6, y + h - 6, 0xFFF3E9D2);
            g.fill(x + 6, y + 6, x + w - 6, y + 40, 0xFF7A2020);
            g.drawCenteredString(font, "РОССИЙСКАЯ ФЕДЕРАЦИЯ", width / 2, y + 12, 0xFFF3E9D2);
            g.drawCenteredString(font, "ПАСПОРТ ГРАЖДАНИНА РФ", width / 2, y + 26, 0xFFFFFFFF);
        } else {
            // readable license
            g.fill(x, y, x + w, y + h, 0xFF1C4F82);
            g.fill(x + 6, y + 6, x + w - 6, y + h - 6, 0xFFF8FBFF);
            g.fill(x + 6, y + 6, x + w - 6, y + 40, 0xFF2B6CB0);
            g.drawCenteredString(font, "РОССИЙСКАЯ ФЕДЕРАЦИЯ", width / 2, y + 12, 0xFFFFFFFF);
            g.drawCenteredString(font, "ВОДИТЕЛЬСКОЕ УДОСТОВЕРЕНИЕ", width / 2, y + 26, 0xFFFFFFFF);
        }

        if (data == null || data.isEmpty()) {
            g.drawCenteredString(font, "Нет данных", width / 2, height / 2, 0xFF333333);
            return;
        }

        int textCol = 0xFF1A1A1A;
        int line = y + 50;
        if (passport) {
            draw(g, x + 14, line, "Серия: " + data.getString("Series"), textCol); line += 16;
            draw(g, x + 14, line, "Фамилия: " + data.getString("Surname"), textCol); line += 16;
            draw(g, x + 14, line, "Имя: " + data.getString("Name"), textCol); line += 16;
            draw(g, x + 14, line, "Отчество: " + data.getString("Patronymic"), textCol); line += 16;
            draw(g, x + 14, line, "Пол: " + data.getString("Gender"), textCol); line += 16;
            draw(g, x + 14, line, "Дата рождения: " + data.getString("BirthDate"), textCol); line += 16;
            draw(g, x + 14, line, "Место рождения: " + data.getString("BirthPlace"), textCol); line += 16;
            draw(g, x + 14, line, "Кем выдан: " + data.getString("IssuedBy"), textCol); line += 16;
            draw(g, x + 14, line, "Дата выдачи: " + data.getString("IssueDate"), textCol); line += 16;
            draw(g, x + 14, line, "Срок действия: бессрочно", textCol); line += 16;
        } else {
            draw(g, x + 14, line, "Серия/номер: " + data.getString("Series"), textCol); line += 18;
            draw(g, x + 14, line, "ФИО: " + data.getString("FullName"), textCol); line += 18;
            draw(g, x + 14, line, "Дата рождения: " + data.getString("BirthDate"), textCol); line += 18;
            draw(g, x + 14, line, "Категории: " + data.getString("Categories"), textCol); line += 18;
            draw(g, x + 14, line, "Дата выдачи: " + data.getString("IssueDate"), textCol); line += 18;
            draw(g, x + 14, line, "Действительно до: " + data.getString("ExpiryDate"), textCol); line += 18;
            draw(g, x + 14, line, "Кем выдано: " + data.getString("IssuedBy"), textCol); line += 18;
        }

        // owner on separate line, no overlap
        g.drawCenteredString(font, "Владелец: " + target.getName().getString(), width / 2, y + h - 20, 0xFF333333);
    }

    private void draw(GuiGraphics g, int x, int y, String text, int color) {
        g.drawString(font, text, x, y, color);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}