package com.mvd.wheel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class CallResultPacket {
    private final boolean success;
    private final String message;
    public CallResultPacket(boolean success, String message) {
        this.success = success;
        this.message = message == null ? "" : message;
    }
    public static void encode(CallResultPacket p, FriendlyByteBuf buf) {
        buf.writeBoolean(p.success);
        buf.writeUtf(p.message, 128);
    }
    public static CallResultPacket decode(FriendlyByteBuf buf) {
        return new CallResultPacket(buf.readBoolean(), buf.readUtf(128));
    }
    public static void handle(CallResultPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                com.mvd.wheel.client.ClientPacketHandler.handleCallResult(p.success, p.message))
        );
        ctx.get().setPacketHandled(true);
    }
}