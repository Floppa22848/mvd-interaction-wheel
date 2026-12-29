package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientSoundHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class TabletPlayersScreen extends Screen {
    private final List<UUID> allUuids;
    private final List<String> allNames;
    private List<UUID> uuids;
    private List<String> names;
    private int page = 0;
    private int panelX, panelY, panelW, panelH;
    private EditBox searchField;
    private String filter = "";
    private final List<StyledButton> playerButtons = new ArrayList<>();

    public TabletPlayersScreen(List<UUID> uuids, List<String> names) {
        super(Component.literal("База данных МВД РФ — Список граждан"));
        this.allUuids = uuids;
        this.allNames = names;
        this.uuids = new ArrayList<>(uuids);
        this.names = new ArrayList<>(names);
    }

    private int calcPerPage() {
        int listStart = panelY + 92;
        int listBottom = panelY + panelH - 38;
        return Math.max(2, Math.min(10, (listBottom - listStart) / 22));
    }

    @Override
    protected void init() {
        panelW = Math.min(340, width - 16);
        panelH = height - 16;
        panelX = (width - panelW) / 2;
        panelY = 8;
        playerButtons.clear();

        addRenderableWidget(new StyledButton(width / 2 - 70, panelY + 30, 140, 18,
                Component.literal("РОЗЫСК"), b -> {
            ClientSoundHelper.playWheelSelect();
            Minecraft.getInstance().setScreen(new TabletWantedScreen(allUuids, allNames));
        }));

        searchField = new EditBox(font, panelX + 18, panelY + 64 + 3, panelW - 36, 12,
                Component.literal("Поиск по нику..."));
        searchField.setMaxLength(32);
        searchField.setBordered(false);
        searchField.setValue(filter);
        searchField.setResponder(val -> {
            filter = val;
            applyFilter();
            page = 0;
            updatePlayerButtons();
        });
        addRenderableWidget(searchField);

        int pageBtnY = panelY + panelH - 28;
        addRenderableWidget(new StyledButton(panelX + 16, pageBtnY, 44, 20,
                Component.literal("<"), b -> {
            if (page > 0) {
                page--;
                ClientSoundHelper.playWheelSelect();
                updatePlayerButtons();
            }
        }));
        addRenderableWidget(new StyledButton(panelX + panelW - 60, pageBtnY, 44, 20,
                Component.literal(">"), b -> {
            if ((page + 1) * calcPerPage() < uuids.size()) {
                page++;
                ClientSoundHelper.playWheelSelect();
                updatePlayerButtons();
            }
        }));
        addRenderableWidget(new StyledButton(width / 2 - 44, pageBtnY, 88, 20,
                Component.literal("Закрыть"), b -> {
            ClientSoundHelper.playWheelSelect();
            onClose();
        }));

        updatePlayerButtons();
    }

    private void updatePlayerButtons() {
        for (StyledButton b : playerButtons) {
            removeWidget(b);
        }
        playerButtons.clear();

        int perPage = calcPerPage();
        int maxPage = Math.max(0, (uuids.size() - 1) / perPage);
        if (page > maxPage) page = maxPage;

        int start = page * perPage;
        int btnW = panelW - 36;
        int btnX = panelX + 18;
        int listStartY = panelY + 92;

        for (int i = 0; i < perPage && start + i < uuids.size(); i++) {
            final UUID u = uuids.get(start + i);
            final String n = names.get(start + i);
            StyledButton b = new StyledButton(btnX, listStartY + i * 22, btnW, 20,
                    Component.literal(n), btn -> {
                ClientSoundHelper.playPageTurn();
                Minecraft.getInstance().setScreen(new TabletDocSelectScreen(allUuids, allNames, u, n));
            });
            playerButtons.add(b);
            addRenderableWidget(b);
        }
    }

    private void applyFilter() {
        if (filter == null || filter.trim().isEmpty()) {
            uuids = new ArrayList<>(allUuids);
            names = new ArrayList<>(allNames);
            return;
        }
        String f = filter.trim().toLowerCase(Locale.ROOT);
        List<UUID> fu = new ArrayList<>();
        List<String> fn = new ArrayList<>();
        for (int i = 0; i < allUuids.size(); i++) {
            if (allNames.get(i).toLowerCase(Locale.ROOT).contains(f)) {
                fu.add(allUuids.get(i));
                fn.add(allNames.get(i));
            }
        }
        uuids = fu;
        names = fn;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        UiStyle.drawPanel(g, panelX, panelY, panelW, panelH);

        g.drawCenteredString(font, "База данных МВД РФ", width / 2, panelY + 8, UiStyle.CYAN);
        g.drawString(font, "Поиск:", panelX + 14, panelY + 54, UiStyle.TEXT_DIM);
        UiStyle.drawField(g, panelX + 14, panelY + 64, panelW - 28, 18, searchField.isFocused());

        int pp = calcPerPage();
        int totalPages = Math.max(1, (uuids.size() + pp - 1) / pp);
        g.drawString(font, "Стр. " + (page + 1) + "/" + totalPages,
                panelX + panelW - 72, panelY + 54, UiStyle.TEXT_DIM);

        if (uuids.isEmpty()) {
            g.drawCenteredString(font, "Никого не найдено", width / 2, height / 2, UiStyle.TEXT_GRAY);
        }

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}