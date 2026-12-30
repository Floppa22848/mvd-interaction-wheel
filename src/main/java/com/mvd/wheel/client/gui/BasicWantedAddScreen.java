package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.RequestBasicPlayersPacket;
import com.mvd.wheel.network.WantedActionPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BasicWantedAddScreen extends Screen {
    private final String rank;
    private List<UUID> uuids = new ArrayList<>();
    private List<String> names = new ArrayList<>();
    private EditBox reasonField;
    private String error = "";
    private String savedReason = "";
    private int page = 0;
    private int panelX, panelY, panelW, panelH;
    private boolean requested = false;

    public BasicWantedAddScreen(String rank) {
        super(Component.literal("Добавить в розыск"));
        this.rank = rank == null ? "1" : rank;
    }

    private int calcPerPage() {
        int listStart = panelY + 84;
        int listBottom = panelY + panelH - 52;
        return Math.max(1, Math.min(7, (listBottom - listStart) / 22));
    }

    @Override
    protected void init() {
        panelW = Math.min(350, width - 16);
        panelH = height - 16;
        panelX = (width - panelW) / 2;
        panelY = 8;

        if (!requested) {
            requested = true;
            ModNetwork.CHANNEL.sendToServer(new RequestBasicPlayersPacket());
        }

        reasonField = new EditBox(font, panelX + 16, panelY + 46, panelW - 32, 12, Component.literal("Причина"));
        reasonField.setMaxLength(80);
        reasonField.setBordered(false);
        reasonField.setValue(savedReason);
        addRenderableWidget(reasonField);

        int perPage = calcPerPage();
        int maxPage = Math.max(0, (uuids.size() - 1) / perPage);
        if (page > maxPage) page = maxPage;

        int start = page * perPage;
        int listStartY = panelY + 84;
        int btnW = panelW - 32;
        int btnX = panelX + 16;
        for (int i = 0; i < perPage && start + i < uuids.size(); i++) {
            final UUID u = uuids.get(start + i);
            final String n = names.get(start + i);
            addRenderableWidget(new StyledButton(btnX, listStartY + i * 22, btnW, 20,
                    Component.literal(n), b -> addWanted(u, n)));
        }

        int navY = panelY + panelH - 26;
        addRenderableWidget(new StyledButton(panelX + 10, navY, 42, 20,
                Component.literal("<"), b -> {
            if (page > 0) { savedReason = reasonField.getValue(); page--; ClientSoundHelper.playWheelSelect(); rebuildWidgets(); }
        }));
        addRenderableWidget(new StyledButton(panelX + panelW - 52, navY, 42, 20,
                Component.literal(">"), b -> {
            if ((page + 1) * calcPerPage() < uuids.size()) { savedReason = reasonField.getValue(); page++; ClientSoundHelper.playWheelSelect(); rebuildWidgets(); }
        }));
        addRenderableWidget(new StyledButton(width / 2 - 50, navY, 100, 20,
                Component.literal("Назад"), b -> {
            ClientSoundHelper.playWheelSelect();
            Minecraft.getInstance().setScreen(new BasicWantedManageScreen(rank));
        }));
    }

    public void onPlayers(List<UUID> u, List<String> n) {
        this.uuids = u == null ? new ArrayList<>() : u;
        this.names = n == null ? new ArrayList<>() : n;
        rebuildWidgets();
    }

    private void addWanted(UUID u, String n) {
        String reason = reasonField.getValue().trim();
        if (reason.isEmpty()) {
            error = "Укажите причину розыска";
            ClientSoundHelper.playError();
            return;
        }
        error = "";
        ModNetwork.CHANNEL.sendToServer(new WantedActionPacket(u, n, reason, 0));
        ClientSoundHelper.playStamp();
        Minecraft.getInstance().setScreen(new BasicWantedManageScreen(rank));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        UiStyle.drawPanel(g, panelX, panelY, panelW, panelH);
        g.drawCenteredString(font, "Добавить в розыск", width / 2, panelY + 8, UiStyle.CYAN);
        g.drawString(font, "Причина:", panelX + 14, panelY + 34, UiStyle.TEXT_GRAY);
        UiStyle.drawField(g, panelX + 14, panelY + 44, panelW - 28, 16, reasonField.isFocused());
        g.drawString(font, "Выберите игрока:", panelX + 14, panelY + 70, UiStyle.TEXT_GRAY);
        int pp = calcPerPage();
        int totalPages = Math.max(1, (uuids.size() + pp - 1) / pp);
        g.drawString(font, "Стр. " + (page + 1) + "/" + totalPages, panelX + panelW - 72, panelY + 70, UiStyle.TEXT_DIM);
        if (!error.isEmpty()) g.drawCenteredString(font, error, width / 2, panelY + panelH - 44, UiStyle.TEXT_RED);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}