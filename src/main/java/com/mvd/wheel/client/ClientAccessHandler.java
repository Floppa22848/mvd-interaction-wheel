package com.mvd.wheel.client;

import com.mvd.wheel.client.gui.BasicTabletMainScreen;
import com.mvd.wheel.client.gui.TabletAccessScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.ListTag;

public class ClientAccessHandler {
    public static String currentBasicRank = "1";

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
        mc.execute(() -> {
            currentBasicRank = String.valueOf(rank);
            mc.setScreen(new BasicTabletMainScreen(currentBasicRank));
        });
    }

    public static void openBasicTablet(String rank) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            currentBasicRank = rank == null ? "1" : rank;
            mc.setScreen(new BasicTabletMainScreen(currentBasicRank));
        });
    }
}