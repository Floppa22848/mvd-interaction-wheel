package com.mvd.wheel.client;

import com.mvd.wheel.client.gui.ActiveCallScreen;
import com.mvd.wheel.client.gui.AtmScreen;
import com.mvd.wheel.client.gui.BasicPlayersScreen;
import com.mvd.wheel.client.gui.BasicTabletMainScreen;
import com.mvd.wheel.client.gui.BasicWantedAddScreen;
import com.mvd.wheel.client.gui.BasicWantedManageScreen;
import com.mvd.wheel.client.gui.BasicWantedViewScreen;
import com.mvd.wheel.client.gui.DocConsentScreen;
import com.mvd.wheel.client.gui.DocumentScreen;
import com.mvd.wheel.client.gui.FinesViewScreen;
import com.mvd.wheel.client.gui.IncomingCallScreen;
import com.mvd.wheel.client.gui.PhoneBaseScreen;
import com.mvd.wheel.client.gui.PhoneChatScreen;
import com.mvd.wheel.client.gui.PhoneContactsScreen;
import com.mvd.wheel.client.gui.PhoneMaxScreen;
import com.mvd.wheel.client.gui.PhoneMvdScreen;
import com.mvd.wheel.client.gui.PhoneScreen;
import com.mvd.wheel.client.gui.TabletDocEditScreen;
import com.mvd.wheel.client.gui.TabletDocSelectScreen;
import com.mvd.wheel.client.gui.TabletFinesScreen;
import com.mvd.wheel.client.gui.TabletLoginScreen;
import com.mvd.wheel.client.gui.TabletPlayersScreen;
import com.mvd.wheel.client.gui.TabletWantedScreen;
import com.mvd.wheel.client.gui.WheelScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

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
            } else if (mc.screen instanceof TabletFinesScreen fs) {
                fs.onDataReceived(target, data);
            } else if (mc.screen instanceof FinesViewScreen fv) {
                fv.onDataReceived(target, data);
            } else if (mc.screen instanceof PhoneScreen ps && mc.player != null && target.equals(mc.player.getUUID())) {
                ps.onSelfData(data);
            } else if (mc.screen instanceof PhoneBaseScreen pbs && mc.player != null && target.equals(mc.player.getUUID())) {
                pbs.onPhoneData(data);
            }
        });
    }

    public static void handleTabletAuth(boolean success, String message, List<UUID> uuids, List<String> names) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            if (success) {
                ClientSoundHelper.playTabletBeep();
                if ("GOV".equals(message)) {
                    mc.setScreen(new TabletPlayersScreen(uuids, names));
                } else {
                    String rank = message != null && message.startsWith("BASIC:") ? message.substring(6) : "1";
                    ClientAccessHandler.currentBasicRank = rank;
                    mc.setScreen(new BasicTabletMainScreen(rank));
                }
            } else {
                ClientSoundHelper.playError();
                if (mc.screen instanceof TabletLoginScreen ls) ls.setError(message);
                else if (mc.screen instanceof TabletDocEditScreen es) es.setError(message);
            }
        });
    }

    public static void handleBasicTabletAuth(boolean success, String message, String rank) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            if (success) {
                ClientSoundHelper.playTabletBeep();
                ClientAccessHandler.currentBasicRank = rank == null ? "1" : rank;
                mc.setScreen(new BasicTabletMainScreen(ClientAccessHandler.currentBasicRank));
            } else {
                ClientSoundHelper.playError();
                if (mc.player != null) mc.player.displayClientMessage(Component.literal("§c" + message), false);
            }
        });
    }

    public static void handleBasicPlayersList(List<UUID> uuids, List<String> names) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            if (mc.screen instanceof BasicWantedAddScreen was) {
                was.onPlayers(uuids, names);
            } else if (mc.screen instanceof BasicPlayersScreen bps) {
                bps.onPlayers(uuids, names);
            } else {
                mc.setScreen(new BasicPlayersScreen(uuids, names));
            }
        });
    }

    public static void handleHistory(ListTag history) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            if (mc.screen != null) {
                try {
                    java.lang.reflect.Method m = mc.screen.getClass().getMethod("onHistory", ListTag.class);
                    m.invoke(mc.screen, history);
                } catch (Throwable ignored) {}
            }
        });
    }

    public static void handleDocConsent(String requesterName, UUID requesterUuid, int docType) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            if (mc.player != null) {
                ClientSoundHelper.playTabletBeep();
                mc.setScreen(new DocConsentScreen(requesterName, requesterUuid, docType));
            }
        });
    }

    public static void handleDocViewResult(UUID targetUuid, int docType, boolean allowed, String message, CompoundTag data) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            if (allowed) {
                ClientDocCache.set(targetUuid, data);
                if (mc.level != null) {
                    Player player = mc.level.getPlayerByUUID(targetUuid);
                    if (player != null) mc.setScreen(new DocumentScreen(player, docType));
                }
            } else {
                ClientSoundHelper.playError();
                if (mc.player != null) mc.player.displayClientMessage(Component.literal("§c" + message), false);
            }
        });
    }

    public static void handleWantedList(ListTag list) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            if (mc.screen instanceof TabletWantedScreen ws) ws.onWantedListReceived(list);
            else if (mc.screen instanceof BasicWantedViewScreen bws) bws.onWantedListReceived(list);
            else if (mc.screen instanceof BasicWantedManageScreen bwm) bwm.onWantedListReceived(list);
            else if (mc.screen instanceof PhoneMvdScreen mvd) mvd.onWanted(list);
        });
    }

    public static void handleMessages(ListTag list) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            if (mc.screen instanceof PhoneMaxScreen ms) ms.onMessages(list);
            else if (mc.screen instanceof PhoneChatScreen cs) cs.onMessages(list);
        });
    }

    public static void handleDirectory(ListTag list) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            if (mc.screen instanceof PhoneContactsScreen cs) cs.onDirectory(list);
        });
    }

        public static void handleCallStarted(String otherName, boolean incoming) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> mc.setScreen(new ActiveCallScreen(otherName, incoming)));
    }

    public static void handleCallEnded() {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            if (mc.screen instanceof ActiveCallScreen) {
                mc.setScreen(null);
            }
        });
    }
    public static void handleIncomingCall(String fromName, String fromNumber, UUID fromUuid) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> mc.setScreen(new IncomingCallScreen(fromName, fromNumber, fromUuid)));
    }

    public static void handleCallResult(boolean success, String message) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            if (mc.player != null) {
                mc.player.displayClientMessage(Component.literal((success ? "§a" : "§c") + message), false);
            }
        });
    }
}