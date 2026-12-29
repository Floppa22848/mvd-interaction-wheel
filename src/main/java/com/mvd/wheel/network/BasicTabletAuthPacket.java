package com.mvd.wheel.network;

import com.mvd.wheel.world.MvdWorldData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

public class BasicTabletAuthPacket {
    private final String password;
    public BasicTabletAuthPacket(String password) { this.password = password; }
    public static void encode(BasicTabletAuthPacket p, FriendlyByteBuf buf) { buf.writeUtf(p.password, 64); }
    public static BasicTabletAuthPacket decode(FriendlyByteBuf buf) { return new BasicTabletAuthPacket(buf.readUtf(64)); }
    public static void handle(BasicTabletAuthPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender(); if (sender == null) return;
            MvdWorldData wd = MvdWorldData.get(sender.server);
            if (!wd.isRegistered()) {
                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender), new BasicTabletAuthResultPacket(false, "Сначала зарегистрируйте базу правительственного уровня", ""));
                return;
            }
            if (!wd.checkPassword(sender.getUUID(), p.password)) {
                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender), new BasicTabletAuthResultPacket(false, "Доступ запрещён", ""));
                return;
            }
            CompoundTag docs = wd.getDocs(sender.getUUID());
            String rank = docs.getCompound("GovId").getString("Rank");
            if (rank == null || rank.trim().isEmpty()) rank = "Без звания";
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender), new BasicTabletAuthResultPacket(true, "OK", rank));
        });
        ctx.get().setPacketHandled(true);
    }
}