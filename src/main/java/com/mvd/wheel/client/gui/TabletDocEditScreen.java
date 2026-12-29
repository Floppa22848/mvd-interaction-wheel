package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientDocCache;
import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.RequestWheelDataPacket;
import com.mvd.wheel.network.SaveDocumentPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TabletDocEditScreen extends Screen {
    private final List<UUID> uuids;
    private final List<String> names;
    private final UUID targetUuid;
    private final String targetName;
    private final boolean passport;

    private final List<EditBox> fields = new ArrayList<>();
    private Button saveBtn;
    private boolean pendingOverwrite = false;
    private String status = "";

    private static final String[] PASSPORT_LABELS = {
            "Серия (6 цифр)", "Фамилия", "Имя", "Отчество",
            "Пол (М/Ж)", "Дата рождения", "Место рождения", "Кем выдан", "Дата выдачи"
    };
    private static final String[] PASSPORT_KEYS = {
            "Series", "Surname", "Name", "Patronymic",
            "Gender", "BirthDate", "BirthPlace", "IssuedBy", "IssueDate"
    };
    private static final String[] LICENSE_LABELS = {
            "Серия/номер", "ФИО", "Дата рождения", "Категории",
            "Дата выдачи", "Действ. до", "Кем выдано"
    };
    private static final String[] LICENSE_KEYS = {
            "Series", "FullName", "BirthDate", "Categories",
            "IssueDate", "ExpiryDate", "IssuedBy"
    };

    public TabletDocEditScreen(List<UUID> uuids, List<String> names, UUID targetUuid, String targetName, boolean passport) {
        super(Component.literal(passport ? "Редактирование паспорта" : "Редактирование прав"));
        this.uuids = uuids;
        this.names = names;
        this.targetUuid = targetUuid;
        this.targetName = targetName;
        this.passport = passport;
    }

    private int getPanelW() { return Math.min(360, width - 16); }
    private int getRowH() { return 18; }

    @Override
    protected void init() {
        fields.clear();
        int panelW = getPanelW();
        int px = (width - panelW) / 2;
        int totalRows = passport ? PASSPORT_LABELS.length : LICENSE_LABELS.length;
        int rowH = getRowH();
        int startY = (height - (totalRows * rowH + 80)) / 2 + 30;

        int inputX = px + 130;
        int inputW = panelW - 136;

        String[] labels = passport ? PASSPORT_LABELS : LICENSE_LABELS;
        for (int i = 0; i < labels.length; i++) {
            EditBox eb = new EditBox(font, inputX, startY + i * rowH + 2, inputW, 14, Component.literal(labels[i]));
            eb.setMaxLength(64);
            fields.add(eb);
            addRenderableWidget(eb);
        }

        int btnY = startY + totalRows * rowH + 8;
        saveBtn = new Button.Builder(Component.literal("Сохранить"), b -> onSave())
                .bounds(px + 10, btnY, (panelW - 26) / 2, 20).build();
        addRenderableWidget(saveBtn);

        addRenderableWidget(new Button.Builder(Component.literal("Назад"), b -> {
            ClientSoundHelper.playWheelSelect();
            Minecraft.getInstance().setScreen(new TabletDocSelectScreen(uuids, names, targetUuid, targetName));
        }).bounds(px + 16 + (panelW - 26) / 2, btnY, (panelW - 26) / 2, 20).build());

        CompoundTag all = ClientDocCache.get(targetUuid);
        if (all != null) {
            fillFrom(all);
        }
        ModNetwork.CHANNEL.sendToServer(new RequestWheelDataPacket(targetUuid));
    }

    public void onDataReceived(UUID target, CompoundTag data) {
        if (targetUuid.equals(target)) {
            fillFrom(data);
        }
    }

    private void fillFrom(CompoundTag all) {
        CompoundTag doc = all.getCompound(passport ? "Passport" : "License");
        if (doc == null || doc.isEmpty()) return;
        String[] keys = passport ? PASSPORT_KEYS : LICENSE_KEYS;
        for (int i = 0; i < keys.length && i < fields.size(); i++) {
            fields.get(i).setValue(doc.getString(keys[i]));
        }
    }

    private void onSave() {
        CompoundTag tag = new CompoundTag();
        String[] keys = passport ? PASSPORT_KEYS : LICENSE_KEYS;
        for (int i = 0; i < keys.length && i < fields.size(); i++) {
            tag.putString(keys[i], fields.get(i).getValue().trim());
        }

        if (!pendingOverwrite) {
            pendingOverwrite = true;
            saveBtn.setMessage(Component.literal("Перезаписать?"));
            ClientSoundHelper.playWheelSelect();
            return;
        }

        pendingOverwrite = false;
        saveBtn.setMessage(Component.literal("Сохранить"));
        ModNetwork.CHANNEL.sendToServer(new SaveDocumentPacket(targetUuid, passport, tag));
        ClientSoundHelper.playSuccess();
        status = "Документ отправлен на сохранение";
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int panelW = getPanelW();
        int px = (width - panelW) / 2;
        int py = 10;
        int panelH = height - 20;

        g.fill(px, py, px + panelW, py + panelH, 0xCC0B192C);
        g.fill(px, py, px + panelW, py + 24, 0xEE12304A);

        String title = (passport ? "Паспорт РФ" : "Водительское удостоверение") + " — " + targetName;
        g.drawCenteredString(font, title, width / 2, py + 8, 0xFF4FC3F7);

        int totalRows = passport ? PASSPORT_LABELS.length : LICENSE_LABELS.length;
        int rowH = getRowH();
        int startY = (height - (totalRows * rowH + 80)) / 2 + 30;
        String[] labels = passport ? PASSPORT_LABELS : LICENSE_LABELS;

        for (int i = 0; i < labels.length; i++) {
            int labelY = startY + i * rowH + 5;
            g.drawString(font, labels[i], px + 8, labelY, 0xFFE0E0E0);
        }

        if (!status.isEmpty()) {
            g.drawCenteredString(font, status, width / 2, height - 16, 0xFF99CC99);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}