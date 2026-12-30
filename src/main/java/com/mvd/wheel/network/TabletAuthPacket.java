package com.mvd.wheel.network;

import com.mvd.wheel.world.MvdWorldData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

public class TabletAuthPacket {
    private final String password;

    public TabletAuthPacket(String password) { this.password = password; }

    public static void encode(TabletAuthPacket p, FriendlyByteBuf buf) { buf.writeUtf(p.password, 64); }
    public static TabletAuthPacket decode(FriendlyByteBuf buf) { return new TabletAuthPacket(buf.readUtf(64)); }

    public static void handle(TabletAuthPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;

            if (p.password == null || p.password.length() < 4) {
                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender),
                        new TabletAuthResultPacket(false, "Пароль минимум 4 символа",
                                new ArrayList<>(), new ArrayList<>()));
                return;
            }

            MvdWorldData data = MvdWorldData.get(sender.server);
            boolean govLogin = false;

            if (!data.isRegistered()) {
                data.register(sender.getUUID(), p.password);
                govLogin = true;
            } else if (data.checkPassword(sender.getUUID(), p.password)) {
                govLogin = true;
            } else if (!data.checkBasicPassword(sender.getUUID(), p.password)) {
                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender),
                        new TabletAuthResultPacket(false, "Доступ запрещён",
                                new ArrayList<>(), new ArrayList<>()));
                return;
            }

            List<UUID> uuids = new ArrayList<>();
            List<String> names = new ArrayList<>();
            for (ServerPlayer sp : sender.server.getPlayerList().getPlayers()) {
                uuids.add(sp.getUUID());
                names.add(sp.getName().getString());
            }

            String mode = govLogin ? "GOV" : "BASIC:1";
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender),
                    new TabletAuthResultPacket(true, mode, uuids, names));
        });
        ctx.get().setPacketHandled(true);
    }
}