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
    private final Screen returnTo;

    private CompoundTag playerData;
    private EditBox articleField, amountField, dateField;
    private String errorMsg = "";
    private int panelX, panelY, panelW, panelH;
    private int listStartY;
    private int perPage = 4;
    private int page = 0;
    private boolean requested = false;

    private int fx1, fx2, fx3, fw1, fw2, fw3, inputBoxY;
    private String tempArticle = "", tempAmount = "", tempDate = "";

    public TabletFinesScreen(List<UUID> uuids, List<String> names, UUID targetUuid, String targetName) {
        this(uuids, names, targetUuid, targetName, null);
    }

    public TabletFinesScreen(List<UUID> uuids, List<String> names, UUID targetUuid, String targetName, Screen returnTo) {
        super(Component.literal("База данных МВД РФ — Штрафы"));
        this.uuids = uuids;
        this.names = names;
        this.targetUuid = targetUuid;
        this.targetName = targetName;
        this.returnTo = returnTo;
    }

    private void computeRects() {
        int innerX = panelX + 10;
        int innerW = panelW - 20;
        int gap = 6;
        int usable = innerW - gap * 2;
        fw1 = (int) (usable * 0.44);
        fw2 = (int) (usable * 0.24);
        fw3 = usable - fw1 - fw2;
        fx1 = innerX;
        fx2 = fx1 + fw1 + gap;
        fx3 = fx2 + fw2 + gap;
        inputBoxY = panelY + panelH - 92;
    }

    private void captureInputs() {
        if (articleField != null) tempArticle = articleField.getValue();
        if (amountField != null) tempAmount = amountField.getValue();
        if (dateField != null) tempDate = dateField.getValue();
    }

    @Override
    protected void init() {
        playerData = ClientDocCache.get(targetUuid);
        panelW = Math.min(420, width - 16);
        panelH = height - 16;
        panelX = (width - panelW) / 2;
        panelY = 8;
        computeRects();
        listStartY = panelY + 52;

        articleField = new EditBox(font, fx1 + 5, inputBoxY + 3, fw1 - 10, 12, Component.literal("Статья"));
        articleField.setMaxLength(64);
        articleField.setBordered(false);
        articleField.setValue(tempArticle);
        addRenderableWidget(articleField);

        amountField = new EditBox(font, fx2 + 5, inputBoxY + 3, fw2 - 10, 12, Component.literal("Сумма"));
        amountField.setMaxLength(10);
        amountField.setBordered(false);
        amountField.setValue(tempAmount);
        addRenderableWidget(amountField);

        dateField = new EditBox(font, fx3 + 5, inputBoxY + 3, fw3 - 10, 12, Component.literal("ДД.ММ.ГГГГ"));
        dateField.setMaxLength(10);
        dateField.setBordered(false);
        dateField.setValue(tempDate);
        addRenderableWidget(dateField);

        if (!requested) {
            requested = true;
            ModNetwork.CHANNEL.sendToServer(new RequestWheelDataPacket(targetUuid));
        }

        rebuildFinesWidgets();
    }

    private int calcPerPage() {
        int listBottom = inputBoxY - 30;
        return Math.max(1, Math.min(5, (listBottom - listStartY) / 22));
    }

    private void rebuildFinesWidgets() {
        perPage = calcPerPage();
        ListTag fines = playerData == null ? new ListTag() : playerData.getList("Fines", 10);
        int total = fines.size();
        int maxPage = Math.max(0, (total - 1) / perPage);
        if (page > maxPage) page = maxPage;

        int start = page * perPage;
        int btnW = panelW - 74;
        for (int i = 0; i < perPage && start + i < total; i++) {
            final int idx = start + i;
            CompoundTag f = fines.getCompound(idx);
            String label = f.getString("Article") + " | " + f.getString("Amount") + "р | " + f.getString("Date")
                    + (f.getBoolean("Paid") ? " [оплачен]" : " [не оплачен]");
            label = font.plainSubstrByWidth(label, btnW - 8);
            addRenderableWidget(new StyledButton(panelX + 10, listStartY + i * 22, btnW, 20,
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

        int writeBtnY = panelY + panelH - 56;
        addRenderableWidget(new StyledButton(width / 2 - 70, writeBtnY, 140, 20,
                Component.literal("Выписать"), b -> addFine()));

        int navY = panelY + panelH - 28;
        addRenderableWidget(new StyledButton(panelX + 10, navY, 44, 20,
                Component.literal("<"), b -> {
            if (page > 0) {
                captureInputs();
                page--;
                ClientSoundHelper.playWheelSelect();
                rebuildWidgets();
            }
        }));
        addRenderableWidget(new StyledButton(panelX + panelW - 54, navY, 44, 20,
                Component.literal(">"), b -> {
            if ((page + 1) * calcPerPage() < total) {
                captureInputs();
                page++;
                ClientSoundHelper.playWheelSelect();
                rebuildWidgets();
            }
        }));
        addRenderableWidget(new StyledButton(width / 2 - 50, navY, 100, 20,
                Component.literal("Назад"), b -> {
            ClientSoundHelper.playWheelSelect();
            if (returnTo != null) Minecraft.getInstance().setScreen(returnTo);
            else Minecraft.getInstance().setScreen(new TabletDocSelectScreen(uuids, names, targetUuid, targetName));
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
        tempArticle = ""; tempAmount = ""; tempDate = "";
    }

    public void onDataReceived(UUID target, CompoundTag data) {
        if (targetUuid.equals(target)) {
            captureInputs();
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

        g.drawString(font, "Статья", fx1, inputBoxY - 10, UiStyle.TEXT_GRAY);
        g.drawString(font, "Сумма", fx2, inputBoxY - 10, UiStyle.TEXT_GRAY);
        g.drawString(font, "Дата", fx3, inputBoxY - 10, UiStyle.TEXT_GRAY);

        UiStyle.drawField(g, fx1, inputBoxY, fw1, 18, articleField.isFocused());
        UiStyle.drawField(g, fx2, inputBoxY, fw2, 18, amountField.isFocused());
        UiStyle.drawField(g, fx3, inputBoxY, fw3, 18, dateField.isFocused());

        if (!errorMsg.isEmpty()) {
            g.drawCenteredString(font, errorMsg, width / 2, panelY + panelH - 68, UiStyle.TEXT_RED);
        }

        int pp = calcPerPage();
        int totalPages = Math.max(1, (fines.size() + pp - 1) / pp);
        g.drawString(font, "Стр. " + (page + 1) + "/" + totalPages, panelX + panelW - 72, panelY + 34, UiStyle.TEXT_DIM);

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}