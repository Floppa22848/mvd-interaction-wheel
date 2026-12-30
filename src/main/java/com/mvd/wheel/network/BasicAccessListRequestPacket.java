package com.mvd.wheel.network;

import com.mvd.wheel.world.MvdWorldData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

public class BasicAccessListRequestPacket {
    public static void encode(BasicAccessListRequestPacket p, FriendlyByteBuf buf) {}
    public static BasicAccessListRequestPacket decode(FriendlyByteBuf buf) { return new BasicAccessListRequestPacket(); }

    public static void handle(BasicAccessListRequestPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;
            MvdWorldData data = MvdWorldData.get(sender.server);
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender),
                    new BasicAccessListPacket(data.getBasicUsers()));
        });
        ctx.get().setPacketHandled(true);
    }
}