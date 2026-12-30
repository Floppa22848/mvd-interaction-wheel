package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientDocCache;
import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.RequestWheelDataPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

public class FinesViewScreen extends Screen {
    private final Player target;
    private final Screen returnTo;
    private CompoundTag data;

    public FinesViewScreen(Player target) { this(target, null); }
    public FinesViewScreen(Player target, Screen returnTo) {
        super(Component.literal("Штрафы"));
        this.target = target;
        this.returnTo = returnTo;
    }

    @Override
    protected void init() {
        data = ClientDocCache.get(target.getUUID());
        ModNetwork.CHANNEL.sendToServer(new RequestWheelDataPacket(target.getUUID()));
        int h = Math.min(270, height - 16);
        int y = (height - h) / 2;
        addRenderableWidget(new StyledButton(width / 2 - 50, y + h - 32, 100, 20,
                Component.literal("Назад"), b -> {
            ClientSoundHelper.playWheelSelect();
            if (returnTo != null) Minecraft.getInstance().setScreen(returnTo);
            else onClose();
        }));
    }

    public void onDataReceived(UUID targetUuid, CompoundTag data) {
        if (target.getUUID().equals(targetUuid)) this.data = data;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int w = Math.min(400, width - 16);
        int h = Math.min(270, height - 16);
        int x = (width - w) / 2;
        int y = (height - h) / 2;
        g.fill(x, y, x + w, y + h, 0xFF1F2A44);
        g.fill(x + 6, y + 6, x + w - 6, y + h - 6, 0xFFF3F6FA);
        g.fill(x + 6, y + 6, x + w - 6, y + 40, 0xFF2B4A7A);
        g.drawCenteredString(font, "ШТРАФЫ", width / 2, y + 11, 0xFFFFFFFF);
        g.drawCenteredString(font, "Гражданин: " + target.getName().getString(), width / 2, y + 24, 0xFFE0E0E0);

        ListTag fines = data == null ? new ListTag() : data.getList("Fines", 10);
        int unpaid = 0;
        for (int i = 0; i < fines.size(); i++) if (!fines.getCompound(i).getBoolean("Paid")) unpaid++;
        g.drawString(font, "Неоплаченных штрафов: " + unpaid, x + 14, y + 48, unpaid > 0 ? 0xFFCC0000 : 0xFF2E7D32);
        if (fines.isEmpty()) {
            g.drawCenteredString(font, "Штрафов нет", width / 2, height / 2 - 10, 0xFF333333);
        } else {
            int lineY = y + 64;
            int maxLines = Math.max(1, (h - 110) / 14);
            int textMaxW = w - 28;
            for (int i = 0; i < fines.size(); i++) {
                if (i >= maxLines) {
                    g.drawString(font, "... и ещё " + (fines.size() - maxLines), x + 14, lineY, 0xFF333333);
                    break;
                }
                CompoundTag f = fines.getCompound(i);
                boolean paid = f.getBoolean("Paid");
                String text = "• " + f.getString("Article") + " | " + f.getString("Amount") + "р | " + f.getString("Date") + (paid ? " [оплачен]" : " [НЕ ОПЛАЧЕН]");
                text = font.plainSubstrByWidth(text, textMaxW);
                g.drawString(font, text, x + 14, lineY, paid ? 0xFF2E7D32 : 0xFFCC0000);
                lineY += 14;
            }
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}