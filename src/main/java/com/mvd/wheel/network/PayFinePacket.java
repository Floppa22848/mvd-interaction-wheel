package com.mvd.wheel.network;

import com.mvd.wheel.capability.ModCapabilities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

public class PayFinePacket {
    private final int fineIndex;

    public PayFinePacket(int fineIndex) { this.fineIndex = fineIndex; }
    public static void encode(PayFinePacket p, FriendlyByteBuf buf) { buf.writeInt(p.fineIndex); }
    public static PayFinePacket decode(FriendlyByteBuf buf) { return new PayFinePacket(buf.readInt()); }

    public static void handle(PayFinePacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;
            sender.getCapability(ModCapabilities.PLAYER_DOCS).ifPresent(docs -> {
                ListTag fines = docs.getFines();
                if (p.fineIndex < 0 || p.fineIndex >= fines.size()) return;
                CompoundTag fine = fines.getCompound(p.fineIndex);
                if (fine.getBoolean("Paid")) {
                    sender.sendSystemMessage(Component.literal("§eШтраф уже оплачен"));
                    return;
                }
                if (docs.getCardNumber().isEmpty()) {
                    sender.sendSystemMessage(Component.literal("§cСначала создайте карту в БульбаБанке"));
                    return;
                }
                int amount;
                try { amount = Integer.parseInt(fine.getString("Amount").trim()); }
                catch (Exception e) { amount = 0; }
                if (docs.getCardBalance() < amount) {
                    sender.sendSystemMessage(Component.literal("§cНедостаточно средств на карте"));
                    return;
                }
                docs.setCardBalance(docs.getCardBalance() - amount);
                fine.putBoolean("Paid", true);
                fines.set(p.fineIndex, fine);
                docs.setFines(fines);
                docs.addCardHistory("Штраф: " + fine.getString("Article"), amount, false);
                sender.sendSystemMessage(Component.literal("§aШтраф оплачен: " + amount + "р"));
                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender),
                        new WheelDataPacket(sender.getUUID(), docs.serializeNBT()));
            });
        });
        ctx.get().setPacketHandled(true);
    }
}