package com.mvd.wheel.network;

import com.mvd.wheel.capability.ModCapabilities;
import com.mvd.wheel.utils.DocValidator;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public class SaveDocumentPacket {
    private final UUID target;
    private final boolean passport;
    private final CompoundTag data;

    public SaveDocumentPacket(UUID target, boolean passport, CompoundTag data) {
        this.target = target;
        this.passport = passport;
        this.data = data;
    }

    public static void encode(SaveDocumentPacket p, FriendlyByteBuf buf) {
        buf.writeUUID(p.target);
        buf.writeBoolean(p.passport);
        buf.writeNbt(p.data);
    }

    public static SaveDocumentPacket decode(FriendlyByteBuf buf) {
        return new SaveDocumentPacket(buf.readUUID(), buf.readBoolean(), buf.readNbt());
    }

    public static void handle(SaveDocumentPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;
            ServerPlayer target = sender.server.getPlayerList().getPlayer(p.target);
            if (target == null) return;

            String error = p.passport
                    ? DocValidator.validatePassport(p.data)
                    : DocValidator.validateLicense(p.data);
            if (error != null) {
                sender.sendSystemMessage(Component.literal("§cОшибка: " + error));
                return;
            }

            target.getCapability(ModCapabilities.PLAYER_DOCS).ifPresent(docs -> {
                if (p.passport) docs.setPassport(p.data);
                else docs.setLicense(p.data);
                sender.sendSystemMessage(Component.literal("§aДокумент сохранён для " + target.getName().getString()));
                ModNetwork.CHANNEL.sendTo(new WheelDataPacket(p.target, docs.serializeNBT()), sender);
            });
        });
        ctx.get().setPacketHandled(true);
    }
}