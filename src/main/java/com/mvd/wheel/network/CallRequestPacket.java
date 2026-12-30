package com.mvd.wheel.network;

import com.mvd.wheel.capability.ModCapabilities;
import com.mvd.wheel.world.MvdWorldData;
import com.mvd.wheel.world.VoiceCallManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.UUID;
import java.util.function.Supplier;

public class CallRequestPacket {
    private final String toNumber;
    public CallRequestPacket(String toNumber) { this.toNumber = toNumber == null ? "" : toNumber; }
    public static void encode(CallRequestPacket p, FriendlyByteBuf buf) { buf.writeUtf(p.toNumber, 16); }
    public static CallRequestPacket decode(FriendlyByteBuf buf) { return new CallRequestPacket(buf.readUtf(16)); }

    public static void handle(CallRequestPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sender = ctx.get().getSender();
            if (sender == null) return;
            final String[] fromNum = {""};
            sender.getCapability(ModCapabilities.PLAYER_DOCS).ifPresent(d -> fromNum[0] = d.getPhoneNumber());
            if (fromNum[0].isEmpty()) {
                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender), new CallResultPacket(false, "Нет SIM-карты"));
                return;
            }
            MvdWorldData wd = MvdWorldData.get(sender.server);
            UUID toUuid = wd.findUuidByPhone(p.toNumber);
            if (toUuid == null) {
                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender), new CallResultPacket(false, "Номер не найден"));
                return;
            }
            ServerPlayer target = sender.server.getPlayerList().getPlayer(toUuid);
            if (target == null) {
                ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender), new CallResultPacket(false, "Абонент не в сети"));
                return;
            }
            VoiceCallManager.startCall(sender, target);
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender),
                    new CallStartedPacket(target.getName().getString(), false));
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> target),
                    new IncomingCallPacket(sender.getName().getString(), fromNum[0], sender.getUUID()));
        });
        ctx.get().setPacketHandled(true);
    }
}