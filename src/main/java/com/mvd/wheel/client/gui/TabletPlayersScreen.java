package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientSoundHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.UUID;

public class TabletPlayersScreen extends Screen {
    private final List<UUID> uuids;
    private final List<String> names;
    private int page = 0;

    public TabletPlayersScreen(List<UUID> uuids, List<String> names) {
        super(Component.literal("КПК МВД — Список игроков"));
        this.uuids = uuids;
        this.names = names;
    }

    private int getPerPage() {
        return Math.max(4, Math.min(8, (height - 110) / 24));
    }

    @Override
    protected void init() {
        int perPage = getPerPage();
        int maxPage = Math.max(0, (uuids.size() - 1) / perPage);
        if (page > maxPage) page = maxPage;

        int btnW = Math.min(220, width - 40);
        int cx = width / 2;
        int startY = height / 2 - (perPage * 24) / 2 + 10;

        int start = page * perPage;
        for (int i = 0; i < perPage && start + i < uuids.size(); i++) {
            UUID u = uuids.get(start + i);
            String n = names.get(start + i);
            addRenderableWidget(new Button.Builder(Component.literal(n), b -> {
                ClientSoundHelper.playPageTurn();
                Minecraft.getInstance().setScreen(new TabletDocSelectScreen(uuids, names, u, n));
            }).bounds(cx - btnW / 2, startY + i * 24, btnW, 20).build());
        }

        // Pagination
        addRenderableWidget(new Button.Builder(Component.literal("<"), b -> {
            if (page > 0) {
                page--;
                ClientSoundHelper.playWheelSelect();
                rebuildWidgets();
            }
        }).bounds(cx - 90, height - 40, 40, 20).build());

        addRenderableWidget(new Button.Builder(Component.literal(">"), b -> {
            if ((page + 1) * perPage < uuids.size()) {
                page++;
                ClientSoundHelper.playWheelSelect();
                rebuildWidgets();
            }
        }).bounds(cx + 50, height - 40, 40, 20).build());

        addRenderableWidget(new Button.Builder(Component.literal("Закрыть"), b -> {
            ClientSoundHelper.playWheelSelect();
            onClose();
        }).bounds(cx - 40, height - 40, 80, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int panelW = Math.min(300, width - 20);
        int panelH = height - 20;
        int px = (width - panelW) / 2;
        int py = 10;

        g.fill(px, py, px + panelW, py + panelH, 0xCC0B192C);
        g.fill(px, py, px + panelW, py + 24, 0xEE12304A);
        g.drawCenteredString(font, "КПК МВД — База граждан", width / 2, py + 8, 0xFF4FC3F7);

        int perPage = getPerPage();
        int totalPages = Math.max(1, (uuids.size() + perPage - 1) / perPage);
        g.drawCenteredString(font, "Страница " + (page + 1) + " / " + totalPages, width / 2, height - 54, 0xFFAAAAAA);

        if (uuids.isEmpty()) {
            g.drawCenteredString(font, "Нет игроков", width / 2, height / 2, 0xFFAAAAAA);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}