package com.mvd.wheel.client;

import com.mvd.wheel.client.gui.BasicTabletMainScreen;
import com.mvd.wheel.client.gui.TabletAccessScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.ListTag;

public class ClientAccessHandler {
    public static void handleAccessList(ListTag list) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            if (mc.screen instanceof TabletAccessScreen s) {
                s.onAccessListReceived(list);
            }
        });
    }

    public static void openBasicTablet(int rank) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> mc.setScreen(new BasicTabletMainScreen(String.valueOf(rank))));
    }
}