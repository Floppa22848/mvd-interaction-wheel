package com.mvd.wheel.network;

import com.mvd.wheel.world.VoiceCallManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.UUID;
import java.util.function.Supplier;

public class CallResponsePacket {
    private final UUID callerUuid;
    private final boolean accepted;
    public CallResponsePacket(UUID callerUuid, boolean accepted) {
        this.callerUuid = callerUuid;
        this.accepted = accepted;
    }
    public static void encode(CallResponsePacket p, FriendlyByteBuf buf) {
        buf.writeUUID(p.callerUuid);
        buf.writeBoolean(p.accepted);
    }
    public static CallResponsePacket decode(FriendlyByteBuf buf) {
        return new CallResponsePacket(buf.readUUID(), buf.readBoolean());
    }
    public static void handle(CallResponsePacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;
            ServerPlayer caller = sender.server.getPlayerList().getPlayer(p.callerUuid);
            if (p.accepted) {
                VoiceCallManager.acceptCall(sender, p.callerUuid);
                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender),
                        new CallStartedPacket(caller != null ? caller.getName().getString() : "Собеседник", true));
            } else {
                VoiceCallManager.endCall(p.callerUuid);
                if (caller != null) {
                    ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> caller), new CallEndedPacket());
                }
            }
        });
        ctx.get().setPacketHandled(true);
    }
}