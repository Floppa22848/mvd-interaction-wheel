package com.mvd.wheel.network;

import com.mvd.wheel.capability.ModCapabilities;
import com.mvd.wheel.capability.PlayerDocuments;
import com.mvd.wheel.utils.DocValidator;
import com.mvd.wheel.world.MvdWorldData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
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
        this.target = target; this.docType = docType; this.data = data;
    }
    public static void encode(SaveDocumentPacket p, FriendlyByteBuf buf) {
        buf.writeUUID(p.target); buf.writeInt(p.docType); buf.writeNbt(p.data);
    }
    public static SaveDocumentPacket decode(FriendlyByteBuf buf) {
        return new SaveDocumentPacket(buf.readUUID(), buf.readInt(), buf.readNbt());
    }
    private static String title(int t) {
        return switch (t) { case 0 -> "Паспорт"; case 1 -> "Права"; case 2 -> "Лицензия на оружие"; case 3 -> "Удостоверение Гос. Служащего"; default -> "Документ"; };
    }
    private static String tagName(int t) {
        return switch (t) { case 0 -> "Passport"; case 1 -> "License"; case 2 -> "WeaponLicense"; case 3 -> "GovId"; default -> "Passport"; };
    }
    public static void handle(SaveDocumentPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;
            String error = switch (p.docType) {
                case 0 -> DocValidator.validatePassport(p.data);
                case 1 -> DocValidator.validateLicense(p.data);
                case 2 -> DocValidator.validateWeapon(p.data);
                case 3 -> DocValidator.validateGovId(p.data);
                default -> "Неизвестный документ";
            };
            if (error != null) { sender.sendSystemMessage(Component.literal("§cОшибка: " + error)); return; }

            MvdWorldData wd = MvdWorldData.get(sender.server);
            ServerPlayer online = sender.server.getPlayerList().getPlayer(p.target);
            String targetName = online != null ? online.getName().getString() : wd.getKnownName(p.target);
            if (targetName == null) targetName = "Неизвестно";

            p.data.remove("Annulled");
            p.data.remove("AnnulReason");
            CompoundTag docs = wd.getDocs(p.target);
            if (docs.isEmpty()) docs = new PlayerDocuments().serializeNBT();
            docs.put(tagName(p.docType), p.data.copy());
            wd.setDocs(p.target, docs);
            wd.addKnownPlayer(p.target, targetName);
            var finalDocs = docs;
            if (online != null) online.getCapability(ModCapabilities.PLAYER_DOCS).ifPresent(d -> d.deserializeNBT(finalDocs));
            wd.addHistory(sender.getName().getString(), sender.getUUID(), targetName, p.target, "DOC_SAVE", title(p.docType));
            sender.sendSystemMessage(Component.literal("§aДокумент сохранён для " + targetName));
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender), new WheelDataPacket(p.target, docs));
        });
        ctx.get().setPacketHandled(true);
    }
}