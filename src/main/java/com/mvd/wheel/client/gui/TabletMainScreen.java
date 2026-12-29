package com.mvd.wheel.client.gui;

import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.RequestWheelDataPacket;
import com.mvd.wheel.network.SaveDocumentPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TabletMainScreen extends Screen {
    private final List<UUID> uuids;
    private final List<String> names;
    private UUID selectedUuid = null;
    private String selectedName = "";
    private boolean passportTab = true;
    private int page = 0;
    private boolean pendingOverwrite = false;

    private final List<EditBox> passFields = new ArrayList<>();
    private final List<EditBox> licFields = new ArrayList<>();
    private final List<Button> passFieldButtons = new ArrayList<>();
    private final List<Button> listButtons = new ArrayList<>();
    private Button saveBtn;
    private Button tabPassBtn, tabLicBtn;
    private String status = "";

    public TabletMainScreen(List<UUID> uuids, List<String> names) {
        super(Component.literal("КПК МВД"));
        this.uuids = uuids;
        this.names = names;
    }

    @Override
    protected void init() {
        listButtons.clear();
        passFields.clear();
        licFields.clear();
        passFieldButtons.clear();

        int leftX = 20, topY = 60;
        int cx = width / 2, cy = height / 2;

        // Tabs
        tabPassBtn = new Button.Builder(Component.literal("Паспорт"), b -> {
            passportTab = true; pendingOverwrite = false; updateVisibility();
        }).bounds(cx - 90, 25, 90, 20).build();
        addRenderableWidget(tabPassBtn);

        tabLicBtn = new Button.Builder(Component.literal("Права"), b -> {
            passportTab = false; pendingOverwrite = false; updateVisibility();
        }).bounds(cx, 25, 90, 20).build();
        addRenderableWidget(tabLicBtn);

        // Player list buttons (8 per page)
        int perPage = 8;
        int start = page * perPage;
        for (int i = 0; i < perPage && start + i < uuids.size(); i++) {
            int idx = start + i;
            UUID u = uuids.get(idx);
            String n = names.get(idx);
            Button pb = new Button.Builder(Component.literal(n), b -> selectPlayer(u, n))
                    .bounds(leftX, topY + i * 24, 110, 20).build();
            listButtons.add(pb);
            addRenderableWidget(pb);
        }

        addRenderableWidget(new Button.Builder(Component.literal("<"), b -> {
            if (page > 0) { page--; rebuildWidgets(); }
        }).bounds(leftX, topY + 200, 50, 20).build());

        addRenderableWidget(new Button.Builder(Component.literal(">"), b -> {
            if ((page + 1) * perPage < uuids.size()) { page++; rebuildWidgets(); }
        }).bounds(leftX + 60, topY + 200, 50, 20).build());

        // Passport fields
        String[] pKeys = {"Series","Surname","Name","Patronymic","Gender","BirthDate","BirthPlace","IssuedBy","IssueDate"};
        int fy = 70;
        for (String k : pKeys) {
            EditBox eb = new EditBox(font, cx - 100, fy, 150, 16, Component.literal(k));
            passFields.add(eb);
            addRenderableWidget(eb);
            Button b = new Button.Builder(Component.literal("..."), x -> {}).bounds(cx - 120, fy, 16, 16).build();
            passFieldButtons.add(b);
            addRenderableWidget(b);
            fy += 19;
        }

        // License fields
        String[] lKeys = {"Series","FullName","BirthDate","Categories","IssueDate","ExpiryDate","IssuedBy"};
        fy = 70;
        for (String k : lKeys) {
            EditBox eb = new EditBox(font, cx - 100, fy, 150, 16, Component.literal(k));
            licFields.add(eb);
            addRenderableWidget(eb);
            fy += 22;
        }

        saveBtn = new Button.Builder(Component.literal("Сохранить"), b -> onSave())
                .bounds(cx - 80, height - 35, 160, 20).build();
        addRenderableWidget(saveBtn);

        updateVisibility();
    }

    private void selectPlayer(UUID u, String n) {
        selectedUuid = u;
        selectedName = n;
        pendingOverwrite = false;
        status = "Загрузка...";
        ModNetwork.CHANNEL.sendToServer(new RequestWheelDataPacket(u));
    }

    public void onPlayerDataReceived(UUID target, CompoundTag all) {
        if (selectedUuid == null || !selectedUuid.equals(target)) return;
        CompoundTag p = all.getCompound("Passport");
        if (!p.isEmpty()) {
            passFields.get(0).setValue(p.getString("Series"));
            passFields.get(1).setValue(p.getString("Surname"));
            passFields.get(2).setValue(p.getString("Name"));
            passFields.get(3).setValue(p.getString("Patronymic"));
            passFields.get(4).setValue(p.getString("Gender"));
            passFields.get(5).setValue(p.getString("BirthDate"));
            passFields.get(6).setValue(p.getString("BirthPlace"));
            passFields.get(7).setValue(p.getString("IssuedBy"));
            passFields.get(8).setValue(p.getString("IssueDate"));
        }
        CompoundTag l = all.getCompound("License");
        if (!l.isEmpty()) {
            licFields.get(0).setValue(l.getString("Series"));
            licFields.get(1).setValue(l.getString("FullName"));
            licFields.get(2).setValue(l.getString("BirthDate"));
            licFields.get(3).setValue(l.getString("Categories"));
            licFields.get(4).setValue(l.getString("IssueDate"));
            licFields.get(5).setValue(l.getString("ExpiryDate"));
            licFields.get(6).setValue(l.getString("IssuedBy"));
        }
        status = "Данные загружены: " + selectedName;
    }

    private void updateVisibility() {
        for (int i = 0; i < passFields.size(); i++) {
            passFields.get(i).setVisible(passportTab);
            passFieldButtons.get(i).setVisible(passportTab);
        }
        for (EditBox eb : licFields) eb.setVisible(!passportTab);
        if (tabPassBtn != null) tabPassBtn.active = !passportTab;
        if (tabLicBtn != null) tabLicBtn.active = passportTab;
        if (saveBtn != null) saveBtn.setMessage(Component.literal(pendingOverwrite ? "Перезаписать?" : "Сохранить"));
    }

    private void onSave() {
        if (selectedUuid == null) { status = "Выберите игрока слева"; return; }
        CompoundTag tag = new CompoundTag();
        if (passportTab) {
            tag.putString("Series", passFields.get(0).getValue().trim());
            tag.putString("Surname", passFields.get(1).getValue().trim());
            tag.putString("Name", passFields.get(2).getValue().trim());
            tag.putString("Patronymic", passFields.get(3).getValue().trim());
            tag.putString("Gender", passFields.get(4).getValue().trim());
            tag.putString("BirthDate", passFields.get(5).getValue().trim());
            tag.putString("BirthPlace", passFields.get(6).getValue().trim());
            tag.putString("IssuedBy", passFields.get(7).getValue().trim());
            tag.putString("IssueDate", passFields.get(8).getValue().trim());
        } else {
            tag.putString("Series", licFields.get(0).getValue().trim());
            tag.putString("FullName", licFields.get(1).getValue().trim());
            tag.putString("BirthDate", licFields.get(2).getValue().trim());
            tag.putString("Categories", licFields.get(3).getValue().trim());
            tag.putString("IssueDate", licFields.get(4).getValue().trim());
            tag.putString("ExpiryDate", licFields.get(5).getValue().trim());
            tag.putString("IssuedBy", licFields.get(6).getValue().trim());
        }
        if (!pendingOverwrite) {
            pendingOverwrite = true;
            saveBtn.setMessage(Component.literal("Перезаписать?"));
            return;
        }
        pendingOverwrite = false;
        saveBtn.setMessage(Component.literal("Сохранить"));
        ModNetwork.CHANNEL.sendToServer(new SaveDocumentPacket(selectedUuid, passportTab, tag));
        status = "Отправлено на сервер";
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        g.fill(0, 0, width, height, 0xCC0B192C);
        g.drawString(font, "КПК МВД | Список игроков:", 20, 42, 0xFF4FC3F7);
        g.drawString(font, "Выбран: " + (selectedName.isEmpty() ? "—" : selectedName), width / 2 - 100, 50, 0xFFFFD54F);
        if (!status.isEmpty()) g.drawString(font, status, 20, height - 25, 0xFFAAAAAA);

        // Field labels
        int cx = width / 2;
        String[] pLabels = {"Серия (6 цифр)","Фамилия","Имя","Отчество","Пол (М/Ж)","Дата рожд.","Место рожд.","Кем выдан","Дата выдачи"};
        String[] lLabels = {"Серия/номер","ФИО","Дата рожд.","Категории","Дата выдачи","Действ. до","Кем выдано"};
        if (passportTab) {
            for (int i = 0; i < pLabels.length; i++) g.drawString(font, pLabels[i], cx - 160, 74 + i * 19, 0xFFFFFF);
        } else {
            for (int i = 0; i < lLabels.length; i++) g.drawString(font, lLabels[i], cx - 160, 74 + i * 22, 0xFFFFFF);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}