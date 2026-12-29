package com.mvd.wheel.network;

import com.mvd.wheel.capability.ModCapabilities;
import com.mvd.wheel.capability.PlayerDocuments;
import com.mvd.wheel.world.MvdWorldData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.UUID;
import java.util.function.Supplier;

public class DocConsentResponsePacket {
    private final UUID requesterUuid; private final int docType; private final boolean allowed;
    public DocConsentResponsePacket(UUID requesterUuid, int docType, boolean allowed) { this.requesterUuid = requesterUuid; this.docType = docType; this.allowed = allowed; }
    public static void encode(DocConsentResponsePacket p, FriendlyByteBuf buf) { buf.writeUUID(p.requesterUuid); buf.writeInt(p.docType); buf.writeBoolean(p.allowed); }
    public static DocConsentResponsePacket decode(FriendlyByteBuf buf) { return new DocConsentResponsePacket(buf.readUUID(), buf.readInt(), buf.readBoolean()); }
    public static void handle(DocConsentResponsePacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer target = ctx.get().getSender(); if (target == null) return;
            ServerPlayer requester = target.server.getPlayerList().getPlayer(p.requesterUuid);
            if (requester == null) return;
            if (!p.allowed) {
                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> requester),
                        new DocViewResultPacket(target.getUUID(), p.docType, false, target.getName().getString() + " отказался показывать документ", new CompoundTag()));
                return;
            }
            MvdWorldData wd = MvdWorldData.get(target.server);
            CompoundTag docs = wd.getDocs(target.getUUID());
            if (docs.isEmpty()) docs = target.getCapability(ModCapabilities.PLAYER_DOCS).map(PlayerDocuments::serializeNBT).orElseGet(() -> new PlayerDocuments().serializeNBT());
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> requester), new DocViewResultPacket(target.getUUID(), p.docType, true, "", docs));
        });
        ctx.get().setPacketHandled(true);
    }
}