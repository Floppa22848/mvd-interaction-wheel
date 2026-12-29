package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.WantedActionPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.UUID;

public class TabletWantedAddScreen extends Screen {
    private final List<UUID> uuids;
    private final List<String> names;
    private EditBox reasonField;
    private String errorMsg = "";
    private String savedReason = "";
    private int page = 0;
    private int panelX, panelY, panelW, panelH;

    public TabletWantedAddScreen(List<UUID> uuids, List<String> names) {
        super(Component.literal("База данных МВД РФ — Добавить в розыск"));
        this.uuids = uuids;
        this.names = names;
    }

    private int calcPerPage() {
        int listStart = panelY + 86;
        int listBottom = panelY + panelH - 54;
        return Math.max(1, Math.min(8, (listBottom - listStart) / 22));
    }

    @Override
    protected void init() {
        panelW = Math.min(360, width - 16);
        panelH = height - 16;
        panelX = (width - panelW) / 2;
        panelY = 8;

        reasonField = new EditBox(font, panelX + 19, panelY + 46 + 3, panelW - 38, 12, Component.literal("Причина"));
        reasonField.setMaxLength(80);
        reasonField.setBordered(false);
        reasonField.setValue(savedReason);
        addRenderableWidget(reasonField);

        int perPage = calcPerPage();
        int maxPage = Math.max(0, (uuids.size() - 1) / perPage);
        if (page > maxPage) page = maxPage;

        int start = page * perPage;
        int listStartY = panelY + 86;
        int btnW = panelW - 36;
        int btnX = panelX + 18;
        for (int i = 0; i < perPage && start + i < uuids.size(); i++) {
            final UUID u = uuids.get(start + i);
            final String n = names.get(start + i);
            addRenderableWidget(new StyledButton(btnX, listStartY + i * 22, btnW, 20,
                    Component.literal(n), b -> addWanted(u, n)));
        }

        int navY = panelY + panelH - 28;
        addRenderableWidget(new StyledButton(panelX + 10, navY, 44, 20,
                Component.literal("<"), b -> {
            if (page > 0) {
                savedReason = reasonField.getValue();
                page--;
                ClientSoundHelper.playWheelSelect();
                rebuildWidgets();
            }
        }));
        addRenderableWidget(new StyledButton(panelX + panelW - 54, navY, 44, 20,
                Component.literal(">"), b -> {
            if ((page + 1) * calcPerPage() < uuids.size()) {
                savedReason = reasonField.getValue();
                page++;
                ClientSoundHelper.playWheelSelect();
                rebuildWidgets();
            }
        }));
        addRenderableWidget(new StyledButton(width / 2 - 50, navY, 100, 20,
                Component.literal("Назад"), b -> {
            ClientSoundHelper.playWheelSelect();
            Minecraft.getInstance().setScreen(new TabletWantedScreen(uuids, names));
        }));
    }

    private void addWanted(UUID u, String n) {
        String reason = reasonField.getValue().trim();
        if (reason.isEmpty()) {
            errorMsg = "Укажите причину розыска";
            ClientSoundHelper.playError();
            return;
        }
        errorMsg = "";
        ModNetwork.CHANNEL.sendToServer(new WantedActionPacket(u, n, reason, 0));
        ClientSoundHelper.playStamp();
        Minecraft.getInstance().setScreen(new TabletWantedScreen(uuids, names));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        UiStyle.drawPanel(g, panelX, panelY, panelW, panelH);

        g.drawCenteredString(font, "База данных МВД РФ", width / 2, panelY + 8, UiStyle.CYAN);
        g.drawString(font, "Причина розыска:", panelX + 14, panelY + 34, UiStyle.TEXT_GRAY);
        UiStyle.drawField(g, panelX + 14, panelY + 46, panelW - 28, 18, reasonField.isFocused());
        g.drawString(font, "Выберите игрока:", panelX + 14, panelY + 72, UiStyle.TEXT_GRAY);

        int pp = calcPerPage();
        int totalPages = Math.max(1, (uuids.size() + pp - 1) / pp);
        g.drawString(font, "Стр. " + (page + 1) + "/" + totalPages, panelX + panelW - 72, panelY + 72, UiStyle.TEXT_DIM);

        if (!errorMsg.isEmpty()) {
            g.drawCenteredString(font, errorMsg, width / 2, panelY + panelH - 44, UiStyle.TEXT_RED);
        }

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}