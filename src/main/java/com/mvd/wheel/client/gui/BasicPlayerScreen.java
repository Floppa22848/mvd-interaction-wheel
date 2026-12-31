package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientDocCache;
import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.RequestWheelDataPacket;
import com.mvd.wheel.network.WantedActionPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.UUID;

public class BasicPlayerScreen extends Screen {
    private final List<UUID> uuids;
    private final List<String> names;
    private final UUID targetUuid;
    private final String targetName;
    private final String rank;
    private CompoundTag playerData;
    private int panelX, panelY, panelW, panelH;

    public BasicPlayerScreen(List<UUID> uuids, List<String> names, UUID targetUuid, String targetName, String rank) {
        super(Component.literal("Базовый КПК — Гражданин"));
        this.uuids = uuids;
        this.names = names;
        this.targetUuid = targetUuid;
        this.targetName = targetName;
        this.rank = rank == null ? "Без звания" : rank;
    }

    @Override
    protected void init() {
        playerData = ClientDocCache.get(targetUuid);
        ModNetwork.CHANNEL.sendToServer(new RequestWheelDataPacket(targetUuid));

        panelW = Math.min(340, width - 16);
        panelH = height - 16;
        panelX = (width - panelW) / 2;
        panelY = 8;

        int cx = width / 2;
        int bw = Math.min(260, panelW - 40);
        int btnX = cx - bw / 2;
        int startY = panelY + 108;
        int step = 28;

        addRenderableWidget(new StyledButton(btnX, startY, bw, 22,
                Component.literal("Штрафы"), b -> {
            ClientSoundHelper.playWheelSelect();
            Minecraft.getInstance().setScreen(new TabletFinesScreen(uuids, names, targetUuid, targetName, this));
        }));

        boolean wanted = playerData != null && playerData.getBoolean("Wanted");
        addRenderableWidget(new StyledButton(btnX, startY + step, bw, 22,
                Component.literal(wanted ? "Снять с розыска" : "В розыск"), b -> {
            if (wanted) {
                ModNetwork.CHANNEL.sendToServer(new WantedActionPacket(targetUuid, targetName, "", 1));
                ClientSoundHelper.playWheelSelect();
                ModNetwork.CHANNEL.sendToServer(new RequestWheelDataPacket(targetUuid));
            } else {
                ClientSoundHelper.playPageTurn();
                Minecraft.getInstance().setScreen(new WantedReasonScreen(uuids, names, targetUuid, targetName, this));
            }
        }));

        addRenderableWidget(new StyledButton(cx - 60, panelY + panelH - 28, 120, 20,
                Component.literal("Назад"), b -> {
            ClientSoundHelper.playWheelSelect();
            Minecraft.getInstance().setScreen(new BasicPlayersScreen(uuids, names));
        }));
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
        g.drawCenteredString(font, "Базовый КПК", width / 2, panelY + 8, UiStyle.CYAN);
        g.drawCenteredString(font, targetName, width / 2, panelY + 36, UiStyle.TEXT_YELLOW);

        boolean wanted = playerData != null && playerData.getBoolean("Wanted");
        int finesCount = playerData == null ? 0 : playerData.getList("Fines", 10).size();
        g.drawString(font, "Статус: " + (wanted ? "В РОЗЫСКЕ" : "Нарушений нет"), panelX + 14, panelY + 56,
                wanted ? UiStyle.TEXT_RED : UiStyle.TEXT_GREEN);
        g.drawString(font, "Штрафов: " + finesCount, panelX + 14, panelY + 70, UiStyle.TEXT_WHITE);
        g.drawString(font, "Звание: " + rank, panelX + 14, panelY + 84, UiStyle.TEXT_GRAY);

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}