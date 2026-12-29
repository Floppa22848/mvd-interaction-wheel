package com.mvd.wheel.network;

import com.mvd.wheel.world.MvdWorldData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.util.function.Supplier;

public class WantedActionPacket {
    private final UUID target; private final String name; private final String reason; private final int action;
    public WantedActionPacket(UUID target, String name, String reason, int action) {
        this.target = target; this.name = name == null ? "" : name; this.reason = reason == null ? "" : reason; this.action = action;
    }
    public static void encode(WantedActionPacket p, FriendlyByteBuf buf) { buf.writeUUID(p.target); buf.writeUtf(p.name, 64); buf.writeUtf(p.reason, 128); buf.writeInt(p.action); }
    public static WantedActionPacket decode(FriendlyByteBuf buf) { return new WantedActionPacket(buf.readUUID(), buf.readUtf(64), buf.readUtf(128), buf.readInt()); }
    public static void handle(WantedActionPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender(); if (sender == null) return;
            MvdWorldData data = MvdWorldData.get(sender.server);
            String targetName = p.name;
            if (targetName.isEmpty()) {
                ServerPlayer online = sender.server.getPlayerList().getPlayer(p.target);
                targetName = online != null ? online.getName().getString() : data.getKnownName(p.target);
                if (targetName == null) targetName = "Неизвестно";
            }
            if (p.action == 0) {
                String date = LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
                data.addWanted(p.target, targetName, p.reason.isEmpty() ? "Не указана" : p.reason, date);
                data.addKnownPlayer(p.target, targetName);
                data.addHistory(sender.getName().getString(), sender.getUUID(), targetName, p.target, "WANTED_ADD", p.reason);
            } else if (p.action == 1) {
                data.removeWanted(p.target);
                data.addHistory(sender.getName().getString(), sender.getUUID(), targetName, p.target, "WANTED_REMOVE", "");
            }
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender), new WantedListPacket(data.getWanted()));
        });
        ctx.get().setPacketHandled(true);
    }
}