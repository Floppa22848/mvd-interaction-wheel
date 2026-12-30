package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.AnnulSelfDocPacket;
import com.mvd.wheel.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class BasicTabletMainScreen extends Screen {
    private final String rank;
    private int panelX, panelY, panelW, panelH;

    public BasicTabletMainScreen(String rank) {
        super(Component.literal("Базовый КПК"));
        this.rank = rank == null ? "1" : rank;
    }

    @Override
    protected void init() {
        panelW = Math.min(340, width - 16);
        panelH = height - 16;
        panelX = (width - panelW) / 2;
        panelY = 8;

        int btnW = Math.min(240, panelW - 40);
        int btnX = panelX + (panelW - btnW) / 2;
        int startY = panelY + 90;
        int step = 28;

        addRenderableWidget(new StyledButton(btnX, startY, btnW, 22,
                Component.literal("Штрафы"), b -> {
            ClientSoundHelper.playWheelSelect();
            if (Minecraft.getInstance().player != null)
                Minecraft.getInstance().setScreen(new FinesViewScreen(Minecraft.getInstance().player, this));
        }));

        addRenderableWidget(new StyledButton(btnX, startY + step, btnW, 22,
                Component.literal("Розыск"), b -> {
            ClientSoundHelper.playWheelSelect();
            Minecraft.getInstance().setScreen(new BasicWantedViewScreen(rank));
        }));

        addRenderableWidget(new StyledButton(btnX, startY + step * 2, btnW, 22,
                Component.literal("Аннулировать права"), b -> {
            ModNetwork.CHANNEL.sendToServer(new AnnulSelfDocPacket(1));
            ClientSoundHelper.playStamp();
        }));

        addRenderableWidget(new StyledButton(btnX, startY + step * 3, btnW, 22,
                Component.literal("Аннулировать лицензию на оружие"), b -> {
            ModNetwork.CHANNEL.sendToServer(new AnnulSelfDocPacket(2));
            ClientSoundHelper.playStamp();
        }));

        addRenderableWidget(new StyledButton(panelX + panelW / 2 - 60, panelY + panelH - 32, 120, 22,
                Component.literal("Закрыть"), b -> onClose()));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        UiStyle.drawPanel(g, panelX, panelY, panelW, panelH);
        g.drawCenteredString(font, "Базовый КПК", width / 2, panelY + 8, UiStyle.CYAN);

        PlayerFaceRenderer.draw(g, getSkin(), panelX + 16, panelY + 36, 28);
        String name = Minecraft.getInstance().player != null ? Minecraft.getInstance().player.getName().getString() : "—";
        g.drawString(font, "Владелец: " + name, panelX + 52, panelY + 38, UiStyle.TEXT_WHITE);
        String rankText = (rank == null || rank.isEmpty() || rank.equals("1")) ? "Без звания" : rank;
        g.drawString(font, "Звание: " + rankText, panelX + 52, panelY + 52, UiStyle.TEXT_YELLOW);

        super.render(g, mouseX, mouseY, partialTick);
    }

    private ResourceLocation getSkin() {
        if (Minecraft.getInstance().player != null) {
            return Minecraft.getInstance().player.getSkinTextureLocation();
        }
        return DefaultPlayerSkin.getDefaultSkin();
    }
        return DefaultPlayerSkin.getDefaultSkin();
    }

    @Override
    public boolean isPauseScreen() { return false; }
}