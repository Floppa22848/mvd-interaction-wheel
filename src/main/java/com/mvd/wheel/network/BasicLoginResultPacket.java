package com.mvd.wheel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class BasicLoginResultPacket {
    private final int rank;

    public BasicLoginResultPacket(int rank) { this.rank = rank; }

    public static void encode(BasicLoginResultPacket p, FriendlyByteBuf buf) {
        buf.writeInt(p.rank);
    }

    public static BasicLoginResultPacket decode(FriendlyByteBuf buf) {
        return new BasicLoginResultPacket(buf.readInt());
    }

    public static void handle(BasicLoginResultPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                com.mvd.wheel.client.ClientAccessHandler.openBasicTablet(p.rank)
            )
        );
        ctx.get().setPacketHandled(true);
    }
}