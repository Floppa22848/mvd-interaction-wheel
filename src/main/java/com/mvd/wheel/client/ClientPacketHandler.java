package com.mvd.wheel.client;

import com.mvd.wheel.client.gui.TabletDocEditScreen;
import com.mvd.wheel.client.gui.TabletDocSelectScreen;
import com.mvd.wheel.client.gui.TabletLoginScreen;
import com.mvd.wheel.client.gui.TabletPlayersScreen;
import com.mvd.wheel.client.gui.WheelScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;

import java.util.List;
import java.util.UUID;

public class ClientPacketHandler {
    public static void handleWheelData(UUID target, CompoundTag data) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            ClientDocCache.set(target, data);
            if (mc.screen instanceof WheelScreen ws && ws.target.getUUID().equals(target)) {
                ws.onDataReceived();
            } else if (mc.screen instanceof TabletDocSelectScreen ds) {
                ds.onDataReceived(target, data);
            } else if (mc.screen instanceof TabletDocEditScreen es) {
                es.onDataReceived(target, data);
            }
        });
    }

    public static void handleTabletAuth(boolean success, String message, List<UUID> uuids, List<String> names) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            if (success) {
                ClientSoundHelper.playTabletBeep();
                mc.setScreen(new TabletPlayersScreen(uuids, names));
            } else {
                ClientSoundHelper.playError();
                if (mc.screen instanceof TabletLoginScreen ls) {
                    ls.setError(message);
                }
            }
        });
    }
}