package com.mvd.wheel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class CallEndedPacket {
    public static void encode(CallEndedPacket p, FriendlyByteBuf buf) {}
    public static CallEndedPacket decode(FriendlyByteBuf buf) { return new CallEndedPacket(); }

    public static void handle(CallEndedPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                com.mvd.wheel.client.ClientPacketHandler.handleCallEnded())
        );
        ctx.get().setPacketHandled(true);
    }
}