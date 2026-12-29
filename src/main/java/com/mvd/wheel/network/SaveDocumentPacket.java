package com.mvd.wheel.network;

import com.mvd.wheel.capability.ModCapabilities;
import com.mvd.wheel.utils.DocValidator;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.UUID;
import java.util.function.Supplier;

public class SaveDocumentPacket {
    private final UUID target;
    private final int docType;
    private final CompoundTag data;

    public SaveDocumentPacket(UUID target, int docType, CompoundTag data) {
        this.target = target;
        this.docType = docType;
        this.data = data;
    }

    public static void encode(SaveDocumentPacket p, FriendlyByteBuf buf) {
        buf.writeUUID(p.target);
        buf.writeInt(p.docType);
        buf.writeNbt(p.data);
    }

    public static SaveDocumentPacket decode(FriendlyByteBuf buf) {
        return new SaveDocumentPacket(buf.readUUID(), buf.readInt(), buf.readNbt());
    }

    public static void handle(SaveDocumentPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;
            ServerPlayer target = sender.server.getPlayerList().getPlayer(p.target);
            if (target == null) return;

            String error = switch (p.docType) {
                case 0 -> DocValidator.validatePassport(p.data);
                case 1 -> DocValidator.validateLicense(p.data);
                case 2 -> DocValidator.validateWeapon(p.data);
                case 3 -> DocValidator.validateGovId(p.data);
                default -> "Неизвестный документ";
            };
            if (error != null) {
                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender),
                        new TabletAuthResultPacket(false, error, null, null));
                return;
            }

            target.getCapability(ModCapabilities.PLAYER_DOCS).ifPresent(docs -> {
                if (p.docType == 0) { docs.setPassport(p.data); docs.setDraftPassport(new CompoundTag()); }
                if (p.docType == 1) { docs.setLicense(p.data); docs.setDraftLicense(new CompoundTag()); }
                if (p.docType == 2) { docs.setWeaponLicense(p.data); docs.setDraftWeapon(new CompoundTag()); }
                if (p.docType == 3) { docs.setGovId(p.data); docs.setDraftGovId(new CompoundTag()); }
                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender),
                        new WheelDataPacket(p.target, docs.serializeNBT()));
            });
        });
        ctx.get().setPacketHandled(true);
    }
}