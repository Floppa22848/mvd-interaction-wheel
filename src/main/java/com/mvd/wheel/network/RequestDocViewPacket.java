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

public class RequestDocViewPacket {
    private final UUID target; private final int docType;
    public RequestDocViewPacket(UUID target, int docType) { this.target = target; this.docType = docType; }
    public static void encode(RequestDocViewPacket p, FriendlyByteBuf buf) { buf.writeUUID(p.target); buf.writeInt(p.docType); }
    public static RequestDocViewPacket decode(FriendlyByteBuf buf) { return new RequestDocViewPacket(buf.readUUID(), buf.readInt()); }
    public static void handle(RequestDocViewPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender(); if (sender == null) return;
            ServerPlayer target = sender.server.getPlayerList().getPlayer(p.target);
            if (target == null) {
                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender), new DocViewResultPacket(p.target, p.docType, false, "Игрок не в сети", new CompoundTag()));
                return;
            }
            if (target.getUUID().equals(sender.getUUID())) {
                MvdWorldData wd = MvdWorldData.get(sender.server);
                CompoundTag docs = wd.getDocs(target.getUUID());
                if (docs.isEmpty()) docs = target.getCapability(ModCapabilities.PLAYER_DOCS).map(PlayerDocuments::serializeNBT).orElseGet(() -> new PlayerDocuments().serializeNBT());
                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender), new DocViewResultPacket(p.target, p.docType, true, "", docs));
                return;
            }
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> target), new DocConsentPacket(sender.getName().getString(), sender.getUUID(), p.docType));
        });
        ctx.get().setPacketHandled(true);
    }
}