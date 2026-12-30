package com.mvd.wheel.network;

import com.mvd.wheel.capability.ModCapabilities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

public class AnnulSelfDocPacket {
    private final int docType;
    public AnnulSelfDocPacket(int docType) { this.docType = docType; }
    public static void encode(AnnulSelfDocPacket p, FriendlyByteBuf buf) { buf.writeInt(p.docType); }
    public static AnnulSelfDocPacket decode(FriendlyByteBuf buf) { return new AnnulSelfDocPacket(buf.readInt()); }

    public static void handle(AnnulSelfDocPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;
            sender.getCapability(ModCapabilities.PLAYER_DOCS).ifPresent(docs -> {
                switch (p.docType) {
                    case 0 -> docs.setPassport(new CompoundTag());
                    case 1 -> docs.setLicense(new CompoundTag());
                    case 2 -> docs.setWeaponLicense(new CompoundTag());
                    case 3 -> docs.setGovId(new CompoundTag());
                }
                sender.sendSystemMessage(Component.literal("§eДокумент аннулирован"));
                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender),
                        new WheelDataPacket(sender.getUUID(), docs.serializeNBT()));
            });
        });
        ctx.get().setPacketHandled(true);
    }
}