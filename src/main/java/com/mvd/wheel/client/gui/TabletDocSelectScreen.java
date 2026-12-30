package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientDocCache;
import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.ClearPlayerDocPacket;
import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.RequestWheelDataPacket;
import com.mvd.wheel.network.WantedActionPacket;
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

        panelW = Math.min(380, width - 14);
        panelH = height - 14;
        panelX = (width - panelW) / 2;
        panelY = 7;

        int cx = width / 2;
        int bw = (panelW - 28) / 2;
        int leftX = cx - bw - 4;
        int rightX = cx + 4;
        int startY = panelY + 84;
        int step = Math.min(24, Math.max(18, (panelH - 130) / 5));
        int bh = Math.min(20, step - 3);

        addRenderableWidget(new StyledButton(leftX, startY, bw, bh,
                Component.literal("Паспорт РФ"), b -> {
            ClientSoundHelper.playPageTurn();
            Minecraft.getInstance().setScreen(new TabletDocEditScreen(uuids, names, targetUuid, targetName, 0));
        }));
        addRenderableWidget(new StyledButton(rightX, startY, bw, bh,
                Component.literal("Вод. удостоверение"), b -> {
            ClientSoundHelper.playPageTurn();
            Minecraft.getInstance().setScreen(new TabletDocEditScreen(uuids, names, targetUuid, targetName, 1));
        }));

        addRenderableWidget(new StyledButton(leftX, startY + step, bw, bh,
                Component.literal("Лицензия на оружие"), b -> {
            ClientSoundHelper.playPageTurn();
            Minecraft.getInstance().setScreen(new TabletDocEditScreen(uuids, names, targetUuid, targetName, 2));
        }));
        addRenderableWidget(new StyledButton(rightX, startY + step, bw, bh,
                Component.literal("Уд. Гос. Служащего"), b -> {
            ClientSoundHelper.playPageTurn();
            Minecraft.getInstance().setScreen(new TabletDocEditScreen(uuids, names, targetUuid, targetName, 3));
        }));

        addRenderableWidget(new StyledButton(leftX, startY + step * 2, bw, bh,
                Component.literal("Штрафы"), b -> {
            ClientSoundHelper.playPageTurn();
            Minecraft.getInstance().setScreen(new TabletFinesScreen(uuids, names, targetUuid, targetName));
        }));

        boolean wanted = playerData != null && playerData.getBoolean("Wanted");
        addRenderableWidget(new StyledButton(rightX, startY + step * 2, bw, bh,
                Component.literal(wanted ? "Снять с розыска" : "В розыск"), b -> {
            if (wanted) {
                ModNetwork.CHANNEL.sendToServer(new WantedActionPacket(targetUuid, targetName, "", 1));
                ClientSoundHelper.playWheelSelect();
                ModNetwork.CHANNEL.sendToServer(new RequestWheelDataPacket(targetUuid));
            } else {
                ClientSoundHelper.playPageTurn();
                Minecraft.getInstance().setScreen(new WantedReasonScreen(uuids, names, targetUuid, targetName));
            }
        }));

        addRenderableWidget(new StyledButton(leftX, startY + step * 3, bw, bh,
                Component.literal("Аннул. права"), b -> {
            ModNetwork.CHANNEL.sendToServer(new ClearPlayerDocPacket(targetUuid, 1));
            ClientSoundHelper.playStamp();
        }));
        addRenderableWidget(new StyledButton(rightX, startY + step * 3, bw, bh,
                Component.literal("Аннул. оружие"), b -> {
            ModNetwork.CHANNEL.sendToServer(new ClearPlayerDocPacket(targetUuid, 2));
            ClientSoundHelper.playStamp();
        }));

        addRenderableWidget(new StyledButton(leftX, startY + step * 4, bw, bh,
                Component.literal("Аннул. паспорт"), b -> {
            ModNetwork.CHANNEL.sendToServer(new ClearPlayerDocPacket(targetUuid, 0));
            ClientSoundHelper.playStamp();
        }));
        addRenderableWidget(new StyledButton(rightX, startY + step * 4, bw, bh,
                Component.literal("Аннул. удост."), b -> {
            ModNetwork.CHANNEL.sendToServer(new ClearPlayerDocPacket(targetUuid, 3));
            ClientSoundHelper.playStamp();
        }));

        addRenderableWidget(new StyledButton(cx - 60, panelY + panelH - 26, 120, 20,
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

    private void drawStatus(GuiGraphics g, int x, int y, String label, String value, int color) {
        g.drawString(font, label, x, y, UiStyle.TEXT_WHITE);
        g.drawString(font, value, x + font.width(label), y, color);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        UiStyle.drawPanel(g, panelX, panelY, panelW, panelH);
        g.drawCenteredString(font, "База данных МВД РФ", width / 2, panelY + 8, UiStyle.CYAN);
        g.drawCenteredString(font, "Гражданин: " + targetName, width / 2, panelY + 32, UiStyle.TEXT_YELLOW);

        boolean hasPassport = playerData != null && !playerData.getCompound("Passport").isEmpty();
        boolean hasLicense = playerData != null && !playerData.getCompound("License").isEmpty();
        boolean hasWeapon = playerData != null && !playerData.getCompound("WeaponLicense").isEmpty();
        boolean hasGov = playerData != null && !playerData.getCompound("GovId").isEmpty();
        boolean wanted = playerData != null && playerData.getBoolean("Wanted");

        int x = panelX + 14;
        int y = panelY + 48;
        drawStatus(g, x, y, "Паспорт: ", hasPassport ? "есть" : "нет", hasPassport ? UiStyle.TEXT_GREEN : UiStyle.TEXT_DIM);
        drawStatus(g, x + 100, y, "Права: ", hasLicense ? "есть" : "нет", hasLicense ? UiStyle.TEXT_GREEN : UiStyle.TEXT_DIM);
        drawStatus(g, x, y + 12, "Оружие: ", hasWeapon ? "есть" : "нет", hasWeapon ? UiStyle.TEXT_GREEN : UiStyle.TEXT_DIM);
        drawStatus(g, x + 100, y + 12, "Гос.сл: ", hasGov ? "есть" : "нет", hasGov ? UiStyle.TEXT_GREEN : UiStyle.TEXT_DIM);
        if (wanted) {
            g.drawString(font, "В РОЗЫСКЕ: " + playerData.getString("WantedReason"), x, y + 26, UiStyle.TEXT_RED);
        }

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}