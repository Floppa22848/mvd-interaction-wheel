package com.mvd.wheel.network;

import com.mvd.wheel.world.MvdWorldData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

public class BasicPlayersRequestPacket {
    public static void encode(BasicPlayersRequestPacket p, FriendlyByteBuf buf) {}
    public static BasicPlayersRequestPacket decode(FriendlyByteBuf buf) { return new BasicPlayersRequestPacket(); }
    public static void handle(BasicPlayersRequestPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender(); if (sender == null) return;
            MvdWorldData data = MvdWorldData.get(sender.server);
            Map<UUID, String> map = new LinkedHashMap<>();
            for (ServerPlayer sp : sender.server.getPlayerList().getPlayers()) {
                map.put(sp.getUUID(), sp.getName().getString());
                data.addKnownPlayer(sp.getUUID(), sp.getName().getString());
            }
            for (int i = 0; i < data.getKnownPlayers().size(); i++) {
                var t = data.getKnownPlayers().getCompound(i);
                if (t.hasUUID("UUID")) map.putIfAbsent(t.getUUID("UUID"), t.getString("Name"));
            }
            List<UUID> uuids = new ArrayList<>(map.keySet());
            List<String> names = new ArrayList<>(map.values());
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender), new BasicPlayersListPacket(uuids, names));
        });
        ctx.get().setPacketHandled(true);
    }
}