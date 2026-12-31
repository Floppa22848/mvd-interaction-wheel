package com.mvd.wheel.world;

import com.mvd.wheel.MvdWheelMod;
import com.mvd.wheel.capability.ModCapabilities;
import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.WheelDataPacket;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

import java.util.Random;

@Mod.EventBusSubscriber(modid = MvdWheelMod.MODID)
public class PhoneCommands {
    @SubscribeEvent
    public static void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("mvd")
                                                .then(Commands.literal("resetsim")
                                .then(Commands.argument("player", StringArgumentType.word())
                                        .executes(ctx -> {
                                            var server = ctx.getSource().getServer();
                                            String name = StringArgumentType.getString(ctx, "player");
                                            ServerPlayer sp = server.getPlayerList().getPlayerByName(name);
                                            if (sp == null) { ctx.getSource().sendFailure(Component.literal("Игрок не в сети")); return 0; }
                                            sp.getCapability(ModCapabilities.PLAYER_DOCS).ifPresent(d -> {
                                                d.setPhoneNumber("");
                                                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sp),
                                                        new WheelDataPacket(sp.getUUID(), d.serializeNBT()));
                                            });
                                            MvdWorldData wd = MvdWorldData.get(server);
                                            wd.removePhone(sp.getUUID());
                                            ctx.getSource().sendSuccess(() -> Component.literal("§aSIM сброшена у " + name), false);
                                            return 1;
                                        })))
                        .then(Commands.literal("resetcard")
                                .then(Commands.argument("player", StringArgumentType.word())
                                        .executes(ctx -> {
                                            var server = ctx.getSource().getServer();
                                            String name = StringArgumentType.getString(ctx, "player");
                                            ServerPlayer sp = server.getPlayerList().getPlayerByName(name);
                                            if (sp == null) { ctx.getSource().sendFailure(Component.literal("Игрок не в сети")); return 0; }
                                            sp.getCapability(ModCapabilities.PLAYER_DOCS).ifPresent(d -> {
                                                d.setCardNumber("");
                                                d.setCardBalance(0);
                                                d.setCardHistory(new net.minecraft.nbt.ListTag());
                                                d.setGovCardBound(false);
                                                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sp),
                                                        new WheelDataPacket(sp.getUUID(), d.serializeNBT()));
                                            });
                                            ctx.getSource().sendSuccess(() -> Component.literal("§aКарта сброшена у " + name), false);
                                            return 1;
                                        })))
                        .then(Commands.literal("sim")
                                .then(Commands.argument("number", StringArgumentType.word())
                                        .executes(ctx -> {
                                            ServerPlayer sp = ctx.getSource().getPlayerOrException();
                                            String num = StringArgumentType.getString(ctx, "number").trim();
                                            if (!num.matches("\\d{1,8}")) {
                                                sp.sendSystemMessage(Component.literal("§cНомер должен быть 1-8 цифр"));
                                                return 0;
                                            }
                                            MvdWorldData wd = MvdWorldData.get(sp.server);
                                            if (wd.isPhoneTaken(num, sp.getUUID())) {
                                                sp.sendSystemMessage(Component.literal("§cЭтот номер уже занят"));
                                                return 0;
                                            }
                                            wd.registerPhone(sp.getUUID(), num);
                                            sp.getCapability(ModCapabilities.PLAYER_DOCS).ifPresent(d -> {
                                                d.setPhoneNumber(num);
                                                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sp),
                                                        new WheelDataPacket(sp.getUUID(), d.serializeNBT()));
                                            });
                                            sp.sendSystemMessage(Component.literal("§aSIM активирована. Номер: " + num));
                                            return 1;
                                        })))
                        .then(Commands.literal("card")
                                .executes(ctx -> {
                                    ServerPlayer sp = ctx.getSource().getPlayerOrException();
                                    sp.getCapability(ModCapabilities.PLAYER_DOCS).ifPresent(d -> {
                                        if (d.getCardNumber().isEmpty()) {
                                            String num = String.format("%04d %04d %04d", new Random().nextInt(10000), new Random().nextInt(10000), new Random().nextInt(10000));
                                            d.setCardNumber(num);
                                            d.addCardHistory("Открытие карты", 0, true);
                                            sp.sendSystemMessage(Component.literal("§aКарта создана: " + num));
                                        } else {
                                            sp.sendSystemMessage(Component.literal("§eКарта уже есть: " + d.getCardNumber()));
                                        }
                                        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sp),
                                                new WheelDataPacket(sp.getUUID(), d.serializeNBT()));
                                    });
                                    return 1;
                                }))
                        .then(Commands.literal("money")
                                .then(Commands.argument("amount", IntegerArgumentType.integer(0))
                                        .executes(ctx -> {
                                            ServerPlayer sp = ctx.getSource().getPlayerOrException();
                                            int amt = IntegerArgumentType.getInteger(ctx, "amount");
                                            sp.getCapability(ModCapabilities.PLAYER_DOCS).ifPresent(d -> {
                                                if (d.getCardNumber().isEmpty()) {
                                                    sp.sendSystemMessage(Component.literal("§cСначала создайте карту (/mvd card)"));
                                                    return;
                                                }
                                                d.setCardBalance(d.getCardBalance() + amt);
                                                d.addCardHistory("Тестовое пополнение", amt, true);
                                                sp.sendSystemMessage(Component.literal("§aБаланс: " + d.getCardBalance() + "р"));
                                                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sp),
                                                        new WheelDataPacket(sp.getUUID(), d.serializeNBT()));
                                            });
                                            return 1;
                                        })))
                        .then(Commands.literal("testfine")
                                .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                        .then(Commands.argument("article", StringArgumentType.greedyString())
                                                .executes(ctx -> {
                                                    ServerPlayer sp = ctx.getSource().getPlayerOrException();
                                                    int amt = IntegerArgumentType.getInteger(ctx, "amount");
                                                    String article = StringArgumentType.getString(ctx, "article");
                                                    sp.getCapability(ModCapabilities.PLAYER_DOCS).ifPresent(d -> {
                                                        CompoundTag f = new CompoundTag();
                                                        f.putString("Article", article);
                                                        f.putString("Amount", String.valueOf(amt));
                                                        f.putString("Date", java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy")));
                                                        f.putBoolean("Paid", false);
                                                        ListTag fines = d.getFines();
                                                        fines.add(f);
                                                        d.setFines(fines);
                                                        sp.sendSystemMessage(Component.literal("§eВыписан тестовый штраф: " + article + " " + amt + "р"));
                                                        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sp),
                                                                new WheelDataPacket(sp.getUUID(), d.serializeNBT()));
                                                    });
                                                    return 1;
                                                }))))
        );
    }
}