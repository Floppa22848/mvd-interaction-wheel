package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.HistoryRequestPacket;
import com.mvd.wheel.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.UUID;

public class TabletHistoryScreen extends Screen {
    private final List<UUID> uuids; private final List<String> names;
    private ListTag history = new ListTag();
    private int page = 0; private boolean requested = false;
    private int panelX, panelY, panelW, panelH;

    public TabletHistoryScreen(List<UUID> uuids, List<String> names) {
        super(Component.literal("База данных правительственного уровня — История"));
        this.uuids = uuids; this.names = names;
    }
    private int calcPerPage() { return Math.max(1, Math.min(10, (panelH - 90) / 18)); }
    @Override protected void init() {
        panelW = Math.min(400, width - 16); panelH = height - 16; panelX = (width - panelW) / 2; panelY = 8;
        if (!requested) { requested = true; ModNetwork.CHANNEL.sendToServer(new HistoryRequestPacket()); }
        int navY = panelY + panelH - 28;
        addRenderableWidget(new StyledButton(panelX + 10, navY, 44, 20, Component.literal("<"), b -> { if (page > 0) { page--; ClientSoundHelper.playWheelSelect(); rebuildWidgets(); } }));
        addRenderableWidget(new StyledButton(panelX + panelW - 54, navY, 44, 20, Component.literal(">"), b -> { if ((page + 1) * calcPerPage() < history.size()) { page++; ClientSoundHelper.playWheelSelect(); rebuildWidgets(); } }));
        addRenderableWidget(new StyledButton(width / 2 - 60, navY, 120, 20, Component.literal("Назад"), b -> { ClientSoundHelper.playWheelSelect(); Minecraft.getInstance().setScreen(new TabletPlayersScreen(uuids, names)); }));
    }
    public void onHistoryReceived(ListTag list) { this.history = list == null ? new ListTag() : list; page = 0; rebuildWidgets(); }
    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g); UiStyle.drawPanel(g, panelX, panelY, panelW, panelH);
        g.drawCenteredString(font, "База данных правительственного уровня", width / 2, panelY + 8, UiStyle.CYAN);
        g.drawCenteredString(font, "История операций", width / 2, panelY + 36, UiStyle.TEXT_YELLOW);
        int pp = calcPerPage(); int totalPages = Math.max(1, (history.size() + pp - 1) / pp);
        g.drawString(font, "Стр. " + (page + 1) + "/" + totalPages, panelX + panelW - 72, panelY + 36, UiStyle.TEXT_DIM);
        if (history.isEmpty()) g.drawCenteredString(font, "История пуста", width / 2, height / 2, UiStyle.TEXT_GRAY);
        else {
            int start = page * pp; int y = panelY + 54; int maxW = panelW - 24;
            for (int i = 0; i < pp && start + i < history.size(); i++) {
                CompoundTag h = history.getCompound(start + i);
                String line = h.getString("Date") + " | " + h.getString("ActorName") + " -> " + h.getString("TargetName") + " | " + h.getString("Action") + " " + h.getString("Details");
                g.drawString(font, font.plainSubstrByWidth(line, maxW), panelX + 12, y, UiStyle.TEXT_WHITE);
                y += 18;
            }
        }
        super.render(g, mouseX, mouseY, partialTick);
    }
    @Override public boolean isPauseScreen() { return false; }
}