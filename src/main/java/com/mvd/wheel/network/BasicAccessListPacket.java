package com.mvd.wheel.network;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class BasicAccessListPacket {
    private final ListTag list;

    public BasicAccessListPacket(ListTag list) { this.list = list == null ? new ListTag() : list; }

    public static void encode(BasicAccessListPacket p, FriendlyByteBuf buf) {
        CompoundTag tag = new CompoundTag();
        tag.put("BasicUsers", p.list);
        buf.writeNbt(tag);
    }

    public static BasicAccessListPacket decode(FriendlyByteBuf buf) {
        CompoundTag tag = buf.readNbt();
        ListTag list = tag == null ? new ListTag() : tag.getList("BasicUsers", 10);
        return new BasicAccessListPacket(list);
    }

    public static void handle(BasicAccessListPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                com.mvd.wheel.client.ClientAccessHandler.handleAccessList(p.list)
            )
        );
        ctx.get().setPacketHandled(true);
    }
}