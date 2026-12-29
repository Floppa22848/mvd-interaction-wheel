package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientDocCache;
import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.RequestWheelDataPacket;
import com.mvd.wheel.utils.DocValidator;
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

        panelW = Math.min(360, width - 16);
        panelH = Math.min(270, height - 16);
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;

        int cx = width / 2;
        int bw = Math.min(280, panelW - 24);
        int startY = panelY + 84;
        int step = 26;

        addRenderableWidget(new StyledButton(cx - bw / 2, startY, bw, 22,
                Component.literal("Паспорт РФ"), b -> {
            ClientSoundHelper.playPageTurn();
            Minecraft.getInstance().setScreen(new TabletDocEditScreen(uuids, names, targetUuid, targetName, 0));
        }));

        addRenderableWidget(new StyledButton(cx - bw / 2, startY + step, bw, 22,
                Component.literal("Водительское удостоверение"), b -> {
            ClientSoundHelper.playPageTurn();
            Minecraft.getInstance().setScreen(new TabletDocEditScreen(uuids, names, targetUuid, targetName, 1));
        }));

        addRenderableWidget(new StyledButton(cx - bw / 2, startY + step * 2, bw, 22,
                Component.literal("Лицензия на оружие"), b -> {
            ClientSoundHelper.playPageTurn();
            Minecraft.getInstance().setScreen(new TabletDocEditScreen(uuids, names, targetUuid, targetName, 2));
        }));

        addRenderableWidget(new StyledButton(cx - bw / 2, startY + step * 3, bw, 22,
                Component.literal("Штрафы"), b -> {
            ClientSoundHelper.playPageTurn();
            Minecraft.getInstance().setScreen(new TabletFinesScreen(uuids, names, targetUuid, targetName));
        }));

        addRenderableWidget(new StyledButton(cx - 70, panelY + panelH - 28, 140, 20,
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
        g.drawCenteredString(font, "Гражданин: " + targetName, width / 2, panelY + 36, UiStyle.TEXT_YELLOW);

        boolean hasPassport = playerData != null && !playerData.getCompound("Passport").isEmpty();
        boolean hasLicense = playerData != null && !playerData.getCompound("License").isEmpty();
        boolean hasWeapon = playerData != null && !playerData.getCompound("WeaponLicense").isEmpty();
        boolean licExpired = hasLicense && DocValidator.isExpired(playerData.getCompound("License").getString("ExpiryDate"));
        boolean wepExpired = hasWeapon && DocValidator.isExpired(playerData.getCompound("WeaponLicense").getString("ExpiryDate"));

        String pStatus = hasPassport ? "§aзаполнен" : "§7отсутствует";
        String lStatus = hasLicense ? (licExpired ? "§cПРОСРОЧЕНЫ" : "§aзаполнены") : "§7отсутствуют";
        String wStatus = hasWeapon ? (wepExpired ? "§cПРОСРОЧЕНА" : "§aзаполнена") : "§7отсутствует";

        g.drawString(font, "Паспорт: " + pStatus, panelX + 16, panelY + 52, UiStyle.TEXT_WHITE);
        g.drawString(font, "Права: " + lStatus, panelX + 16, panelY + 64, UiStyle.TEXT_WHITE);
        g.drawString(font, "Лицензия на оружие: " + wStatus, panelX + 16, panelY + 76, UiStyle.TEXT_WHITE);

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}