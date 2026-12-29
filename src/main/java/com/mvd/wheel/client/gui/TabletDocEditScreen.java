package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientDocCache;
import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.RequestWheelDataPacket;
import com.mvd.wheel.network.SaveDocumentPacket;
import com.mvd.wheel.network.SaveDraftPacket;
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
    private final int docType; // 0 passport, 1 license, 2 weapon

    private final List<EditBox> fields = new ArrayList<>();
    private StyledButton saveBtn;
    private boolean pendingOverwrite = false;
    private String errorMsg = "";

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
    private static final String[] WEAPON_LABELS = {
            "Серия/номер", "ФИО", "Дата рождения", "Тип оружия",
            "Дата выдачи", "Действ. до", "Кем выдано"
    };
    private static final String[] WEAPON_KEYS = {
            "Series", "FullName", "BirthDate", "WeaponType",
            "IssueDate", "ExpiryDate", "IssuedBy"
    };

    public TabletDocEditScreen(List<UUID> uuids, List<String> names, UUID targetUuid, String targetName, int docType) {
        super(Component.literal("База данных МВД РФ — " + titleFor(docType)));
        this.uuids = uuids;
        this.names = names;
        this.targetUuid = targetUuid;
        this.targetName = targetName;
        this.docType = docType;
    }

    private static String titleFor(int docType) {
        return switch (docType) {
            case 0 -> "Паспорт";
            case 1 -> "Права";
            case 2 -> "Лицензия на оружие";
            default -> "Документ";
        };
    }

    private String[] labels() {
        return switch (docType) {
            case 0 -> PASSPORT_LABELS;
            case 1 -> LICENSE_LABELS;
            case 2 -> WEAPON_LABELS;
            default -> PASSPORT_LABELS;
        };
    }

    private String[] keys() {
        return switch (docType) {
            case 0 -> PASSPORT_KEYS;
            case 1 -> LICENSE_KEYS;
            case 2 -> WEAPON_KEYS;
            default -> PASSPORT_KEYS;
        };
    }

    private String docTagName() {
        return switch (docType) {
            case 0 -> "Passport";
            case 1 -> "License";
            case 2 -> "WeaponLicense";
            default -> "Passport";
        };
    }

    private String draftTagName() {
        return switch (docType) {
            case 0 -> "DraftPassport";
            case 1 -> "DraftLicense";
            case 2 -> "DraftWeapon";
            default -> "DraftPassport";
        };
    }

    @Override
    protected void init() {
        fields.clear();
        String[] labels = labels();
        int numFields = labels.length;

        panelW = Math.min(400, width - 16);
        panelH = height - 20;
        panelX = (width - panelW) / 2;
        panelY = 10;

        int availableForFields = panelH - 80 - 30 - 30;
        rowH = Math.min(22, availableForFields / numFields);
        rowH = Math.max(14, rowH);

        fieldsStartY = panelY + 64;
        int fieldX = panelX + 140;
        int fieldW = panelW - 148;

        for (int i = 0; i < numFields; i++) {
            int fy = fieldsStartY + i * rowH;
            EditBox eb = new EditBox(font, fieldX + 4, fy + 1, fieldW - 8, 16, Component.literal(labels[i]));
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
            saveDraft();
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
        CompoundTag doc = all.getCompound(docTagName());
        CompoundTag draft = all.getCompound(draftTagName());
        CompoundTag source = (!draft.isEmpty()) ? draft : doc;
        if (source == null || source.isEmpty()) return;
        String[] keys = keys();
        for (int i = 0; i < keys.length && i < fields.size(); i++) {
            if (fields.get(i).getValue().isEmpty()) {
                fields.get(i).setValue(source.getString(keys[i]));
            }
        }
    }

    private void saveDraft() {
        CompoundTag tag = new CompoundTag();
        String[] keys = keys();
        for (int i = 0; i < keys.length && i < fields.size(); i++) {
            tag.putString(keys[i], fields.get(i).getValue().trim());
        }
        ModNetwork.CHANNEL.sendToServer(new SaveDraftPacket(targetUuid, docType, tag));
    }

    private void onSave() {
        CompoundTag tag = new CompoundTag();
        String[] keys = keys();
        for (int i = 0; i < keys.length && i < fields.size(); i++) {
            tag.putString(keys[i], fields.get(i).getValue().trim());
        }

        String validation = validate(tag);
        if (validation != null) {
            errorMsg = validation;
            ClientSoundHelper.playError();
            return;
        }
        errorMsg = "";

        if (!pendingOverwrite) {
            pendingOverwrite = true;
            saveBtn.setMessage(Component.literal("Перезаписать?"));
            ClientSoundHelper.playWheelSelect();
            return;
        }

        pendingOverwrite = false;
        saveBtn.setMessage(Component.literal("Сохранить"));
        ModNetwork.CHANNEL.sendToServer(new SaveDocumentPacket(targetUuid, docType, tag));
        ClientSoundHelper.playSuccess();
    }

    private String validate(CompoundTag tag) {
        return switch (docType) {
            case 0 -> com.mvd.wheel.utils.DocValidator.validatePassport(tag);
            case 1 -> com.mvd.wheel.utils.DocValidator.validateLicense(tag);
            case 2 -> com.mvd.wheel.utils.DocValidator.validateWeapon(tag);
            default -> null;
        };
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        UiStyle.drawPanel(g, panelX, panelY, panelW, panelH);

        g.drawCenteredString(font, "База данных МВД РФ", width / 2, panelY + 8, UiStyle.CYAN);
        String subtitle = titleFor(docType) + " — " + targetName;
        g.drawCenteredString(font, subtitle, width / 2, panelY + 40, UiStyle.TEXT_YELLOW);

        String[] labels = labels();
        for (int i = 0; i < fields.size(); i++) {
            EditBox eb = fields.get(i);
            UiStyle.drawField(g, eb.getX() - 2, eb.getY() - 1, eb.getWidth() + 4, eb.getHeight() + 2, eb.isFocused());
            g.drawString(font, labels[i], panelX + 10, eb.getY() + 4, 0xFFCCCCCC);
        }

        if (!errorMsg.isEmpty()) {
            g.drawCenteredString(font, errorMsg, width / 2, panelY + panelH - 44, UiStyle.TEXT_RED);
        }

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}