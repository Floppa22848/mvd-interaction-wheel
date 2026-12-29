package com.mvd.wheel.network;

import com.mvd.wheel.capability.PlayerDocuments;
import com.mvd.wheel.registry.ModItems;
import com.mvd.wheel.world.MvdWorldData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public class PrintFinesPacket {
    private final UUID target;
    public PrintFinesPacket(UUID target) { this.target = target; }
    public static void encode(PrintFinesPacket p, FriendlyByteBuf buf) { buf.writeUUID(p.target); }
    public static PrintFinesPacket decode(FriendlyByteBuf buf) { return new PrintFinesPacket(buf.readUUID()); }
    public static void handle(PrintFinesPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender(); if (sender == null) return;
            MvdWorldData wd = MvdWorldData.get(sender.server);
            ServerPlayer online = sender.server.getPlayerList().getPlayer(p.target);
            String targetName = online != null ? online.getName().getString() : wd.getKnownName(p.target);
            if (targetName == null) targetName = "Неизвестно";
            CompoundTag docs = wd.getDocs(p.target);
            if (docs.isEmpty()) docs = new PlayerDocuments().serializeNBT();
            ListTag fines = docs.getList("Fines", 10);
            StringBuilder sb = new StringBuilder();
            sb.append("ШТРАФЫ\nГражданин: ").append(targetName).append("\n\n");
            if (fines.isEmpty()) sb.append("Штрафов нет");
            else {
                for (int i = 0; i < fines.size(); i++) {
                    CompoundTag f = fines.getCompound(i);
                    sb.append(i + 1).append(". ").append(f.getString("Article"))
                      .append(" | ").append(f.getString("Amount")).append("р | ")
                      .append(f.getString("Date")).append(f.getBoolean("Paid") ? " [оплачен]" : " [НЕ ОПЛАЧЕН]").append("\n");
                }
            }
            ItemStack stack = new ItemStack(ModItems.PRINTED_FINE.get());
            stack.getOrCreateTag().putString("FineText", sb.toString());
            if (!sender.getInventory().add(stack)) sender.drop(stack, false);
            wd.addHistory(sender.getName().getString(), sender.getUUID(), targetName, p.target, "FINE_PRINT", "Печать штрафов");
            sender.sendSystemMessage(Component.literal("§aШтрафы распечатаны"));
        });
        ctx.get().setPacketHandled(true);
    }
}