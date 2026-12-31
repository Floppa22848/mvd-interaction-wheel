package com.mvd.wheel.network;

import com.mvd.wheel.capability.ModCapabilities;
import com.mvd.wheel.utils.MoneyHelper;
import com.mvd.wheel.world.MvdWorldData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.Random;
import java.util.function.Supplier;

public class AtmActionPacket {
    private final int action; // 0 deposit, 1 withdraw, 2 sim
    private final int amount;

    public AtmActionPacket(int action, int amount) {
        this.action = action;
        this.amount = amount;
    }

    public static void encode(AtmActionPacket p, FriendlyByteBuf buf) {
        buf.writeInt(p.action);
        buf.writeInt(p.amount);
    }

    public static AtmActionPacket decode(FriendlyByteBuf buf) {
        return new AtmActionPacket(buf.readInt(), buf.readInt());
    }

    public static void handle(AtmActionPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;

            sender.getCapability(ModCapabilities.PLAYER_DOCS).ifPresent(docs -> {
                if (p.action == 0) {
                    if (docs.getCardNumber().isEmpty()) {
                        sender.sendSystemMessage(Component.literal("§cСначала создайте карту в БульбаБанке"));
                        return;
                    }
                    int total = 0;
                    for (int i = 0; i < sender.getInventory().getContainerSize(); i++) {
                        ItemStack st = sender.getInventory().getItem(i);
                        if (st.isEmpty()) continue;
                        int v = MoneyHelper.getValue(st.getItem());
                        if (v > 0) {
                            total += v * st.getCount();
                            sender.getInventory().setItem(i, ItemStack.EMPTY);
                        }
                    }
                    if (total <= 0) {
                        sender.sendSystemMessage(Component.literal("§eВ инвентаре нет наличных"));
                        return;
                    }
                    docs.setCardBalance(docs.getCardBalance() + total);
                    docs.addCardHistory("Внесение наличных", total, true);
                    sender.sendSystemMessage(Component.literal("§aВнесено: " + total + "р. Баланс: " + docs.getCardBalance() + "р"));
                } else if (p.action == 1) {
                    if (docs.getCardNumber().isEmpty()) {
                        sender.sendSystemMessage(Component.literal("§cСначала создайте карту"));
                        return;
                    }
                    ItemStack stack = MoneyHelper.getMoneyStack(p.amount);
                    if (stack.isEmpty()) {
                        sender.sendSystemMessage(Component.literal("§cНет такой купюры"));
                        return;
                    }
                    if (docs.getCardBalance() < p.amount) {
                        sender.sendSystemMessage(Component.literal("§cНедостаточно средств на карте"));
                        return;
                    }
                    docs.setCardBalance(docs.getCardBalance() - p.amount);
                    docs.addCardHistory("Снятие " + p.amount + "р", p.amount, false);
                    if (!sender.getInventory().add(stack)) {
                        sender.drop(stack, false);
                    }
                    sender.sendSystemMessage(Component.literal("§aСнято: " + p.amount + "р. Баланс: " + docs.getCardBalance() + "р"));
                } else if (p.action == 2) {
                    if (!docs.getPhoneNumber().isEmpty()) {
                        sender.sendSystemMessage(Component.literal("§eУ вас уже есть SIM-карта: " + docs.getPhoneNumber()));
                        return;
                    }
                    MvdWorldData wd = MvdWorldData.get(sender.server);
                    String num;
                    int tries = 0;
                    do {
                        num = String.format("%08d", new Random().nextInt(90000000) + 10000000);
                        tries++;
                    } while (wd.isPhoneTaken(num, sender.getUUID()) && tries < 20);
                    if (wd.isPhoneTaken(num, sender.getUUID())) {
                        sender.sendSystemMessage(Component.literal("§cНе удалось сгенерировать уникальный номер"));
                        return;
                    }
                    wd.registerPhone(sender.getUUID(), num);
                    docs.setPhoneNumber(num);
                    sender.sendSystemMessage(Component.literal("§aSIM-карта получена. Ваш номер: " + num));
                }

                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender),
                        new WheelDataPacket(sender.getUUID(), docs.serializeNBT()));
            });
        });
        ctx.get().setPacketHandled(true);
    }
}