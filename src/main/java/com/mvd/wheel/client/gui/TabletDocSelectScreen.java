package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientDocCache;
import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.RequestWheelDataPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.UUID;

public class TabletDocSelectScreen extends Screen {
    private final List<UUID> uuids;
    private final List<String> names;
    private final UUID targetUuid;
    private final String targetName;
    private CompoundTag playerData;

    public TabletDocSelectScreen(List<UUID> uuids, List<String> names, UUID targetUuid, String targetName) {
        super(Component.literal("Выбор документа"));
        this.uuids = uuids;
        this.names = names;
        this.targetUuid = targetUuid;
        this.targetName = targetName;
    }

    @Override
    protected void init() {
        playerData = ClientDocCache.get(targetUuid);
        ModNetwork.CHANNEL.sendToServer(new RequestWheelDataPacket(targetUuid));

        int cx = width / 2;
        int cy = height / 2;

        addRenderableWidget(new Button.Builder(Component.literal("Паспорт РФ"), b -> {
            ClientSoundHelper.playPageTurn();
            Minecraft.getInstance().setScreen(new TabletDocEditScreen(uuids, names, targetUuid, targetName, true));
        }).bounds(cx - 110, cy - 20, 220, 22).build());

        addRenderableWidget(new Button.Builder(Component.literal("Водительское удостоверение"), b -> {
            ClientSoundHelper.playPageTurn();
            Minecraft.getInstance().setScreen(new TabletDocEditScreen(uuids, names, targetUuid, targetName, false));
        }).bounds(cx - 110, cy + 12, 220, 22).build());

        addRenderableWidget(new Button.Builder(Component.literal("Назад к списку"), b -> {
            ClientSoundHelper.playWheelSelect();
            Minecraft.getInstance().setScreen(new TabletPlayersScreen(uuids, names));
        }).bounds(cx - 80, cy + 48, 160, 20).build());
    }

    public void onDataReceived(UUID target, CompoundTag data) {
        if (targetUuid.equals(target)) {
            playerData = data;
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int panelW = Math.min(320, width - 24);
        int panelH = 200;
        int px = (width - panelW) / 2;
        int py = (height - panelH) / 2;

        g.fill(px, py, px + panelW, py + panelH, 0xDD0B192C);
        g.fill(px, py, px + panelW, py + 24, 0xEE12304A);
        g.drawCenteredString(font, "КПК МВД — Документы", width / 2, py + 8, 0xFF4FC3F7);
        g.drawCenteredString(font, "Гражданин: " + targetName, width / 2, py + 34, 0xFFFFD54F);

        boolean hasPassport = playerData != null && !playerData.getCompound("Passport").isEmpty();
        boolean hasLicense = playerData != null && !playerData.getCompound("License").isEmpty();
        g.drawCenteredString(font, "Паспорт: " + (hasPassport ? "§aзаполнен" : "§7отсутствует"), width / 2, height / 2 - 48, 0xFFFFFF);
        g.drawCenteredString(font, "Права: " + (hasLicense ? "§aзаполнены" : "§7отсутствуют"), width / 2, height / 2 - 34, 0xFFFFFF);

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}