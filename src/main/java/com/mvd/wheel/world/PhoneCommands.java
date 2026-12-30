package com.mvd.wheel.world;

import com.mvd.wheel.MvdWheelMod;
import com.mvd.wheel.capability.ModCapabilities;
import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.network.WheelDataPacket;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

@Mod.EventBusSubscriber(modid = MvdWheelMod.MODID)
public class PhoneCommands {
    @SubscribeEvent
    public static void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("mvd")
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
                                                ModNetwork.CHANNEL.send(
                                                        PacketDistributor.PLAYER.with(() -> sp),
                                                        new WheelDataPacket(sp.getUUID(), d.serializeNBT())
                                                );
                                            });
                                            sp.sendSystemMessage(Component.literal("§aSIM-карта активирована. Ваш номер: " + num));
                                            return 1;
                                        })))
        );
    }
}