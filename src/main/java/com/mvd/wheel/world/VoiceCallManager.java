package com.mvd.wheel.world;

import de.maxhenkel.voicechat.api.Group;
import de.maxhenkel.voicechat.api.VoicechatApi;
import de.maxhenkel.voicechat.api.VoicechatServerApi;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class VoiceCallManager {
    private static final Map<UUID, UUID> callPairs = new HashMap<>();
    private static final Map<UUID, Group> groups = new HashMap<>();

    private static VoicechatServerApi getApi() {
        try {
            return VoicechatApi.instance().getServerApi();
        } catch (Throwable t) {
            return null;
        }
    }

    public static void startCall(ServerPlayer caller, ServerPlayer target) {
        VoicechatServerApi api = getApi();
        if (api == null) return;
        Group group = api.createGroup(Group.Type.NORMAL, "Call", null, false);
        if (group == null) return;
        api.addPlayerToGroup(group, caller.getUUID());
        groups.put(caller.getUUID(), group);
        callPairs.put(caller.getUUID(), target.getUUID());
        callPairs.put(target.getUUID(), caller.getUUID());
    }

    public static void acceptCall(ServerPlayer target, UUID callerUuid) {
        VoicechatServerApi api = getApi();
        if (api == null) return;
        Group group = groups.get(callerUuid);
        if (group == null) return;
        api.addPlayerToGroup(group, target.getUUID());
    }

    public static UUID endCall(UUID player) {
        UUID other = callPairs.remove(player);
        if (other == null) return null;
        callPairs.remove(other);
        UUID callerUuid = groups.containsKey(player) ? player : other;
        Group group = groups.remove(callerUuid);
        VoicechatServerApi api = getApi();
        if (api != null && group != null) {
            api.removePlayerFromGroup(group, player);
            api.removePlayerFromGroup(group, other);
        }
        return other;
    }
}