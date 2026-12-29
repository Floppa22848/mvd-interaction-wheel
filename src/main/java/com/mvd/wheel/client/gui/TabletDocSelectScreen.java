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
    private final List<UUID> uuids; private final List<String> names;
    private final UUID targetUuid; private final String targetName;
    private CompoundTag playerData; private int panelX, panelY, panelW, panelH;

    public TabletDocSelectScreen(List<UUID> uuids, List<String> names, UUID targetUuid, String targetName) {
        super(Component.literal("База данных правительственного уровня — Документы"));
        this.uuids = uuids; this.names = names; this.targetUuid = targetUuid; this.targetName = targetName;
    }
    @Override protected void init() {
        playerData = ClientDocCache.get(targetUuid);
        ModNetwork.CHANNEL.sendToServer(new RequestWheelDataPacket(targetUuid));
        panelW = Math.min(380, width - 16); panelH = height - 16; panelX = (width - panelW) / 2; panelY = 8;
        int cx = width / 2; int bw = Math.min(290, panelW - 24); int startY = panelY + 108;
        int step = Math.min(24, Math.max(16, (panelH - 150) / 5)); int btnH = Math.min(20, step - 4);
        addRenderableWidget(new StyledButton(cx - bw / 2, startY, bw, btnH, Component.literal("Паспорт РФ"), b -> { ClientSoundHelper.playPageTurn(); Minecraft.getInstance().setScreen(new TabletDocEditScreen(uuids, names, targetUuid, targetName, 0)); }));
        addRenderableWidget(new StyledButton(cx - bw / 2, startY + step, bw, btnH, Component.literal("Водительское удостоверение"), b -> { ClientSoundHelper.playPageTurn(); Minecraft.getInstance().setScreen(new TabletDocEditScreen(uuids, names, targetUuid, targetName, 1)); }));
        addRenderableWidget(new StyledButton(cx - bw / 2, startY + step * 2, bw, btnH, Component.literal("Лицензия на оружие"), b -> { ClientSoundHelper.playPageTurn(); Minecraft.getInstance().setScreen(new TabletDocEditScreen(uuids, names, targetUuid, targetName, 2)); }));
        addRenderableWidget(new StyledButton(cx - bw / 2, startY + step * 3, bw, btnH, Component.literal("Удостоверение Гос. Служащего"), b -> { ClientSoundHelper.playPageTurn(); Minecraft.getInstance().setScreen(new TabletDocEditScreen(uuids, names, targetUuid, targetName, 3)); }));
        addRenderableWidget(new StyledButton(cx - bw / 2, startY + step * 4, bw, btnH, Component.literal("Штрафы"), b -> { ClientSoundHelper.playPageTurn(); Minecraft.getInstance().setScreen(new TabletFinesScreen(uuids, names, targetUuid, targetName)); }));
        addRenderableWidget(new StyledButton(cx - 70, panelY + panelH - 28, 140, 20, Component.literal("Назад"), b -> { ClientSoundHelper.playWheelSelect(); Minecraft.getInstance().setScreen(new TabletPlayersScreen(uuids, names)); }));
    }
    public void onDataReceived(UUID target, CompoundTag data) { if (targetUuid.equals(target)) playerData = data; }
    private void drawStatus(GuiGraphics g, int x, int y, String label, String value, int color) {
        g.drawString(font, label, x, y, UiStyle.TEXT_WHITE); g.drawString(font, value, x + font.width(label), y, color);
    }
    private String statusOf(CompoundTag doc, String baseOk) {
        if (doc == null || doc.isEmpty()) return "отсутствует";
        if (doc.getBoolean("Annulled")) return "АННУЛИРОВАН";
        if (DocValidator.isExpired(doc.getString("ExpiryDate"))) return "ПРОСРОЧЕН";
        return baseOk;
    }
    private int colorOf(CompoundTag doc) {
        if (doc == null || doc.isEmpty()) return UiStyle.TEXT_DIM;
        if (doc.getBoolean("Annulled")) return UiStyle.TEXT_RED;
        if (DocValidator.isExpired(doc.getString("ExpiryDate"))) return UiStyle.TEXT_RED;
        return UiStyle.TEXT_GREEN;
    }
    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g); UiStyle.drawPanel(g, panelX, panelY, panelW, panelH);
        g.drawCenteredString(font, "База данных правительственного уровня", width / 2, panelY + 8, UiStyle.CYAN);
        g.drawCenteredString(font, "Гражданин: " + targetName, width / 2, panelY + 34, UiStyle.TEXT_YELLOW);
        CompoundTag p = playerData == null ? new CompoundTag() : playerData;
        int x = panelX + 16; int y = panelY + 52;
        drawStatus(g, x, y, "Паспорт: ", statusOf(p.getCompound("Passport"), "заполнен"), colorOf(p.getCompound("Passport"))); y += 12;
        drawStatus(g, x, y, "Права: ", statusOf(p.getCompound("License"), "заполнены"), colorOf(p.getCompound("License"))); y += 12;
        drawStatus(g, x, y, "Лицензия на оружие: ", statusOf(p.getCompound("WeaponLicense"), "заполнена"), colorOf(p.getCompound("WeaponLicense"))); y += 12;
        drawStatus(g, x, y, "Удостоверение: ", statusOf(p.getCompound("GovId"), "заполнено"), colorOf(p.getCompound("GovId")));
        super.render(g, mouseX, mouseY, partialTick);
    }
    @Override public boolean isPauseScreen() { return false; }
}