package com.mvd.wheel.network;

import com.mvd.wheel.capability.ModCapabilities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.UUID;
import java.util.function.Supplier;

public class ClearPlayerDocPacket {
    private final UUID target;
    private final int docType;

    public ClearPlayerDocPacket(UUID target, int docType) {
        this.target = target;
        this.docType = docType;
    }

    public static void encode(ClearPlayerDocPacket p, FriendlyByteBuf buf) {
        buf.writeUUID(p.target);
        buf.writeInt(p.docType);
    }

    public static ClearPlayerDocPacket decode(FriendlyByteBuf buf) {
        return new ClearPlayerDocPacket(buf.readUUID(), buf.readInt());
    }

    public static void handle(ClearPlayerDocPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;
            ServerPlayer target = sender.server.getPlayerList().getPlayer(p.target);
            if (target == null) return;
            target.getCapability(ModCapabilities.PLAYER_DOCS).ifPresent(docs -> {
                switch (p.docType) {
                    case 0 -> docs.setPassport(new CompoundTag());
                    case 1 -> docs.setLicense(new CompoundTag());
                    case 2 -> docs.setWeaponLicense(new CompoundTag());
                    case 3 -> docs.setGovId(new CompoundTag());
                }
                sender.sendSystemMessage(Component.literal("§eДокумент аннулирован у " + target.getName().getString()));
                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender),
                        new WheelDataPacket(p.target, docs.serializeNBT()));
                if (!target.getUUID().equals(sender.getUUID())) {
                    ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> target),
                            new WheelDataPacket(target.getUUID(), docs.serializeNBT()));
                }
            });
        });
        ctx.get().setPacketHandled(true);
    }
}