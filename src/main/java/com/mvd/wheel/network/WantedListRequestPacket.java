package com.mvd.wheel.network;

import com.mvd.wheel.world.MvdWorldData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

public class WantedListRequestPacket {
    public static void encode(WantedListRequestPacket p, FriendlyByteBuf buf) {}

    public static WantedListRequestPacket decode(FriendlyByteBuf buf) {
        return new WantedListRequestPacket();
    }

    public static void handle(WantedListRequestPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;
            MvdWorldData data = MvdWorldData.get(sender.server);
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender),
                    new WantedListPacket(data.getWanted()));
        });
        ctx.get().setPacketHandled(true);
    }
}