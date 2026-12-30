package com.mvd.wheel.network;

import com.mvd.wheel.capability.ModCapabilities;
import com.mvd.wheel.world.MvdWorldData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

public class PhoneDirectoryRequestPacket {
    public static void encode(PhoneDirectoryRequestPacket p, FriendlyByteBuf buf) {}
    public static PhoneDirectoryRequestPacket decode(FriendlyByteBuf buf) { return new PhoneDirectoryRequestPacket(); }

    public static void handle(PhoneDirectoryRequestPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;
            ListTag list = new ListTag();
            for (ServerPlayer sp : sender.server.getPlayerList().getPlayers()) {
                CompoundTag t = new CompoundTag();
                t.putUUID("UUID", sp.getUUID());
                t.putString("Name", sp.getName().getString());
                final String[] num = {""};
                sp.getCapability(ModCapabilities.PLAYER_DOCS).ifPresent(d -> num[0] = d.getPhoneNumber());
                t.putString("Number", num[0]);
                list.add(t);
            }
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender), new PhoneDirectoryPacket(list));
        });
        ctx.get().setPacketHandled(true);
    }
}