package com.mvd.wheel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public class IncomingCallPacket {
    private final String fromName;
    private final String fromNumber;
    private final UUID fromUuid;
    public IncomingCallPacket(String fromName, String fromNumber, UUID fromUuid) {
        this.fromName = fromName == null ? "" : fromName;
        this.fromNumber = fromNumber == null ? "" : fromNumber;
        this.fromUuid = fromUuid;
    }
    public static void encode(IncomingCallPacket p, FriendlyByteBuf buf) {
        buf.writeUtf(p.fromName, 64);
        buf.writeUtf(p.fromNumber, 16);
        buf.writeUUID(p.fromUuid);
    }
    public static IncomingCallPacket decode(FriendlyByteBuf buf) {
        return new IncomingCallPacket(buf.readUtf(64), buf.readUtf(16), buf.readUUID());
    }
    public static void handle(IncomingCallPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                com.mvd.wheel.client.ClientPacketHandler.handleIncomingCall(p.fromName, p.fromNumber, p.fromUuid))
        );
        ctx.get().setPacketHandled(true);
    }
}