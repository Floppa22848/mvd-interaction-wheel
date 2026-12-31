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
    private final int action; // 0 deposit-all, 1 withdraw amount, 2 sim, 3 withdraw-all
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

    private static void giveMoney(ServerPlayer player, int amount) {
        int[] notes = {5000, 2000, 1000, 500, 200, 100, 50, 10, 5, 1};
        int rem = amount;
        for (int n : notes) {
            while (rem >= n) {
                ItemStack stack = MoneyHelper.getMoneyStack(n);
                if (!stack.isEmpty()) {
                    if (!player.getInventory().add(stack)) player.drop(stack, false);
                    rem -= n;
                } else break;
            }
        }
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
                    if (p.amount <= 0) {
                        sender.sendSystemMessage(Component.literal("§cСумма должна быть больше 0"));
                        return;
                    }
                    if (docs.getCardBalance() < p.amount) {
                        sender.sendSystemMessage(Component.literal("§cНедостаточно средств на карте"));
                        return;
                    }
                    docs.setCardBalance(docs.getCardBalance() - p.amount);
                    docs.addCardHistory("Снятие " + p.amount + "р", p.amount, false);
                    giveMoney(sender, p.amount);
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
                } else if (p.action == 3) {
                    if (docs.getCardNumber().isEmpty()) {
                        sender.sendSystemMessage(Component.literal("§cСначала создайте карту"));
                        return;
                    }
                    int bal = docs.getCardBalance();
                    if (bal <= 0) {
                        sender.sendSystemMessage(Component.literal("§eНа карте нет средств"));
                        return;
                    }
                    docs.setCardBalance(0);
                    docs.addCardHistory("Обналичивание", bal, false);
                    giveMoney(sender, bal);
                    sender.sendSystemMessage(Component.literal("§aОбналичено: " + bal + "р"));
                }

                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender),
                        new WheelDataPacket(sender.getUUID(), docs.serializeNBT()));
            });
        });
        ctx.get().setPacketHandled(true);
    }
}