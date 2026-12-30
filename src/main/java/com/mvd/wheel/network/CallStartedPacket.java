package com.mvd.wheel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class CallStartedPacket {
    private final String otherName;
    private final boolean incoming;

    public CallStartedPacket(String otherName, boolean incoming) {
        this.otherName = otherName == null ? "" : otherName;
        this.incoming = incoming;
    }

    public static void encode(CallStartedPacket p, FriendlyByteBuf buf) {
        buf.writeUtf(p.otherName, 64);
        buf.writeBoolean(p.incoming);
    }

    public static CallStartedPacket decode(FriendlyByteBuf buf) {
        return new CallStartedPacket(buf.readUtf(64), buf.readBoolean());
    }

    public static void handle(CallStartedPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                com.mvd.wheel.client.ClientPacketHandler.handleCallStarted(p.otherName, p.incoming))
        );
        ctx.get().setPacketHandled(true);
    }
}