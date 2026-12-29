package com.mvd.wheel.network;

import com.mvd.wheel.capability.ModCapabilities;
import com.mvd.wheel.capability.PlayerDocuments;
import com.mvd.wheel.world.MvdWorldData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.UUID;
import java.util.function.Supplier;

public class FinePacket {
    private final UUID target; private final int action; private final int index; private final CompoundTag data;
    public FinePacket(UUID target, int action, int index, CompoundTag data) { this.target = target; this.action = action; this.index = index; this.data = data; }
    public static void encode(FinePacket p, FriendlyByteBuf buf) { buf.writeUUID(p.target); buf.writeInt(p.action); buf.writeInt(p.index); buf.writeNbt(p.data); }
    public static FinePacket decode(FriendlyByteBuf buf) { return new FinePacket(buf.readUUID(), buf.readInt(), buf.readInt(), buf.readNbt()); }
    public static void handle(FinePacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender(); if (sender == null) return;
            MvdWorldData wd = MvdWorldData.get(sender.server);
            ServerPlayer online = sender.server.getPlayerList().getPlayer(p.target);
            String targetName = online != null ? online.getName().getString() : wd.getKnownName(p.target);
            if (targetName == null) targetName = "Неизвестно";
            CompoundTag docs = wd.getDocs(p.target);
            if (docs.isEmpty()) docs = new PlayerDocuments().serializeNBT();
            ListTag fines = docs.getList("Fines", 10);
            String actionName = "";
            String details = "";
            if (p.action == 0 && p.data != null) {
                fines.add(p.data.copy());
                actionName = "FINE_ADD";
                details = p.data.getString("Article") + " " + p.data.getString("Amount") + "р";
            } else if (p.action == 1 && p.index >= 0 && p.index < fines.size()) {
                CompoundTag f = fines.getCompound(p.index);
                f.putBoolean("Paid", !f.getBoolean("Paid"));
                fines.set(p.index, f);
                actionName = "FINE_TOGGLE";
                details = f.getString("Article");
            } else if (p.action == 2 && p.index >= 0 && p.index < fines.size()) {
                CompoundTag f = fines.getCompound(p.index);
                actionName = "FINE_DELETE";
                details = f.getString("Article");
                fines.remove(p.index);
            }
            docs.put("Fines", fines);
            wd.setDocs(p.target, docs);
            wd.addKnownPlayer(p.target, targetName);
            var finalDocs = docs;
            if (online != null) online.getCapability(ModCapabilities.PLAYER_DOCS).ifPresent(d -> d.deserializeNBT(finalDocs));
            if (!actionName.isEmpty()) wd.addHistory(sender.getName().getString(), sender.getUUID(), targetName, p.target, actionName, details);
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender), new WheelDataPacket(p.target, docs));
        });
        ctx.get().setPacketHandled(true);
    }
}