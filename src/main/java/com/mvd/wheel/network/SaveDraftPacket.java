package com.mvd.wheel.network;

import com.mvd.wheel.capability.ModCapabilities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public class SaveDraftPacket {
    private final UUID target;
    private final int docType;
    private final CompoundTag data;

    public SaveDraftPacket(UUID target, int docType, CompoundTag data) {
        this.target = target;
        this.docType = docType;
        this.data = data;
    }

    public static void encode(SaveDraftPacket p, FriendlyByteBuf buf) {
        buf.writeUUID(p.target);
        buf.writeInt(p.docType);
        buf.writeNbt(p.data);
    }

    public static SaveDraftPacket decode(FriendlyByteBuf buf) {
        return new SaveDraftPacket(buf.readUUID(), buf.readInt(), buf.readNbt());
    }

    public static void handle(SaveDraftPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;
            ServerPlayer target = sender.server.getPlayerList().getPlayer(p.target);
            if (target == null) return;
            target.getCapability(ModCapabilities.PLAYER_DOCS).ifPresent(docs -> {
                if (p.docType == 0) docs.setDraftPassport(p.data);
                else if (p.docType == 1) docs.setDraftLicense(p.data);
                else if (p.docType == 2) docs.setDraftWeapon(p.data);
                else if (p.docType == 3) docs.setDraftGovId(p.data);
            });
        });
        ctx.get().setPacketHandled(true);
    }
}