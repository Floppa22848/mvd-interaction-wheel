package com.mvd.wheel.network;

import com.mvd.wheel.MvdWheelMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetwork {
    public static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MvdWheelMod.MODID, "main"),
            () -> VERSION, VERSION::equals, VERSION::equals
    );

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, RequestWheelDataPacket.class,
                RequestWheelDataPacket::encode, RequestWheelDataPacket::decode,
                RequestWheelDataPacket::handle);
        CHANNEL.registerMessage(id++, WheelDataPacket.class,
                WheelDataPacket::encode, WheelDataPacket::decode,
                WheelDataPacket::handle);
        CHANNEL.registerMessage(id++, SaveDocumentPacket.class,
                SaveDocumentPacket::encode, SaveDocumentPacket::decode,
                SaveDocumentPacket::handle);
        CHANNEL.registerMessage(id++, TabletAuthPacket.class,
                TabletAuthPacket::encode, TabletAuthPacket::decode,
                TabletAuthPacket::handle);
        CHANNEL.registerMessage(id++, TabletAuthResultPacket.class,
                TabletAuthResultPacket::encode, TabletAuthResultPacket::decode,
                TabletAuthResultPacket::handle);
        CHANNEL.registerMessage(id++, SaveDraftPacket.class,
                SaveDraftPacket::encode, SaveDraftPacket::decode,
                SaveDraftPacket::handle);
        CHANNEL.registerMessage(id++, FinePacket.class,
                FinePacket::encode, FinePacket::decode,
                FinePacket::handle);
    }
}