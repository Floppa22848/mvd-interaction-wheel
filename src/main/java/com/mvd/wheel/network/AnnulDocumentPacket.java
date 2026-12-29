package com.mvd.wheel.network;

import com.mvd.wheel.capability.ModCapabilities;
import com.mvd.wheel.capability.PlayerDocuments;
import com.mvd.wheel.world.MvdWorldData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.UUID;
import java.util.function.Supplier;

public class AnnulDocumentPacket {
    private final UUID target; private final int docType; private final String reason;
    public AnnulDocumentPacket(UUID target, int docType, String reason) { this.target = target; this.docType = docType; this.reason = reason == null ? "" : reason; }
    public static void encode(AnnulDocumentPacket p, FriendlyByteBuf buf) { buf.writeUUID(p.target); buf.writeInt(p.docType); buf.writeUtf(p.reason, 128); }
    public static AnnulDocumentPacket decode(FriendlyByteBuf buf) { return new AnnulDocumentPacket(buf.readUUID(), buf.readInt(), buf.readUtf(128)); }
    private static String tagName(int t) { return switch (t) { case 0 -> "Passport"; case 1 -> "License"; case 2 -> "WeaponLicense"; case 3 -> "GovId"; default -> "Passport"; }; }
    private static String title(int t) { return switch (t) { case 0 -> "Паспорт"; case 1 -> "Права"; case 2 -> "Лицензия на оружие"; case 3 -> "Удостоверение"; default -> "Документ"; }; }
    public static void handle(AnnulDocumentPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender(); if (sender == null) return;
            MvdWorldData wd = MvdWorldData.get(sender.server);
            ServerPlayer online = sender.server.getPlayerList().getPlayer(p.target);
            String targetName = online != null ? online.getName().getString() : wd.getKnownName(p.target);
            if (targetName == null) targetName = "Неизвестно";
            CompoundTag docs = wd.getDocs(p.target);
            if (docs.isEmpty()) docs = new PlayerDocuments().serializeNBT();
            String tn = tagName(p.docType);
            CompoundTag doc = docs.getCompound(tn);
            if (doc.isEmpty()) { sender.sendSystemMessage(Component.literal("§cДокумент не найден")); return; }
            doc.putBoolean("Annulled", true);
            doc.putString("AnnulReason", p.reason);
            docs.put(tn, doc);
            wd.setDocs(p.target, docs);
            var finalDocs = docs; if (online != null) online.getCapability(ModCapabilities.PLAYER_DOCS).ifPresent(d -> d.deserializeNBT(finalDocs));
            wd.addKnownPlayer(p.target, targetName);
            wd.addHistory(sender.getName().getString(), sender.getUUID(), targetName, p.target, "DOC_ANNUL", title(p.docType) + ": " + p.reason);
            sender.sendSystemMessage(Component.literal("§eДокумент аннулирован: " + title(p.docType) + " (" + targetName + ")"));
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender), new WheelDataPacket(p.target, docs));
        });
        ctx.get().setPacketHandled(true);
    }
}