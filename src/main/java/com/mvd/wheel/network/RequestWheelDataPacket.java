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

public class RequestWheelDataPacket {
    private final UUID target;
    public RequestWheelDataPacket(UUID target) { this.target = target; }
    public static void encode(RequestWheelDataPacket p, FriendlyByteBuf buf) { buf.writeUUID(p.target); }
    public static RequestWheelDataPacket decode(FriendlyByteBuf buf) { return new RequestWheelDataPacket(buf.readUUID()); }
    public static void handle(RequestWheelDataPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;
            MvdWorldData wd = MvdWorldData.get(sender.server);
            CompoundTag docs = wd.getDocs(p.target);
            if (docs.isEmpty()) {
                ServerPlayer online = sender.server.getPlayerList().getPlayer(p.target);
                if (online != null) {
                    docs = online.getCapability(ModCapabilities.PLAYER_DOCS)
                            .map(d -> d.serializeNBT()).orElseGet(() -> new PlayerDocuments().serializeNBT());
                    wd.setDocs(p.target, docs);
                } else {
                    docs = new PlayerDocuments().serializeNBT();
                }
            }
            docs.putBoolean("Wanted", wd.isWanted(p.target));
            String reason = wd.getWantedReason(p.target);
            docs.putString("WantedReason", reason == null ? "" : reason);
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender), new WheelDataPacket(p.target, docs));
        });
        ctx.get().setPacketHandled(true);
    }
}