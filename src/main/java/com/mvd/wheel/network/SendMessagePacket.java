package com.mvd.wheel.network;

import com.mvd.wheel.capability.ModCapabilities;
import com.mvd.wheel.world.MvdWorldData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.UUID;
import java.util.function.Supplier;

public class SendMessagePacket {
    private final String toNumber;
    private final String text;

    public SendMessagePacket(String toNumber, String text) {
        this.toNumber = toNumber == null ? "" : toNumber;
        this.text = text == null ? "" : text;
    }

    public static void encode(SendMessagePacket p, FriendlyByteBuf buf) {
        buf.writeUtf(p.toNumber, 16);
        buf.writeUtf(p.text, 256);
    }

    public static SendMessagePacket decode(FriendlyByteBuf buf) {
        return new SendMessagePacket(buf.readUtf(16), buf.readUtf(256));
    }

    public static void handle(SendMessagePacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;
            sender.getCapability(ModCapabilities.PLAYER_DOCS).ifPresent(docs -> {
                String fromNum = docs.getPhoneNumber();
                if (fromNum == null || fromNum.trim().isEmpty()) {
                    sender.sendSystemMessage(Component.literal("§cНет SIM-карты"));
                    return;
                }
                MvdWorldData wd = MvdWorldData.get(sender.server);
                UUID toUuid = wd.findUuidByPhone(p.toNumber);
                if (toUuid == null) {
                    sender.sendSystemMessage(Component.literal("§cНомер не найден: " + p.toNumber));
                    return;
                }
                wd.addMessage(fromNum, sender.getName().getString(), p.toNumber, p.text);
                sender.sendSystemMessage(Component.literal("§aОтправлено на " + p.toNumber));
                ServerPlayer target = sender.server.getPlayerList().getPlayer(toUuid);
                if (target != null) {
                    target.sendSystemMessage(Component.literal("§aНовое сообщение от " + sender.getName().getString() + " (" + fromNum + "): " + p.text));
                }
                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender),
                        new MessagesPacket(wd.getMessagesFor(fromNum)));
            });
        });
        ctx.get().setPacketHandled(true);
    }
}