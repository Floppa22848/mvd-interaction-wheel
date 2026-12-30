package com.mvd.wheel.network;

import com.mvd.wheel.capability.ModCapabilities;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.Random;
import java.util.function.Supplier;

public class CreateCardPacket {
    public static void encode(CreateCardPacket p, FriendlyByteBuf buf) {}
    public static CreateCardPacket decode(FriendlyByteBuf buf) { return new CreateCardPacket(); }

    public static void handle(CreateCardPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;
            sender.getCapability(ModCapabilities.PLAYER_DOCS).ifPresent(docs -> {
                if (!docs.getCardNumber().isEmpty()) {
                    sender.sendSystemMessage(Component.literal("§eКарта уже создана: " + docs.getCardNumber()));
                } else {
                    String num = String.format("%04d %04d %04d", new Random().nextInt(10000), new Random().nextInt(10000), new Random().nextInt(10000));
                    docs.setCardNumber(num);
                    docs.setCardBalance(0);
                    docs.addCardHistory("Открытие карты", 0, true);
                    sender.sendSystemMessage(Component.literal("§aКарта создана: " + num));
                }
                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender),
                        new WheelDataPacket(sender.getUUID(), docs.serializeNBT()));
            });
        });
        ctx.get().setPacketHandled(true);
    }
}