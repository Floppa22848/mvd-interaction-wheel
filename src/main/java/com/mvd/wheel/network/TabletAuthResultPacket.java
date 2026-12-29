package com.mvd.wheel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

public class TabletAuthResultPacket {
    private final boolean success;
    private final String message;
    private final List<UUID> uuids;
    private final List<String> names;

    public TabletAuthResultPacket(boolean success, String message, List<UUID> uuids, List<String> names) {
        this.success = success;
        this.message = message;
        this.uuids = uuids;
        this.names = names;
    }

    public static void encode(TabletAuthResultPacket p, FriendlyByteBuf buf) {
        buf.writeBoolean(p.success);
        buf.writeUtf(p.message == null ? "" : p.message, 128);
        if (p.uuids != null && p.names != null) {
            buf.writeInt(p.uuids.size());
            for (int i = 0; i < p.uuids.size(); i++) {
                buf.writeUUID(p.uuids.get(i));
                buf.writeUtf(p.names.get(i), 64);
            }
        } else {
            buf.writeInt(0);
        }
    }

    public static TabletAuthResultPacket decode(FriendlyByteBuf buf) {
        boolean ok = buf.readBoolean();
        String msg = buf.readUtf(128);
        int size = buf.readInt();
        List<UUID> uuids = new ArrayList<>();
        List<String> names = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            uuids.add(buf.readUUID());
            names.add(buf.readUtf(64));
        }
        return new TabletAuthResultPacket(ok, msg, uuids, names);
    }

    public static void handle(TabletAuthResultPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                com.mvd.wheel.client.ClientPacketHandler.handleTabletAuth(p.success, p.message, p.uuids, p.names)
            )
        );
        ctx.get().setPacketHandled(true);
    }
}