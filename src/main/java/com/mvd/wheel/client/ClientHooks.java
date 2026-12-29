package com.mvd.wheel.client;

import com.mvd.wheel.client.gui.BasicTabletLoginScreen;
import com.mvd.wheel.client.gui.TabletLoginScreen;
import net.minecraft.client.Minecraft;

public class ClientHooks {
    public static void openTabletLogin() {
        if (Minecraft.getInstance().player != null) {
            ClientSoundHelper.playTabletBeep();
            Minecraft.getInstance().setScreen(new TabletLoginScreen());
        }
    }
    public static void openBasicTabletLogin() {
        if (Minecraft.getInstance().player != null) {
            ClientSoundHelper.playTabletBeep();
            Minecraft.getInstance().setScreen(new BasicTabletLoginScreen());
        }
    }
}