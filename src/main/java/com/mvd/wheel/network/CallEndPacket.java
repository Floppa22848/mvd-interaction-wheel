package com.mvd.wheel.network;

import com.mvd.wheel.world.VoiceCallManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.UUID;
import java.util.function.Supplier;

public class CallEndPacket {
    public static void encode(CallEndPacket p, FriendlyByteBuf buf) {}
    public static CallEndPacket decode(FriendlyByteBuf buf) { return new CallEndPacket(); }

    public static void handle(CallEndPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;
            UUID other = VoiceCallManager.endCall(sender.getUUID());
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender), new CallEndedPacket());
            if (other != null) {
                ServerPlayer otherPlayer = sender.server.getPlayerList().getPlayer(other);
                if (otherPlayer != null) {
                    ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> otherPlayer), new CallEndedPacket());
                }
            }
        });
        ctx.get().setPacketHandled(true);
    }
}