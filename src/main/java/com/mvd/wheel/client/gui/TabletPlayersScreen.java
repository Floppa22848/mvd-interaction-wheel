package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientSoundHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.UUID;

public class TabletPlayersScreen extends Screen {
    private final List<UUID> uuids;
    private final List<String> names;
    private int page = 0;
    private int panelX, panelY, panelW, panelH;
    private int perPage;

    public TabletPlayersScreen(List<UUID> uuids, List<String> names) {
        super(Component.literal("База данных МВД РФ — Список граждан"));
        this.uuids = uuids;
        this.names = names;
    }

    private int calcPerPage() {
        return Math.max(3, Math.min(10, (panelH - 110) / 22));
    }

    @Override
    protected void init() {
        panelW = Math.min(320, width - 20);
        panelH = height - 20;
        panelX = (width - panelW) / 2;
        panelY = 10;

        perPage = calcPerPage();
        int maxPage = Math.max(0, (uuids.size() - 1) / perPage);
        if (page > maxPage) page = maxPage;

        int btnW = panelW - 40;
        int btnX = panelX + 20;
        int listStartY = panelY + 56;

        int start = page * perPage;
        for (int i = 0; i < perPage && start + i < uuids.size(); i++) {
            final UUID u = uuids.get(start + i);
            final String n = names.get(start + i);
            addRenderableWidget(new StyledButton(btnX, listStartY + i * 22, btnW, 20,
                    Component.literal(n), b -> {
                ClientSoundHelper.playPageTurn();
                Minecraft.getInstance().setScreen(new TabletDocSelectScreen(uuids, names, u, n));
            }));
        }

        int pageBtnY = panelY + panelH - 30;
        addRenderableWidget(new StyledButton(panelX + 20, pageBtnY, 50, 22,
                Component.literal("<"), b -> {
            if (page > 0) {
                page--;
                ClientSoundHelper.playWheelSelect();
                rebuildWidgets();
            }
        }));
        addRenderableWidget(new StyledButton(panelX + panelW - 70, pageBtnY, 50, 22,
                Component.literal(">"), b -> {
            if ((page + 1) * perPage < uuids.size()) {
                page++;
                ClientSoundHelper.playWheelSelect();
                rebuildWidgets();
            }
        }));
        addRenderableWidget(new StyledButton(width / 2 - 50, pageBtnY, 100, 22,
                Component.literal("Закрыть"), b -> {
            ClientSoundHelper.playWheelSelect();
            onClose();
        }));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        UiStyle.drawPanel(g, panelX, panelY, panelW, panelH);

        g.drawCenteredString(font, "База данных МВД РФ", width / 2, panelY + 8, UiStyle.CYAN);
        g.drawCenteredString(font, "Список граждан", width / 2, panelY + 38, UiStyle.TEXT_GRAY);

        int pp = calcPerPage();
        int totalPages = Math.max(1, (uuids.size() + pp - 1) / pp);
        g.drawCenteredString(font, "Страница " + (page + 1) + " / " + totalPages, width / 2, panelY + panelH - 48, UiStyle.TEXT_DIM);

        if (uuids.isEmpty()) {
            g.drawCenteredString(font, "Нет игроков", width / 2, height / 2, UiStyle.TEXT_GRAY);
        }

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}