package com.mvd.wheel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

public class RequestBasicPlayersPacket {
    public static void encode(RequestBasicPlayersPacket p, FriendlyByteBuf buf) {}
    public static RequestBasicPlayersPacket decode(FriendlyByteBuf buf) { return new RequestBasicPlayersPacket(); }

    public static void handle(RequestBasicPlayersPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;
            List<UUID> uuids = new ArrayList<>();
            List<String> names = new ArrayList<>();
            for (ServerPlayer sp : sender.server.getPlayerList().getPlayers()) {
                uuids.add(sp.getUUID());
                names.add(sp.getName().getString());
            }
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender),
                    new BasicPlayersListPacket(uuids, names));
        });
        ctx.get().setPacketHandled(true);
    }
}