package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientDocCache;
import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.RequestWheelDataPacket;
import com.mvd.wheel.network.SaveDocumentPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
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
    private StyledButton saveBtn;
    private boolean pendingOverwrite = false;

    private int panelX, panelY, panelW, panelH;
    private int fieldsStartY;
    private int rowH;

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
        super(Component.literal("База данных МВД РФ — " + (passport ? "Паспорт" : "Права")));
        this.uuids = uuids;
        this.names = names;
        this.targetUuid = targetUuid;
        this.targetName = targetName;
        this.passport = passport;
    }

    @Override
    protected void init() {
        fields.clear();
        int numFields = passport ? PASSPORT_LABELS.length : LICENSE_LABELS.length;

        panelW = Math.min(380, width - 16);
        panelH = height - 20;
        panelX = (width - panelW) / 2;
        panelY = 10;

        int availableForFields = panelH - 64 - 8 - 30 - 8;
        rowH = Math.min(22, availableForFields / numFields);
        rowH = Math.max(14, rowH);

        fieldsStartY = panelY + 64;
        int fieldX = panelX + 140;
        int fieldW = panelW - 148;

        String[] labels = passport ? PASSPORT_LABELS : LICENSE_LABELS;
        for (int i = 0; i < labels.length; i++) {
            int fy = fieldsStartY + i * rowH;
            EditBox eb = new EditBox(font, fieldX + 2, fy + 1, fieldW - 4, 16, Component.literal(labels[i]));
            eb.setMaxLength(64);
            eb.setBordered(false);
            fields.add(eb);
            addRenderableWidget(eb);
        }

        int btnY = panelY + panelH - 30;
        int btnW = (panelW - 28) / 2;
        saveBtn = new StyledButton(panelX + 10, btnY, btnW, 22,
                Component.literal("Сохранить"), b -> onSave());
        addRenderableWidget(saveBtn);
        addRenderableWidget(new StyledButton(panelX + 18 + btnW, btnY, btnW, 22,
                Component.literal("Назад"), b -> {
            ClientSoundHelper.playWheelSelect();
            Minecraft.getInstance().setScreen(new TabletDocSelectScreen(uuids, names, targetUuid, targetName));
        }));

        CompoundTag all = ClientDocCache.get(targetUuid);
        if (all != null) fillFrom(all);
        ModNetwork.CHANNEL.sendToServer(new RequestWheelDataPacket(targetUuid));
    }

    public void onDataReceived(UUID target, CompoundTag data) {
        if (targetUuid.equals(target)) fillFrom(data);
    }

    private void fillFrom(CompoundTag all) {
        CompoundTag doc = all.getCompound(passport ? "Passport" : "License");
        if (doc == null || doc.isEmpty()) return;
        String[] keys = passport ? PASSPORT_KEYS : LICENSE_KEYS;
        for (int i = 0; i < keys.length && i < fields.size(); i++) {
            EditBox eb = fields.get(i);
            if (eb.getValue().isEmpty()) eb.setValue(doc.getString(keys[i]));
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
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        UiStyle.drawPanel(g, panelX, panelY, panelW, panelH);

        g.drawCenteredString(font, "База данных МВД РФ", width / 2, panelY + 8, UiStyle.CYAN);
        String subtitle = (passport ? "Паспорт РФ" : "Водительское удостоверение") + " — " + targetName;
        g.drawCenteredString(font, subtitle, width / 2, panelY + 40, UiStyle.TEXT_YELLOW);

        String[] labels = passport ? PASSPORT_LABELS : LICENSE_LABELS;
        for (int i = 0; i < fields.size(); i++) {
            EditBox eb = fields.get(i);
            UiStyle.drawField(g, eb.getX() - 2, eb.getY() - 1, eb.getWidth() + 4, eb.getHeight() + 2, eb.isFocused());
            g.drawString(font, labels[i], panelX + 10, eb.getY() + 4, 0xFFCCCCCC);
        }

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}