package com.mvd.wheel.network;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class HistoryPacket {
    private final ListTag history;
    public HistoryPacket(ListTag history) { this.history = history == null ? new ListTag() : history; }
    public static void encode(HistoryPacket p, FriendlyByteBuf buf) {
        CompoundTag tag = new CompoundTag(); tag.put("History", p.history); buf.writeNbt(tag);
    }
    public static HistoryPacket decode(FriendlyByteBuf buf) {
        CompoundTag tag = buf.readNbt();
        return new HistoryPacket(tag == null ? new ListTag() : tag.getList("History", 10));
    }
    public static void handle(HistoryPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.mvd.wheel.client.ClientPacketHandler.handleHistory(p.history)));
        ctx.get().setPacketHandled(true);
    }
}