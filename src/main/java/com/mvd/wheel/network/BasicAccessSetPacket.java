package com.mvd.wheel.network;

import com.mvd.wheel.world.MvdWorldData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.UUID;
import java.util.function.Supplier;

public class BasicAccessSetPacket {
    private final UUID target;
    private final String name;
    private final String password;
    private final int action; // 0 = grant, 1 = revoke

    public BasicAccessSetPacket(UUID target, String name, String password, int action) {
        this.target = target;
        this.name = name == null ? "" : name;
        this.password = password == null ? "" : password;
        this.action = action;
    }

    public static void encode(BasicAccessSetPacket p, FriendlyByteBuf buf) {
        buf.writeUUID(p.target);
        buf.writeUtf(p.name, 64);
        buf.writeUtf(p.password, 64);
        buf.writeInt(p.action);
    }

    public static BasicAccessSetPacket decode(FriendlyByteBuf buf) {
        return new BasicAccessSetPacket(buf.readUUID(), buf.readUtf(64), buf.readUtf(64), buf.readInt());
    }

    public static void handle(BasicAccessSetPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;
            MvdWorldData data = MvdWorldData.get(sender.server);
            if (p.action == 0) {
                if (p.password.length() < 4) {
                    sender.sendSystemMessage(Component.literal("§cПароль минимум 4 символа"));
                    return;
                }
                data.setBasicAccess(p.target, p.name, p.password);
                sender.sendSystemMessage(Component.literal("§aДоступ выдан: " + p.name));
            } else {
                data.removeBasicAccess(p.target);
                sender.sendSystemMessage(Component.literal("§eДоступ забран: " + p.name));
            }
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender),
                    new BasicAccessListPacket(data.getBasicUsers()));
        });
        ctx.get().setPacketHandled(true);
    }
}