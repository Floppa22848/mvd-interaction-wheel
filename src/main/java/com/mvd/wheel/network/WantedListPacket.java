package com.mvd.wheel.network;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class WantedListPacket {
    private final ListTag wanted;

    public WantedListPacket(ListTag wanted) {
        this.wanted = wanted == null ? new ListTag() : wanted;
    }

    public static void encode(WantedListPacket p, FriendlyByteBuf buf) {
        CompoundTag tag = new CompoundTag();
        tag.put("Wanted", p.wanted);
        buf.writeNbt(tag);
    }

    public static WantedListPacket decode(FriendlyByteBuf buf) {
        CompoundTag tag = buf.readNbt();
        ListTag list = tag == null ? new ListTag() : tag.getList("Wanted", 10);
        return new WantedListPacket(list);
    }

    public static void handle(WantedListPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                com.mvd.wheel.client.ClientPacketHandler.handleWantedList(p.wanted)
            )
        );
        ctx.get().setPacketHandled(true);
    }
}