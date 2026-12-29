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

        panelW = Math.min(380, width - 16);
        panelH = height - 16;
        panelX = (width - panelW) / 2;
        panelY = 8;

        int cx = width / 2;
        int bw = Math.min(290, panelW - 24);
        int startY = panelY + 108;
        int step = Math.min(24, Math.max(16, (panelH - 150) / 5));
        int btnH = Math.min(20, step - 4);

        addRenderableWidget(new StyledButton(cx - bw / 2, startY, bw, btnH,
                Component.literal("Паспорт РФ"), b -> {
            ClientSoundHelper.playPageTurn();
            Minecraft.getInstance().setScreen(new TabletDocEditScreen(uuids, names, targetUuid, targetName, 0));
        }));

        addRenderableWidget(new StyledButton(cx - bw / 2, startY + step, bw, btnH,
                Component.literal("Водительское удостоверение"), b -> {
            ClientSoundHelper.playPageTurn();
            Minecraft.getInstance().setScreen(new TabletDocEditScreen(uuids, names, targetUuid, targetName, 1));
        }));

        addRenderableWidget(new StyledButton(cx - bw / 2, startY + step * 2, bw, btnH,
                Component.literal("Лицензия на оружие"), b -> {
            ClientSoundHelper.playPageTurn();
            Minecraft.getInstance().setScreen(new TabletDocEditScreen(uuids, names, targetUuid, targetName, 2));
        }));

        addRenderableWidget(new StyledButton(cx - bw / 2, startY + step * 3, bw, btnH,
                Component.literal("Удостоверение Гос. Служащего"), b -> {
            ClientSoundHelper.playPageTurn();
            Minecraft.getInstance().setScreen(new TabletDocEditScreen(uuids, names, targetUuid, targetName, 3));
        }));

        addRenderableWidget(new StyledButton(cx - bw / 2, startY + step * 4, bw, btnH,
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

    private void drawStatus(GuiGraphics g, int x, int y, String label, String value, int color) {
        g.drawString(font, label, x, y, UiStyle.TEXT_WHITE);
        g.drawString(font, value, x + font.width(label), y, color);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        UiStyle.drawPanel(g, panelX, panelY, panelW, panelH);

        g.drawCenteredString(font, "База данных МВД РФ", width / 2, panelY + 8, UiStyle.CYAN);
        g.drawCenteredString(font, "Гражданин: " + targetName, width / 2, panelY + 34, UiStyle.TEXT_YELLOW);

        boolean hasPassport = playerData != null && !playerData.getCompound("Passport").isEmpty();
        boolean hasLicense = playerData != null && !playerData.getCompound("License").isEmpty();
        boolean hasWeapon = playerData != null && !playerData.getCompound("WeaponLicense").isEmpty();
        boolean hasGov = playerData != null && !playerData.getCompound("GovId").isEmpty();
        boolean licExpired = hasLicense && DocValidator.isExpired(playerData.getCompound("License").getString("ExpiryDate"));
        boolean wepExpired = hasWeapon && DocValidator.isExpired(playerData.getCompound("WeaponLicense").getString("ExpiryDate"));
        boolean govExpired = hasGov && DocValidator.isExpired(playerData.getCompound("GovId").getString("ExpiryDate"));

        int x = panelX + 16;
        int y = panelY + 52;
        drawStatus(g, x, y, "Паспорт: ",
                hasPassport ? "заполнен" : "отсутствует",
                hasPassport ? UiStyle.TEXT_GREEN : UiStyle.TEXT_DIM); y += 12;
        drawStatus(g, x, y, "Права: ",
                hasLicense ? (licExpired ? "ПРОСРОЧЕНЫ" : "заполнены") : "отсутствуют",
                hasLicense ? (licExpired ? UiStyle.TEXT_RED : UiStyle.TEXT_GREEN) : UiStyle.TEXT_DIM); y += 12;
        drawStatus(g, x, y, "Лицензия на оружие: ",
                hasWeapon ? (wepExpired ? "ПРОСРОЧЕНА" : "заполнена") : "отсутствует",
                hasWeapon ? (wepExpired ? UiStyle.TEXT_RED : UiStyle.TEXT_GREEN) : UiStyle.TEXT_DIM); y += 12;
        drawStatus(g, x, y, "Удостоверение: ",
                hasGov ? (govExpired ? "ПРОСРОЧЕНО" : "заполнено") : "отсутствует",
                hasGov ? (govExpired ? UiStyle.TEXT_RED : UiStyle.TEXT_GREEN) : UiStyle.TEXT_DIM);

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}