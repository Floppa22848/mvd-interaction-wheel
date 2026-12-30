package com.mvd.wheel.world;

import de.maxhenkel.voicechat.api.Group;
import de.maxhenkel.voicechat.api.VoicechatConnection;
import de.maxhenkel.voicechat.api.VoicechatServerApi;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class VoiceCallManager {
    private static final Map<UUID, UUID> callPairs = new HashMap<>();
    private static final Map<UUID, Group> groups = new HashMap<>();
    private static VoicechatServerApi serverApi;

    public static void setServerApi(VoicechatServerApi api) {
        serverApi = api;
    }

    public static void startCall(ServerPlayer caller, ServerPlayer target) {
        if (serverApi == null) return;
        Group group = serverApi.groupBuilder()
                .setPersistent(false)
                .setName("Call_" + caller.getName().getString())
                .setType(Group.Type.NORMAL)
                .build();
        if (group == null) return;
        addPlayerToGroup(caller, group);
        groups.put(caller.getUUID(), group);
        callPairs.put(caller.getUUID(), target.getUUID());
        callPairs.put(target.getUUID(), caller.getUUID());
    }

    public static void acceptCall(ServerPlayer target, UUID callerUuid) {
        if (serverApi == null) return;
        Group group = groups.get(callerUuid);
        if (group == null) return;
        addPlayerToGroup(target, group);
    }

    private static void addPlayerToGroup(ServerPlayer player, Group group) {
        if (serverApi == null) return;
        VoicechatConnection connection = serverApi.getConnectionOf(player.getUUID());
        if (connection != null) {
            connection.setGroup(group);
        }
    }

    public static UUID endCall(UUID player) {
        UUID other = callPairs.remove(player);
        if (other == null) return null;
        callPairs.remove(other);
        UUID groupOwner = groups.containsKey(player) ? player : other;
        Group group = groups.remove(groupOwner);
        if (serverApi != null && group != null) {
            removePlayerFromGroup(player, group);
            removePlayerFromGroup(other, group);
        }
        return other;
    }

    private static void removePlayerFromGroup(UUID playerUuid, Group group) {
        if (serverApi == null) return;
        VoicechatConnection connection = serverApi.getConnectionOf(playerUuid);
        if (connection != null) {
            connection.setGroup(null);
        }
    }
}