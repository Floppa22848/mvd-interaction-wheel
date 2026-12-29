package com.mvd.wheel.network;

import com.mvd.wheel.capability.ModCapabilities;
import com.mvd.wheel.capability.PlayerDocuments;
import com.mvd.wheel.world.MvdWorldData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public class SaveDraftPacket {
    private final UUID target; private final int docType; private final CompoundTag data;
    public SaveDraftPacket(UUID target, int docType, CompoundTag data) { this.target = target; this.docType = docType; this.data = data; }
    public static void encode(SaveDraftPacket p, FriendlyByteBuf buf) { buf.writeUUID(p.target); buf.writeInt(p.docType); buf.writeNbt(p.data); }
    public static SaveDraftPacket decode(FriendlyByteBuf buf) { return new SaveDraftPacket(buf.readUUID(), buf.readInt(), buf.readNbt()); }
    private static String draftName(int t) { return switch (t) { case 0 -> "DraftPassport"; case 1 -> "DraftLicense"; case 2 -> "DraftWeapon"; case 3 -> "DraftGovId"; default -> "DraftPassport"; }; }
    public static void handle(SaveDraftPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender(); if (sender == null) return;
            MvdWorldData wd = MvdWorldData.get(sender.server);
            CompoundTag docs = wd.getDocs(p.target);
            if (docs.isEmpty()) docs = new PlayerDocuments().serializeNBT();
            docs.put(draftName(p.docType), p.data.copy());
            wd.setDocs(p.target, docs);
            ServerPlayer online = sender.server.getPlayerList().getPlayer(p.target);
            var finalDocs = docs;
            if (online != null) online.getCapability(ModCapabilities.PLAYER_DOCS).ifPresent(d -> d.deserializeNBT(finalDocs));
        });
        ctx.get().setPacketHandled(true);
    }
}