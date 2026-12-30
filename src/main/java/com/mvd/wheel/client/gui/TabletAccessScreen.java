package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.BasicAccessListRequestPacket;
import com.mvd.wheel.network.BasicAccessSetPacket;
import com.mvd.wheel.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.UUID;

public class TabletAccessScreen extends Screen {
    private final List<UUID> uuids;
    private final List<String> names;
    private ListTag accessList = new ListTag();
    private UUID selectedUuid = null;
    private String selectedName = "";
    private EditBox passwordField;
    private String errorMsg = "";
    private int panelX, panelY, panelW, panelH;
    private int page = 0;

    public TabletAccessScreen(List<UUID> uuids, List<String> names) {
        super(Component.literal("База данных МВД РФ — Доступ к Базовому КПК"));
        this.uuids = uuids;
        this.names = names;
    }

    private int calcPerPage() {
        int listStart = panelY + 54;
        int listBottom = panelY + panelH - 110;
        return Math.max(2, Math.min(8, (listBottom - listStart) / 22));
    }

    @Override
    protected void init() {
        panelW = Math.min(380, width - 16);
        panelH = height - 16;
        panelX = (width - panelW) / 2;
        panelY = 8;

        ModNetwork.CHANNEL.sendToServer(new BasicAccessListRequestPacket());

        int perPage = calcPerPage();
        int maxPage = Math.max(0, (uuids.size() - 1) / perPage);
        if (page > maxPage) page = maxPage;

        int start = page * perPage;
        int listStartY = panelY + 54;
        int btnW = panelW - 36;
        int btnX = panelX + 18;

        for (int i = 0; i < perPage && start + i < uuids.size(); i++) {
            final UUID u = uuids.get(start + i);
            final String n = names.get(start + i);
            final boolean hasAccess = hasAccessInList(u);
            String label = n + (hasAccess ? " [доступ]" : "");
            addRenderableWidget(new StyledButton(btnX, listStartY + i * 22, btnW, 20,
                    Component.literal(label), b -> {
                selectedUuid = u;
                selectedName = n;
                errorMsg = "";
                ClientSoundHelper.playWheelSelect();
                rebuildWidgets();
            }));
        }

        int inputY = panelY + panelH - 84;
        passwordField = new EditBox(font, panelX + 19, inputY + 3, panelW - 38, 12, Component.literal("Пароль"));
        passwordField.setMaxLength(32);
        passwordField.setBordered(false);
        addRenderableWidget(passwordField);

        int btnY = panelY + panelH - 58;
        addRenderableWidget(new StyledButton(width / 2 - 140, btnY, 130, 20,
                Component.literal("Дать доступ"), b -> grantAccess()));
        addRenderableWidget(new StyledButton(width / 2 + 10, btnY, 130, 20,
                Component.literal("Забрать доступ"), b -> revokeAccess(), true));

        int navY = panelY + panelH - 28;
        addRenderableWidget(new StyledButton(panelX + 10, navY, 44, 20,
                Component.literal("<"), b -> {
            if (page > 0) { page--; ClientSoundHelper.playWheelSelect(); rebuildWidgets(); }
        }));
        addRenderableWidget(new StyledButton(panelX + panelW - 54, navY, 44, 20,
                Component.literal(">"), b -> {
            if ((page + 1) * calcPerPage() < uuids.size()) { page++; ClientSoundHelper.playWheelSelect(); rebuildWidgets(); }
        }));
        addRenderableWidget(new StyledButton(width / 2 - 70, navY, 140, 20,
                Component.literal("Назад"), b -> {
            ClientSoundHelper.playWheelSelect();
            Minecraft.getInstance().setScreen(new TabletPlayersScreen(uuids, names));
        }));
    }

    private boolean hasAccessInList(UUID u) {
        for (int i = 0; i < accessList.size(); i++) {
            CompoundTag t = accessList.getCompound(i);
            if (t.hasUUID("UUID") && t.getUUID("UUID").equals(u)) return t.getBoolean("Granted");
        }
        return false;
    }

    private void grantAccess() {
        if (selectedUuid == null) { errorMsg = "Выберите игрока"; ClientSoundHelper.playError(); return; }
        String pw = passwordField.getValue().trim();
        if (pw.length() < 4) { errorMsg = "Пароль минимум 4 символа"; ClientSoundHelper.playError(); return; }
        errorMsg = "";
        ModNetwork.CHANNEL.sendToServer(new BasicAccessSetPacket(selectedUuid, selectedName, pw, 0));
        ClientSoundHelper.playStamp();
        passwordField.setValue("");
    }

    private void revokeAccess() {
        if (selectedUuid == null) { errorMsg = "Выберите игрока"; ClientSoundHelper.playError(); return; }
        errorMsg = "";
        ModNetwork.CHANNEL.sendToServer(new BasicAccessSetPacket(selectedUuid, selectedName, "", 1));
        ClientSoundHelper.playWheelSelect();
    }

    public void onAccessListReceived(ListTag list) {
        this.accessList = list == null ? new ListTag() : list;
        rebuildWidgets();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        UiStyle.drawPanel(g, panelX, panelY, panelW, panelH);

        g.drawCenteredString(font, "База данных МВД РФ", width / 2, panelY + 8, UiStyle.CYAN);
        g.drawCenteredString(font, "Доступ к Базовому КПК", width / 2, panelY + 34, UiStyle.TEXT_YELLOW);

        int listStartY = panelY + 54;
        if (uuids.isEmpty()) {
            g.drawCenteredString(font, "Нет игроков", width / 2, listStartY + 20, UiStyle.TEXT_GRAY);
        }

        int perPage = calcPerPage();
        int totalPages = Math.max(1, (uuids.size() + perPage - 1) / perPage);
        g.drawString(font, "Стр. " + (page + 1) + "/" + totalPages,
                panelX + panelW - 72, panelY + 34, UiStyle.TEXT_DIM);

        int granted = 0;
        for (int i = 0; i < accessList.size(); i++) {
            if (accessList.getCompound(i).getBoolean("Granted")) granted++;
        }
        g.drawString(font, "Выдано доступов: " + granted, panelX + 14, panelY + panelH - 104, UiStyle.TEXT_DIM);

        if (!selectedName.isEmpty()) {
            g.drawCenteredString(font, "Выбран: " + selectedName, width / 2, panelY + panelH - 104, UiStyle.TEXT_WHITE);
        }

        int inputY = panelY + panelH - 84;
        g.drawString(font, "Пароль (мин 4 символа):", panelX + 14, inputY - 10, UiStyle.TEXT_GRAY);
        UiStyle.drawField(g, panelX + 14, inputY, panelW - 28, 18, passwordField.isFocused());

        if (!errorMsg.isEmpty()) {
            g.drawCenteredString(font, errorMsg, width / 2, panelY + panelH - 44, UiStyle.TEXT_RED);
        }

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}