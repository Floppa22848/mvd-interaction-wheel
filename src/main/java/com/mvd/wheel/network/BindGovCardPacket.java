package com.mvd.wheel.network;

import com.mvd.wheel.capability.ModCapabilities;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

public class BindGovCardPacket {
    public static void encode(BindGovCardPacket p, FriendlyByteBuf buf) {}
    public static BindGovCardPacket decode(FriendlyByteBuf buf) { return new BindGovCardPacket(); }

    public static void handle(BindGovCardPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;
            sender.getCapability(ModCapabilities.PLAYER_DOCS).ifPresent(docs -> {
                if (docs.getCardNumber() == null || docs.getCardNumber().isEmpty()) {
                    sender.sendSystemMessage(Component.literal("§cСначала создайте карту в БульбаБанке"));
                    return;
                }
                docs.setGovCardBound(true);
                sender.sendSystemMessage(Component.literal("§aКарта привязана к Гос Услугам"));
                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender),
                        new WheelDataPacket(sender.getUUID(), docs.serializeNBT()));
            });
        });
        ctx.get().setPacketHandled(true);
    }
}