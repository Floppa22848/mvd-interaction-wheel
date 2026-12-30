package com.mvd.wheel.client.gui;

import com.mvd.wheel.client.ClientAccessHandler;
import com.mvd.wheel.client.ClientSoundHelper;
import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.RequestBasicPlayersPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class BasicTabletMainScreen extends Screen {
    private final String rank;
    private int panelX, panelY, panelW, panelH;

    public BasicTabletMainScreen(String rank) {
        super(Component.literal("Базовый КПК"));
        this.rank = rank == null ? "1" : rank;
        ClientAccessHandler.currentBasicRank = this.rank;
    }

    @Override
    protected void init() {
        panelW = Math.min(340, width - 16);
        panelH = height - 16;
        panelX = (width - panelW) / 2;
        panelY = 8;

        int btnW = Math.min(260, panelW - 40);
        int btnX = panelX + (panelW - btnW) / 2;
        int startY = panelY + 86;
        int step = 28;

        addRenderableWidget(new StyledButton(btnX, startY, btnW, 22,
                Component.literal("Список игроков"), b -> {
            ClientSoundHelper.playWheelSelect();
            ModNetwork.CHANNEL.sendToServer(new RequestBasicPlayersPacket());
        }));

        addRenderableWidget(new StyledButton(btnX, startY + step, btnW, 22,
                Component.literal("Розыск (управление)"), b -> {
            ClientSoundHelper.playWheelSelect();
            Minecraft.getInstance().setScreen(new BasicWantedManageScreen(rank));
        }));

        addRenderableWidget(new StyledButton(btnX, startY + step * 2, btnW, 22,
                Component.literal("Штрафы (выбрать игрока)"), b -> {
            ClientSoundHelper.playWheelSelect();
            ModNetwork.CHANNEL.sendToServer(new RequestBasicPlayersPacket());
        }));

        addRenderableWidget(new StyledButton(panelX + panelW / 2 - 60, panelY + panelH - 30, 120, 20,
                Component.literal("Закрыть"), b -> onClose()));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        UiStyle.drawPanel(g, panelX, panelY, panelW, panelH);
        g.drawCenteredString(font, "Базовый КПК", width / 2, panelY + 8, UiStyle.CYAN);

        PlayerFaceRenderer.draw(g, getSkin(), panelX + 16, panelY + 34, 26);
        String name = Minecraft.getInstance().player != null ? Minecraft.getInstance().player.getName().getString() : "—";
        g.drawString(font, "Владелец: " + name, panelX + 50, panelY + 36, UiStyle.TEXT_WHITE);
        String rankText = (rank == null || rank.isEmpty() || rank.equals("1")) ? "Без звания" : rank;
        g.drawString(font, "Звание: " + rankText, panelX + 50, panelY + 50, UiStyle.TEXT_YELLOW);

        super.render(g, mouseX, mouseY, partialTick);
    }

    private ResourceLocation getSkin() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) return mc.player.getSkinTextureLocation();
        return DefaultPlayerSkin.getDefaultSkin();
    }

    @Override
    public boolean isPauseScreen() { return false; }
}