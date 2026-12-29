package com.mvd.wheel.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public class DocConsentPacket {
    private final String requesterName;
    private final UUID requesterUuid;
    private final int docType;

    public DocConsentPacket(String requesterName, UUID requesterUuid, int docType) {
        this.requesterName = requesterName;
        this.requesterUuid = requesterUuid;
        this.docType = docType;
    }

    public static void encode(DocConsentPacket p, FriendlyByteBuf buf) {
        buf.writeUtf(p.requesterName, 64);
        buf.writeUUID(p.requesterUuid);
        buf.writeInt(p.docType);
    }

    public static DocConsentPacket decode(FriendlyByteBuf buf) {
        return new DocConsentPacket(buf.readUtf(64), buf.readUUID(), buf.readInt());
    }

    public static void handle(DocConsentPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                com.mvd.wheel.client.ClientPacketHandler.handleDocConsent(p.requesterName, p.requesterUuid, p.docType)
            )
        );
        ctx.get().setPacketHandled(true);
    }
}