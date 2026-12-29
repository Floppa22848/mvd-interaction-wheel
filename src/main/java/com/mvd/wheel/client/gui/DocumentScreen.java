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
        int w = Math.min(340, width - 20);
        int h = 230;
        int x = (width - w) / 2;
        int y = (height - h) / 2;

        if (passport) {
            g.fill(x, y, x + w, y + h, 0xFF7A1212);
            g.fill(x + 8, y + 8, x + w - 8, y + h - 8, 0xFF9E1B1B);
            g.drawCenteredString(font, "РОССИЙСКАЯ ФЕДЕРАЦИЯ", width / 2, y + 14, 0xFFD4AF37);
            g.drawCenteredString(font, "ПАСПОРТ ГРАЖДАНИНА РФ", width / 2, y + 28, 0xFFFFFFFF);
        } else {
            g.fill(x, y, x + w, y + h, 0xFF2B6CB0);
            g.fill(x + 8, y + 8, x + w - 8, y + h - 8, 0xFFF0F4F8);
            g.drawCenteredString(font, "РОССИЙСКАЯ ФЕДЕРАЦИЯ", width / 2, y + 12, 0xFF1A365D);
            g.drawCenteredString(font, "ВОДИТЕЛЬСКОЕ УДОСТОВЕРЕНИЕ", width / 2, y + 24, 0xFF1A365D);
        }

        if (data == null || data.isEmpty()) {
            g.drawCenteredString(font, "Нет данных", width / 2, height / 2, passport ? 0xFFFFFFFF : 0xFF000000);
            return;
        }

        int textCol = passport ? 0xFFFFFFFF : 0xFF111111;
        int line = y + 46;
        if (passport) {
            draw(g, x + 16, line, "Серия: " + data.getString("Series"), textCol); line += 18;
            draw(g, x + 16, line, "Фамилия: " + data.getString("Surname"), textCol); line += 18;
            draw(g, x + 16, line, "Имя: " + data.getString("Name"), textCol); line += 18;
            draw(g, x + 16, line, "Отчество: " + data.getString("Patronymic"), textCol); line += 18;
            draw(g, x + 16, line, "Пол: " + data.getString("Gender"), textCol); line += 18;
            draw(g, x + 16, line, "Дата рождения: " + data.getString("BirthDate"), textCol); line += 18;
            draw(g, x + 16, line, "Место рождения: " + data.getString("BirthPlace"), textCol); line += 18;
            draw(g, x + 16, line, "Кем выдан: " + data.getString("IssuedBy"), textCol); line += 18;
            draw(g, x + 16, line, "Дата выдачи: " + data.getString("IssueDate"), textCol); line += 18;
            draw(g, x + 16, line, "Срок действия: бессрочно", textCol);
        } else {
            draw(g, x + 16, line, "Серия/номер: " + data.getString("Series"), textCol); line += 18;
            draw(g, x + 16, line, "ФИО: " + data.getString("FullName"), textCol); line += 18;
            draw(g, x + 16, line, "Дата рождения: " + data.getString("BirthDate"), textCol); line += 18;
            draw(g, x + 16, line, "Категории: " + data.getString("Categories"), textCol); line += 18;
            draw(g, x + 16, line, "Дата выдачи: " + data.getString("IssueDate"), textCol); line += 18;
            draw(g, x + 16, line, "Действительно до: " + data.getString("ExpiryDate"), textCol); line += 18;
            draw(g, x + 16, line, "Кем выдано: " + data.getString("IssuedBy"), textCol);
        }

        g.drawCenteredString(font, "Владелец: " + target.getName().getString(), width / 2, y + h - 18, textCol);
    }

    private void draw(GuiGraphics g, int x, int y, String text, int color) {
        g.drawString(font, text, x, y, color);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}