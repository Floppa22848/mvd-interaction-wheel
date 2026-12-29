package com.mvd.wheel.network;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public class DocViewResultPacket {
    private final UUID targetUuid;
    private final int docType;
    private final boolean allowed;
    private final String message;
    private final CompoundTag data;

    public DocViewResultPacket(UUID targetUuid, int docType, boolean allowed, String message, CompoundTag data) {
        this.targetUuid = targetUuid;
        this.docType = docType;
        this.allowed = allowed;
        this.message = message;
        this.data = data;
    }

    public static void encode(DocViewResultPacket p, FriendlyByteBuf buf) {
        buf.writeUUID(p.targetUuid);
        buf.writeInt(p.docType);
        buf.writeBoolean(p.allowed);
        buf.writeUtf(p.message == null ? "" : p.message, 128);
        buf.writeNbt(p.data == null ? new CompoundTag() : p.data);
    }

    public static DocViewResultPacket decode(FriendlyByteBuf buf) {
        return new DocViewResultPacket(buf.readUUID(), buf.readInt(), buf.readBoolean(),
                buf.readUtf(128), buf.readNbt());
    }

    public static void handle(DocViewResultPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                com.mvd.wheel.client.ClientPacketHandler.handleDocViewResult(p.targetUuid, p.docType, p.allowed, p.message, p.data)
            )
        );
        ctx.get().setPacketHandled(true);
    }
}