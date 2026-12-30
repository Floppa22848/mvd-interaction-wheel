package com.mvd.wheel.network;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class MessagesPacket {
    private final ListTag messages;

    public MessagesPacket(ListTag messages) { this.messages = messages == null ? new ListTag() : messages; }

    public static void encode(MessagesPacket p, FriendlyByteBuf buf) {
        CompoundTag tag = new CompoundTag();
        tag.put("Messages", p.messages);
        buf.writeNbt(tag);
    }

    public static MessagesPacket decode(FriendlyByteBuf buf) {
        CompoundTag tag = buf.readNbt();
        ListTag list = tag == null ? new ListTag() : tag.getList("Messages", 10);
        return new MessagesPacket(list);
    }

    public static void handle(MessagesPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                com.mvd.wheel.client.ClientPacketHandler.handleMessages(p.messages)
            )
        );
        ctx.get().setPacketHandled(true);
    }
}