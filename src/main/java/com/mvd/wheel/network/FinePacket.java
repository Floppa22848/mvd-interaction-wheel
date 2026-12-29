package com.mvd.wheel.network;

import com.mvd.wheel.capability.ModCapabilities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.UUID;
import java.util.function.Supplier;

public class FinePacket {
    private final UUID target;
    private final int action; // 0 = add, 1 = toggle paid, 2 = delete
    private final int index;
    private final CompoundTag data;

    public FinePacket(UUID target, int action, int index, CompoundTag data) {
        this.target = target;
        this.action = action;
        this.index = index;
        this.data = data;
    }

    public static void encode(FinePacket p, FriendlyByteBuf buf) {
        buf.writeUUID(p.target);
        buf.writeInt(p.action);
        buf.writeInt(p.index);
        buf.writeNbt(p.data);
    }

    public static FinePacket decode(FriendlyByteBuf buf) {
        return new FinePacket(buf.readUUID(), buf.readInt(), buf.readInt(), buf.readNbt());
    }

    public static void handle(FinePacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;
            ServerPlayer target = sender.server.getPlayerList().getPlayer(p.target);
            if (target == null) return;
            target.getCapability(ModCapabilities.PLAYER_DOCS).ifPresent(docs -> {
                ListTag fines = docs.getFines();
                if (p.action == 0 && p.data != null) {
                    fines.add(p.data.copy());
                } else if (p.action == 1 && p.index >= 0 && p.index < fines.size()) {
                    CompoundTag f = fines.getCompound(p.index);
                    f.putBoolean("Paid", !f.getBoolean("Paid"));
                    fines.set(p.index, f);
                } else if (p.action == 2 && p.index >= 0 && p.index < fines.size()) {
                    fines.remove(p.index);
                }
                docs.setFines(fines);
                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender),
                        new WheelDataPacket(p.target, docs.serializeNBT()));
            });
        });
        ctx.get().setPacketHandled(true);
    }
}