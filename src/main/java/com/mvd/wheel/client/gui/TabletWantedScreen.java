package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.WantedActionPacket;
import com.mvd.wheel.network.WantedListRequestPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.UUID;

public class TabletWantedScreen extends Screen {
    private final List<UUID> uuids;
    private final List<String> names;
    private ListTag wanted = new ListTag();
    private int page = 0;
    private int panelX, panelY, panelW, panelH;
    private boolean requested = false;

    public TabletWantedScreen(List<UUID> uuids, List<String> names) {
        super(Component.literal("База данных МВД РФ — Розыск"));
        this.uuids = uuids;
        this.names = names;
    }

    private int calcPerPage() {
        int listStart = panelY + 54;
        int listBottom = panelY + panelH - 62;
        return Math.max(1, Math.min(8, (listBottom - listStart) / 22));
    }

    @Override
    protected void init() {
        panelW = Math.min(360, width - 16);
        panelH = height - 16;
        panelX = (width - panelW) / 2;
        panelY = 8;

        if (!requested) {
            requested = true;
            ModNetwork.CHANNEL.sendToServer(new WantedListRequestPacket());
        }

        int perPage = calcPerPage();
        int total = wanted.size();
        int maxPage = Math.max(0, (total - 1) / perPage);
        if (page > maxPage) page = maxPage;

        int start = page * perPage;
        int listStartY = panelY + 54;
        for (int i = 0; i < perPage && start + i < total; i++) {
            final int idx = start + i;
            CompoundTag f = wanted.getCompound(idx);
            final UUID u = f.hasUUID("UUID") ? f.getUUID("UUID") : null;
            addRenderableWidget(new StyledButton(panelX + panelW - 64, listStartY + i * 22, 52, 18,
                    Component.literal("Снять"), b -> {
                if (u != null) {
                    ModNetwork.CHANNEL.sendToServer(new WantedActionPacket(u, "", "", 1));
                    ClientSoundHelper.playError();
                }
            }, true));
        }

        addRenderableWidget(new StyledButton(width / 2 - 80, panelY + panelH - 54, 160, 20,
                Component.literal("Добавить в розыск"), b -> {
            ClientSoundHelper.playWheelSelect();
            Minecraft.getInstance().setScreen(new TabletWantedAddScreen(uuids, names));
        }));

        int navY = panelY + panelH - 28;
        addRenderableWidget(new StyledButton(panelX + 10, navY, 44, 20,
                Component.literal("<"), b -> {
            if (page > 0) {
                page--;
                ClientSoundHelper.playWheelSelect();
                rebuildWidgets();
            }
        }));
        addRenderableWidget(new StyledButton(panelX + panelW - 54, navY, 44, 20,
                Component.literal(">"), b -> {
            if ((page + 1) * calcPerPage() < wanted.size()) {
                page++;
                ClientSoundHelper.playWheelSelect();
                rebuildWidgets();
            }
        }));
        addRenderableWidget(new StyledButton(width / 2 - 50, navY, 100, 20,
                Component.literal("Назад"), b -> {
            ClientSoundHelper.playWheelSelect();
            Minecraft.getInstance().setScreen(new TabletPlayersScreen(uuids, names));
        }));
    }

    public void onWantedListReceived(ListTag list) {
        this.wanted = list == null ? new ListTag() : list;
        rebuildWidgets();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        UiStyle.drawPanel(g, panelX, panelY, panelW, panelH);

        g.drawCenteredString(font, "База данных МВД РФ", width / 2, panelY + 8, UiStyle.CYAN);
        g.drawCenteredString(font, "Розыск", width / 2, panelY + 34, UiStyle.TEXT_YELLOW);

        int pp = calcPerPage();
        int totalPages = Math.max(1, (wanted.size() + pp - 1) / pp);
        g.drawString(font, "Стр. " + (page + 1) + "/" + totalPages, panelX + panelW - 72, panelY + 34, UiStyle.TEXT_DIM);

        int listStartY = panelY + 54;
        if (wanted.isEmpty()) {
            g.drawCenteredString(font, "В розыске никого нет", width / 2, listStartY + 20, UiStyle.TEXT_GRAY);
        } else {
            int start = page * pp;
            for (int i = 0; i < pp && start + i < wanted.size(); i++) {
                CompoundTag f = wanted.getCompound(start + i);
                String text = f.getString("Name") + " — " + f.getString("Reason") + " [" + f.getString("Date") + "]";
                String trimmed = font.plainSubstrByWidth(text, panelW - 90);
                g.drawString(font, trimmed, panelX + 12, listStartY + i * 22 + 5, UiStyle.TEXT_WHITE);
            }
        }

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}