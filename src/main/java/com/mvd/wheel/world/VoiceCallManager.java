package com.mvd.wheel.world;

import net.minecraft.server.level.ServerPlayer;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class VoiceCallManager {
    private static Object serverApi;
    private static final Map<UUID, UUID> callPairs = new HashMap<>();
    private static final Map<UUID, Object> groups = new HashMap<>();

    public static void setServerApi(Object api) {
        serverApi = api;
    }

    public static void startCall(ServerPlayer caller, ServerPlayer target) {
        if (serverApi == null) return;
        try {
            Method createGroup = serverApi.getClass().getMethod("createGroup", String.class, String.class, boolean.class);
            Object group = createGroup.invoke(serverApi, "Call_" + caller.getName().getString(), null, false);
            if (group == null) return;
            addPlayerToGroup(caller, group);
            groups.put(caller.getUUID(), group);
            callPairs.put(caller.getUUID(), target.getUUID());
            callPairs.put(target.getUUID(), caller.getUUID());
        } catch (Throwable ignored) {}
    }

    private static void addPlayerToGroup(ServerPlayer player, Object group) {
        if (serverApi == null || group == null) return;
        try {
            Method getConn = serverApi.getClass().getMethod("getConnectionOf", UUID.class);
            Object conn = getConn.invoke(serverApi, player.getUUID());
            if (conn == null) return;
            Class<?> groupClass = Class.forName("de.maxhenkel.voicechat.api.Group");
            Method setGroup = conn.getClass().getMethod("setGroup", groupClass);
            setGroup.invoke(conn, group);
        } catch (Throwable ignored) {}
    }

    public static void acceptCall(ServerPlayer target, UUID callerUuid) {
        Object group = groups.get(callerUuid);
        if (group != null) addPlayerToGroup(target, group);
    }

    public static UUID endCall(UUID player) {
        UUID other = callPairs.remove(player);
        if (other == null) return null;
        callPairs.remove(other);
        UUID groupOwner = groups.containsKey(player) ? player : other;
        Object group = groups.remove(groupOwner);
        if (group != null) {
            removePlayerFromGroup(player, group);
            removePlayerFromGroup(other, group);
        }
        return other;
    }

    private static void removePlayerFromGroup(UUID playerUuid, Object group) {
        if (serverApi == null) return;
        try {
            Method getConn = serverApi.getClass().getMethod("getConnectionOf", UUID.class);
            Object conn = getConn.invoke(serverApi, playerUuid);
            if (conn == null) return;
            Class<?> groupClass = Class.forName("de.maxhenkel.voicechat.api.Group");
            Method setGroup = conn.getClass().getMethod("setGroup", groupClass);
            setGroup.invoke(conn, (Object) null);
        } catch (Throwable ignored) {}
    }
}