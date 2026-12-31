package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientAccessHandler;
import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.RequestBasicPlayersPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class BasicPlayersScreen extends Screen {
    private final int mode;
    private final String rank;
    private final List<UUID> allUuids;
    private final List<String> allNames;
    private List<UUID> uuids;
    private List<String> names;
    private int page = 0;
    private int panelX, panelY, panelW, panelH;
    private EditBox searchField;
    private String filter = "";
    private final List<StyledButton> playerButtons = new ArrayList<>();
    private boolean requested = false;

    public BasicPlayersScreen(int mode, String rank) {
        super(Component.literal("Базовый КПК — Список игроков"));
        this.mode = mode;
        this.rank = rank == null ? "1" : rank;
        ClientAccessHandler.currentBasicRank = this.rank;
        this.allUuids = new ArrayList<>();
        this.allNames = new ArrayList<>();
        this.uuids = new ArrayList<>();
        this.names = new ArrayList<>();
        this.requested = false;
    }

    public BasicPlayersScreen(List<UUID> uuids, List<String> names) {
        super(Component.literal("Базовый КПК — Список игроков"));
        this.mode = 0;
        this.rank = ClientAccessHandler.currentBasicRank == null ? "1" : ClientAccessHandler.currentBasicRank;
        this.allUuids = uuids == null ? new ArrayList<>() : new ArrayList<>(uuids);
        this.allNames = names == null ? new ArrayList<>() : new ArrayList<>(names);
        this.uuids = new ArrayList<>(this.allUuids);
        this.names = new ArrayList<>(this.allNames);
        this.requested = true;
    }

    public void onPlayers(List<UUID> uuids, List<String> names) {
        this.allUuids.clear();
        this.allNames.clear();
        if (uuids != null) this.allUuids.addAll(uuids);
        if (names != null) this.allNames.addAll(names);
        applyFilter();
        page = 0;
        rebuildWidgets();
    }

    private int calcPerPage() {
        int listStart = panelY + 74;
        int listBottom = panelY + panelH - 36;
        return Math.max(2, Math.min(9, (listBottom - listStart) / 22));
    }

    @Override
    protected void init() {
        panelW = Math.min(340, width - 16);
        panelH = height - 16;
        panelX = (width - panelW) / 2;
        panelY = 8;
        playerButtons.clear();

        if (!requested && allUuids.isEmpty()) {
            requested = true;
            ModNetwork.CHANNEL.sendToServer(new RequestBasicPlayersPacket());
        }

        searchField = new EditBox(font, panelX + 16, panelY + 48 + 3, panelW - 32, 12,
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

        int navY = panelY + panelH - 28;
        addRenderableWidget(new StyledButton(panelX + 12, navY, 42, 20,
                Component.literal("<"), b -> {
            if (page > 0) { page--; ClientSoundHelper.playWheelSelect(); updatePlayerButtons(); }
        }));
        addRenderableWidget(new StyledButton(panelX + panelW - 54, navY, 42, 20,
                Component.literal(">"), b -> {
            if ((page + 1) * calcPerPage() < uuids.size()) { page++; ClientSoundHelper.playWheelSelect(); updatePlayerButtons(); }
        }));
        addRenderableWidget(new StyledButton(width / 2 - 48, navY, 96, 20,
                Component.literal("Назад"), b -> {
            ClientSoundHelper.playWheelSelect();
            Minecraft.getInstance().setScreen(new BasicTabletMainScreen(rank));
        }));

        updatePlayerButtons();
    }

    private void updatePlayerButtons() {
        for (StyledButton b : playerButtons) removeWidget(b);
        playerButtons.clear();
        int perPage = calcPerPage();
        int maxPage = Math.max(0, (uuids.size() - 1) / perPage);
        if (page > maxPage) page = maxPage;

        int start = page * perPage;
        int btnW = panelW - 32;
        int btnX = panelX + 16;
        int listStartY = panelY + 74;

        for (int i = 0; i < perPage && start + i < uuids.size(); i++) {
            final UUID u = uuids.get(start + i);
            final String n = names.get(start + i);
            StyledButton b = new StyledButton(btnX, listStartY + i * 22, btnW, 20,
                    Component.literal(n), btn -> {
                ClientSoundHelper.playPageTurn();
                Minecraft.getInstance().setScreen(new BasicPlayerScreen(allUuids, allNames, u, n, rank));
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
        g.drawCenteredString(font, "Список игроков", width / 2, panelY + 8, UiStyle.CYAN);
        g.drawString(font, "Поиск:", panelX + 14, panelY + 40, UiStyle.TEXT_DIM);
        UiStyle.drawField(g, panelX + 14, panelY + 48, panelW - 28, 18, searchField.isFocused());

        int pp = calcPerPage();
        int totalPages = Math.max(1, (uuids.size() + pp - 1) / pp);
        g.drawString(font, "Стр. " + (page + 1) + "/" + totalPages, panelX + panelW - 72, panelY + 40, UiStyle.TEXT_DIM);
        if (uuids.isEmpty()) {
            g.drawCenteredString(font, "Игроков нет", width / 2, height / 2, UiStyle.TEXT_GRAY);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}