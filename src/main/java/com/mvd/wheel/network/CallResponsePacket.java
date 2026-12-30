package com.mvd.wheel.network;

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
            if (caller == null) return;
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> caller),
                    new CallResultPacket(true, p.accepted ? "Звонок принят" : "Звонок отклонён"));
        });
        ctx.get().setPacketHandled(true);
    }
}