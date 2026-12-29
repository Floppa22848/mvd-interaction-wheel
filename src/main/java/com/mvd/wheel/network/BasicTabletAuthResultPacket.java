package com.mvd.wheel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class BasicTabletAuthResultPacket {
    private final boolean success; private final String message; private final String rank;
    public BasicTabletAuthResultPacket(boolean success, String message, String rank) { this.success = success; this.message = message == null ? "" : message; this.rank = rank == null ? "" : rank; }
    public static void encode(BasicTabletAuthResultPacket p, FriendlyByteBuf buf) { buf.writeBoolean(p.success); buf.writeUtf(p.message, 128); buf.writeUtf(p.rank, 64); }
    public static BasicTabletAuthResultPacket decode(FriendlyByteBuf buf) { return new BasicTabletAuthResultPacket(buf.readBoolean(), buf.readUtf(128), buf.readUtf(64)); }
    public static void handle(BasicTabletAuthResultPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.mvd.wheel.client.ClientPacketHandler.handleBasicTabletAuth(p.success, p.message, p.rank)));
        ctx.get().setPacketHandled(true);
    }
}