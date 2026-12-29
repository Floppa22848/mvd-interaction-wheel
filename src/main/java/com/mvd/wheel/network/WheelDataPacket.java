package com.mvd.wheel.network;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public class WheelDataPacket {
    private final UUID target;
    private final CompoundTag data;

    public WheelDataPacket(UUID target, CompoundTag data) {
        this.target = target;
        this.data = data;
    }

    public static void encode(WheelDataPacket p, FriendlyByteBuf buf) {
        buf.writeUUID(p.target);
        buf.writeNbt(p.data);
    }

    public static WheelDataPacket decode(FriendlyByteBuf buf) {
        return new WheelDataPacket(buf.readUUID(), buf.readNbt());
    }

    public static void handle(WheelDataPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                com.mvd.wheel.client.ClientPacketHandler.handleWheelData(p.target, p.data)
            )
        );
        ctx.get().setPacketHandled(true);
    }
}