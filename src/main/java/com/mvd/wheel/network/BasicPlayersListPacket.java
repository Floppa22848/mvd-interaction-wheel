package com.mvd.wheel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

public class BasicPlayersListPacket {
    private final List<UUID> uuids; private final List<String> names;
    public BasicPlayersListPacket(List<UUID> uuids, List<String> names) { this.uuids = uuids; this.names = names; }
    public static void encode(BasicPlayersListPacket p, FriendlyByteBuf buf) {
        buf.writeInt(p.uuids.size());
        for (int i = 0; i < p.uuids.size(); i++) { buf.writeUUID(p.uuids.get(i)); buf.writeUtf(p.names.get(i), 64); }
    }
    public static BasicPlayersListPacket decode(FriendlyByteBuf buf) {
        int size = buf.readInt();
        List<UUID> uuids = new ArrayList<>(); List<String> names = new ArrayList<>();
        for (int i = 0; i < size; i++) { uuids.add(buf.readUUID()); names.add(buf.readUtf(64)); }
        return new BasicPlayersListPacket(uuids, names);
    }
    public static void handle(BasicPlayersListPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.mvd.wheel.client.ClientPacketHandler.handleBasicPlayersList(p.uuids, p.names)));
        ctx.get().setPacketHandled(true);
    }
}