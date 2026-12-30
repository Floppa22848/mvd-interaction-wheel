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

public class TabletAuthPacket {
    private final String password;
    public TabletAuthPacket(String password) { this.password = password; }
    public static void encode(TabletAuthPacket p, FriendlyByteBuf buf) { buf.writeUtf(p.password, 64); }
    public static TabletAuthPacket decode(FriendlyByteBuf buf) { return new TabletAuthPacket(buf.readUtf(64)); }
    public static void handle(TabletAuthPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender(); if (sender == null) return;
            if (p.password.length() < 4) {
                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender), new TabletAuthResultPacket(false, "Пароль минимум 4 символа", new ArrayList<>(), new ArrayList<>()));
                return;
            }
            MvdWorldData data = MvdWorldData.get(sender.server);
            boolean isBasic = false;
            boolean isBasic = false;
            if (!data.isRegistered()) data.register(sender.getUUID(), p.password);
            else if (!data.checkPassword(sender.getUUID(), p.password)) {
                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender), new TabletAuthResultPacket(false, "Доступ запрещён", new ArrayList<>(), new ArrayList<>()));
                return;
            }
            Map<UUID, String> map = new LinkedHashMap<>();
            for (ServerPlayer sp : sender.server.getPlayerList().getPlayers()) {
                map.put(sp.getUUID(), sp.getName().getString());
                data.addKnownPlayer(sp.getUUID(), sp.getName().getString());
            }
            for (int i = 0; i < data.getKnownPlayers().size(); i++) {
                var t = data.getKnownPlayers().getCompound(i);
                if (t.hasUUID("UUID")) map.putIfAbsent(t.getUUID("UUID"), t.getString("Name"));
            }
            data.addKnownPlayer(sender.getUUID(), sender.getName().getString());
            List<UUID> uuids = new ArrayList<>(map.keySet());
            List<String> names = new ArrayList<>(map.values());
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender), new TabletAuthResultPacket(true, "OK", (isBasic ? 1 : uuids), names));
        });
        ctx.get().setPacketHandled(true);
    }
}