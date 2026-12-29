package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientDocCache;
import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.RequestWheelDataPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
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
    private int panelX, panelY, panelW, panelH;

    public TabletDocSelectScreen(List<UUID> uuids, List<String> names, UUID targetUuid, String targetName) {
        super(Component.literal("База данных МВД РФ — Документы"));
        this.uuids = uuids;
        this.names = names;
        this.targetUuid = targetUuid;
        this.targetName = targetName;
    }

    @Override
    protected void init() {
        playerData = ClientDocCache.get(targetUuid);
        ModNetwork.CHANNEL.sendToServer(new RequestWheelDataPacket(targetUuid));

        panelW = Math.min(380, width - 24);
        panelH = 300;
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;

        int cx = width / 2;
        int bw = 280;

        addRenderableWidget(new StyledButton(cx - bw / 2, panelY + 90, bw, 26,
                Component.literal("Паспорт РФ"), b -> {
            ClientSoundHelper.playPageTurn();
            Minecraft.getInstance().setScreen(new TabletDocEditScreen(uuids, names, targetUuid, targetName, 0));
        }));

        addRenderableWidget(new StyledButton(cx - bw / 2, panelY + 122, bw, 26,
                Component.literal("Водительское удостоверение"), b -> {
            ClientSoundHelper.playPageTurn();
            Minecraft.getInstance().setScreen(new TabletDocEditScreen(uuids, names, targetUuid, targetName, 1));
        }));

        addRenderableWidget(new StyledButton(cx - bw / 2, panelY + 154, bw, 26,
                Component.literal("Лицензия на оружие"), b -> {
            ClientSoundHelper.playPageTurn();
            Minecraft.getInstance().setScreen(new TabletDocEditScreen(uuids, names, targetUuid, targetName, 2));
        }));

        addRenderableWidget(new StyledButton(cx - bw / 2, panelY + 186, bw, 26,
                Component.literal("Штрафы"), b -> {
            ClientSoundHelper.playPageTurn();
            Minecraft.getInstance().setScreen(new TabletFinesScreen(uuids, names, targetUuid, targetName));
        }));

        addRenderableWidget(new StyledButton(cx - 80, panelY + 240, 160, 22,
                Component.literal("Назад"), b -> {
            ClientSoundHelper.playWheelSelect();
            Minecraft.getInstance().setScreen(new TabletPlayersScreen(uuids, names));
        }));
    }

    public void onDataReceived(UUID target, CompoundTag data) {
        if (targetUuid.equals(target)) playerData = data;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        UiStyle.drawPanel(g, panelX, panelY, panelW, panelH);

        g.drawCenteredString(font, "База данных МВД РФ", width / 2, panelY + 8, UiStyle.CYAN);
        g.drawCenteredString(font, "Гражданин: " + targetName, width / 2, panelY + 38, UiStyle.TEXT_YELLOW);

        boolean hasPassport = playerData != null && !playerData.getCompound("Passport").isEmpty();
        boolean hasLicense = playerData != null && !playerData.getCompound("License").isEmpty();
        boolean hasWeapon = playerData != null && !playerData.getCompound("WeaponLicense").isEmpty();

        g.drawCenteredString(font, "Паспорт: " + (hasPassport ? "§aзаполнен" : "§7отсутствует"),
                width / 2, panelY + 56, UiStyle.TEXT_WHITE);
        g.drawCenteredString(font, "Права: " + (hasLicense ? "§aзаполнены" : "§7отсутствуют"),
                width / 2, panelY + 68, UiStyle.TEXT_WHITE);
        g.drawCenteredString(font, "Лицензия на оружие: " + (hasWeapon ? "§aзаполнена" : "§7отсутствует"),
                width / 2, panelY + 80, UiStyle.TEXT_WHITE);

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}