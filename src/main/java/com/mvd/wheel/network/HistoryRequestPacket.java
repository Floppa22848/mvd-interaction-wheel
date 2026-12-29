package com.mvd.wheel.network;

import com.mvd.wheel.world.MvdWorldData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

public class HistoryRequestPacket {
    public static void encode(HistoryRequestPacket p, FriendlyByteBuf buf) {}
    public static HistoryRequestPacket decode(FriendlyByteBuf buf) { return new HistoryRequestPacket(); }
    public static void handle(HistoryRequestPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender(); if (sender == null) return;
            MvdWorldData data = MvdWorldData.get(sender.server);
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender), new HistoryPacket(data.getHistory()));
        });
        ctx.get().setPacketHandled(true);
    }
}