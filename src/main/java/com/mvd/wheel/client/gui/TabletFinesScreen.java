package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientDocCache;
import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.FinePacket;
import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.RequestWheelDataPacket;
import com.mvd.wheel.utils.DocValidator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.UUID;

public class TabletFinesScreen extends Screen {
    private final List<UUID> uuids;
    private final List<String> names;
    private final UUID targetUuid;
    private final String targetName;

    private CompoundTag playerData;
    private EditBox articleField, amountField, dateField;
    private String errorMsg = "";
    private int panelX, panelY, panelW, panelH;
    private int listStartY;
    private int perPage = 4;
    private int page = 0;

    public TabletFinesScreen(List<UUID> uuids, List<String> names, UUID targetUuid, String targetName) {
        super(Component.literal("База данных МВД РФ — Штрафы"));
        this.uuids = uuids;
        this.names = names;
        this.targetUuid = targetUuid;
        this.targetName = targetName;
    }

    @Override
    protected void init() {
        playerData = ClientDocCache.get(targetUuid);
        ModNetwork.CHANNEL.sendToServer(new RequestWheelDataPacket(targetUuid));

        panelW = Math.min(390, width - 16);
        panelH = height - 16;
        panelX = (width - panelW) / 2;
        panelY = 8;

        int inputRowY = panelY + panelH - 84;
        int inputBoxY = inputRowY + 4;

        int wArticle = Math.min(150, panelW - 180);
        int wAmount = 70;
        int wDate = 76;

        articleField = new EditBox(font, panelX + 12, inputBoxY + 3, wArticle - 8, 12, Component.literal("Статья"));
        articleField.setMaxLength(64);
        articleField.setBordered(false);
        addRenderableWidget(articleField);

        amountField = new EditBox(font, panelX + 16 + wArticle, inputBoxY + 3, wAmount - 8, 12, Component.literal("Сумма"));
        amountField.setMaxLength(10);
        amountField.setBordered(false);
        addRenderableWidget(amountField);

        dateField = new EditBox(font, panelX + 20 + wArticle + wAmount, inputBoxY + 3, wDate - 8, 12, Component.literal("ДД.ММ.ГГГГ"));
        dateField.setMaxLength(10);
        dateField.setBordered(false);
        addRenderableWidget(dateField);

        listStartY = panelY + 52;
        rebuildFinesWidgets();
    }

    private int calcPerPage() {
        int listBottom = panelY + panelH - 96;
        return Math.max(1, Math.min(5, (listBottom - listStartY) / 22));
    }

    private void rebuildFinesWidgets() {
        perPage = calcPerPage();
        ListTag fines = playerData == null ? new ListTag() : playerData.getList("Fines", 10);
        int total = fines.size();
        int maxPage = Math.max(0, (total - 1) / perPage);
        if (page > maxPage) page = maxPage;

        int start = page * perPage;
        for (int i = 0; i < perPage && start + i < total; i++) {
            final int idx = start + i;
            CompoundTag f = fines.getCompound(idx);
            String label = f.getString("Article") + " | " + f.getString("Amount") + "р | " + f.getString("Date")
                    + (f.getBoolean("Paid") ? " §a[оплачен]" : " §c[не оплачен]");
            addRenderableWidget(new StyledButton(panelX + 10, listStartY + i * 22, panelW - 74, 20,
                    Component.literal(label), b -> {
                ModNetwork.CHANNEL.sendToServer(new FinePacket(targetUuid, 1, idx, new CompoundTag()));
                ClientSoundHelper.playWheelSelect();
            }));
            addRenderableWidget(new StyledButton(panelX + panelW - 58, listStartY + i * 22, 46, 20,
                    Component.literal("X"), b -> {
                ModNetwork.CHANNEL.sendToServer(new FinePacket(targetUuid, 2, idx, new CompoundTag()));
                ClientSoundHelper.playError();
            }, true));
        }

        // Row above bottom nav: Выписать
        int writeBtnY = panelY + panelH - 56;
        addRenderableWidget(new StyledButton(width / 2 - 70, writeBtnY, 140, 20,
                Component.literal("Выписать"), b -> addFine()));

        // Bottom nav row: < , Назад , >
        int navY = panelY + panelH - 28;
        addRenderableWidget(new StyledButton(panelX + 10, navY, 44, 20,
                Component.literal("<"), b -> {
            if (page > 0) { page--; ClientSoundHelper.playWheelSelect(); rebuildWidgets(); }
        }));
        addRenderableWidget(new StyledButton(panelX + panelW - 54, navY, 44, 20,
                Component.literal(">"), b -> {
            if ((page + 1) * perPage < total) { page++; ClientSoundHelper.playWheelSelect(); rebuildWidgets(); }
        }));
        addRenderableWidget(new StyledButton(width / 2 - 50, navY, 100, 20,
                Component.literal("Назад"), b -> {
            ClientSoundHelper.playWheelSelect();
            Minecraft.getInstance().setScreen(new TabletDocSelectScreen(uuids, names, targetUuid, targetName));
        }));
    }

    private void addFine() {
        CompoundTag tag = new CompoundTag();
        tag.putString("Article", articleField.getValue().trim());
        tag.putString("Amount", amountField.getValue().trim());
        tag.putString("Date", dateField.getValue().trim());
        tag.putBoolean("Paid", false);
        String err = DocValidator.validateFine(tag);
        if (err != null) {
            errorMsg = err;
            ClientSoundHelper.playError();
            return;
        }
        errorMsg = "";
        ModNetwork.CHANNEL.sendToServer(new FinePacket(targetUuid, 0, 0, tag));
        ClientSoundHelper.playStamp();
        articleField.setValue("");
        amountField.setValue("");
        dateField.setValue("");
    }

    public void onDataReceived(UUID target, CompoundTag data) {
        if (targetUuid.equals(target)) {
            playerData = data;
            rebuildWidgets();
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        UiStyle.drawPanel(g, panelX, panelY, panelW, panelH);

        g.drawCenteredString(font, "База данных МВД РФ", width / 2, panelY + 8, UiStyle.CYAN);
        g.drawCenteredString(font, "Штрафы — " + targetName, width / 2, panelY + 34, UiStyle.TEXT_YELLOW);

        ListTag fines = playerData == null ? new ListTag() : playerData.getList("Fines", 10);
        if (fines.isEmpty()) {
            g.drawCenteredString(font, "Штрафов нет", width / 2, listStartY + 20, UiStyle.TEXT_GRAY);
        }

        int inputRowY = panelY + panelH - 84;
        int wArticle = Math.min(150, panelW - 180);
        int wAmount = 70;
        int wDate = 76;

        g.drawString(font, "Статья", panelX + 12, inputRowY - 8, UiStyle.TEXT_GRAY);
        g.drawString(font, "Сумма", panelX + 16 + wArticle, inputRowY - 8, UiStyle.TEXT_GRAY);
        g.drawString(font, "Дата", panelX + 20 + wArticle + wAmount, inputRowY - 8, UiStyle.TEXT_GRAY);

        UiStyle.drawField(g, panelX + 10, inputRowY + 1, wArticle, 18, articleField.isFocused());
        UiStyle.drawField(g, panelX + 14 + wArticle, inputRowY + 1, wAmount, 18, amountField.isFocused());
        UiStyle.drawField(g, panelX + 18 + wArticle + wAmount, inputRowY + 1, wDate, 18, dateField.isFocused());

        if (!errorMsg.isEmpty()) {
            g.drawCenteredString(font, errorMsg, width / 2, panelY + panelH - 72, UiStyle.TEXT_RED);
        }

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}