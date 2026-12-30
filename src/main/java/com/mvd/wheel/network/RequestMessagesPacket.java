package com.mvd.wheel.network;

import com.mvd.wheel.capability.ModCapabilities;
import com.mvd.wheel.world.MvdWorldData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

public class RequestMessagesPacket {
    public static void encode(RequestMessagesPacket p, FriendlyByteBuf buf) {}
    public static RequestMessagesPacket decode(FriendlyByteBuf buf) { return new RequestMessagesPacket(); }

    public static void handle(RequestMessagesPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;
            sender.getCapability(ModCapabilities.PLAYER_DOCS).ifPresent(docs -> {
                String num = docs.getPhoneNumber();
                MvdWorldData wd = MvdWorldData.get(sender.server);
                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender),
                        new MessagesPacket(wd.getMessagesFor(num)));
            });
        });
        ctx.get().setPacketHandled(true);
    }
}