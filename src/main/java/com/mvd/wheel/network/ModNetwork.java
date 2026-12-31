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
    boolean registeredPhoneDirectory = false;
        int id = 0;
        CHANNEL.registerMessage(id++, RequestWheelDataPacket.class, RequestWheelDataPacket::encode, RequestWheelDataPacket::decode, RequestWheelDataPacket::handle);
        CHANNEL.registerMessage(id++, WheelDataPacket.class, WheelDataPacket::encode, WheelDataPacket::decode, WheelDataPacket::handle);
        CHANNEL.registerMessage(id++, SaveDocumentPacket.class, SaveDocumentPacket::encode, SaveDocumentPacket::decode, SaveDocumentPacket::handle);
        CHANNEL.registerMessage(id++, TabletAuthPacket.class, TabletAuthPacket::encode, TabletAuthPacket::decode, TabletAuthPacket::handle);
        CHANNEL.registerMessage(id++, TabletAuthResultPacket.class, TabletAuthResultPacket::encode, TabletAuthResultPacket::decode, TabletAuthResultPacket::handle);
        CHANNEL.registerMessage(id++, SaveDraftPacket.class, SaveDraftPacket::encode, SaveDraftPacket::decode, SaveDraftPacket::handle);
        CHANNEL.registerMessage(id++, FinePacket.class, FinePacket::encode, FinePacket::decode, FinePacket::handle);
        CHANNEL.registerMessage(id++, RequestDocViewPacket.class, RequestDocViewPacket::encode, RequestDocViewPacket::decode, RequestDocViewPacket::handle);
        CHANNEL.registerMessage(id++, DocConsentPacket.class, DocConsentPacket::encode, DocConsentPacket::decode, DocConsentPacket::handle);
        CHANNEL.registerMessage(id++, DocConsentResponsePacket.class, DocConsentResponsePacket::encode, DocConsentResponsePacket::decode, DocConsentResponsePacket::handle);
        CHANNEL.registerMessage(id++, DocViewResultPacket.class, DocViewResultPacket::encode, DocViewResultPacket::decode, DocViewResultPacket::handle);
        CHANNEL.registerMessage(id++, WantedListRequestPacket.class, WantedListRequestPacket::encode, WantedListRequestPacket::decode, WantedListRequestPacket::handle);
        CHANNEL.registerMessage(id++, WantedListPacket.class, WantedListPacket::encode, WantedListPacket::decode, WantedListPacket::handle);
        CHANNEL.registerMessage(id++, WantedActionPacket.class, WantedActionPacket::encode, WantedActionPacket::decode, WantedActionPacket::handle);
        CHANNEL.registerMessage(id++, BasicAccessListRequestPacket.class,
                BasicAccessListRequestPacket::encode, BasicAccessListRequestPacket::decode,
                BasicAccessListRequestPacket::handle);
        CHANNEL.registerMessage(id++, BasicAccessListPacket.class,
                BasicAccessListPacket::encode, BasicAccessListPacket::decode,
                BasicAccessListPacket::handle);
        CHANNEL.registerMessage(id++, BasicAccessSetPacket.class,
                BasicAccessSetPacket::encode, BasicAccessSetPacket::decode,
                BasicAccessSetPacket::handle);
        CHANNEL.registerMessage(id++, BasicLoginResultPacket.class,
                BasicLoginResultPacket::encode, BasicLoginResultPacket::decode,
                BasicLoginResultPacket::handle);
        CHANNEL.registerMessage(id++, CreateCardPacket.class,
                CreateCardPacket::encode, CreateCardPacket::decode, CreateCardPacket::handle);
        CHANNEL.registerMessage(id++, PayFinePacket.class,
                PayFinePacket::encode, PayFinePacket::decode, PayFinePacket::handle);
        CHANNEL.registerMessage(id++, SendMessagePacket.class,
                SendMessagePacket::encode, SendMessagePacket::decode, SendMessagePacket::handle);
        CHANNEL.registerMessage(id++, RequestMessagesPacket.class,
                RequestMessagesPacket::encode, RequestMessagesPacket::decode, RequestMessagesPacket::handle);
        if (!registeredPhoneDirectory) {
            registeredPhoneDirectory = true;
            CHANNEL.registerMessage(id++, PhoneDirectoryRequestPacket.class,
                    PhoneDirectoryRequestPacket::encode, PhoneDirectoryRequestPacket::decode, PhoneDirectoryRequestPacket::handle);
            CHANNEL.registerMessage(id++, PhoneDirectoryPacket.class,
                    PhoneDirectoryPacket::encode, PhoneDirectoryPacket::decode, PhoneDirectoryPacket::handle);
            CHANNEL.registerMessage(id++, CallRequestPacket.class,
                    CallRequestPacket::encode, CallRequestPacket::decode, CallRequestPacket::handle);
            CHANNEL.registerMessage(id++, IncomingCallPacket.class,
                    IncomingCallPacket::encode, IncomingCallPacket::decode, IncomingCallPacket::handle);
            CHANNEL.registerMessage(id++, CallResponsePacket.class,
                    CallResponsePacket::encode, CallResponsePacket::decode, CallResponsePacket::handle);
            CHANNEL.registerMessage(id++, CallResultPacket.class,
                    CallResultPacket::encode, CallResultPacket::decode, CallResultPacket::handle);
        CHANNEL.registerMessage(id++, CallStartedPacket.class,
                CallStartedPacket::encode, CallStartedPacket::decode, CallStartedPacket::handle);
        CHANNEL.registerMessage(id++, CallEndedPacket.class,
                CallEndedPacket::encode, CallEndedPacket::decode, CallEndedPacket::handle);
        CHANNEL.registerMessage(id++, CallEndPacket.class,
                CallEndPacket::encode, CallEndPacket::decode, CallEndPacket::handle);
            CHANNEL.registerMessage(id++, AnnulSelfDocPacket.class,
                    AnnulSelfDocPacket::encode, AnnulSelfDocPacket::decode, AnnulSelfDocPacket::handle);
        }
        CHANNEL.registerMessage(id++, MessagesPacket.class,
                MessagesPacket::encode, MessagesPacket::decode, MessagesPacket::handle);
        if (!registeredPhoneDirectory) {
            registeredPhoneDirectory = true;
            CHANNEL.registerMessage(id++, PhoneDirectoryRequestPacket.class,
                    PhoneDirectoryRequestPacket::encode, PhoneDirectoryRequestPacket::decode, PhoneDirectoryRequestPacket::handle);
            CHANNEL.registerMessage(id++, PhoneDirectoryPacket.class,
                    PhoneDirectoryPacket::encode, PhoneDirectoryPacket::decode, PhoneDirectoryPacket::handle);
            CHANNEL.registerMessage(id++, CallRequestPacket.class,
                    CallRequestPacket::encode, CallRequestPacket::decode, CallRequestPacket::handle);
            CHANNEL.registerMessage(id++, IncomingCallPacket.class,
                    IncomingCallPacket::encode, IncomingCallPacket::decode, IncomingCallPacket::handle);
            CHANNEL.registerMessage(id++, CallResponsePacket.class,
                    CallResponsePacket::encode, CallResponsePacket::decode, CallResponsePacket::handle);
            CHANNEL.registerMessage(id++, CallResultPacket.class,
                    CallResultPacket::encode, CallResultPacket::decode, CallResultPacket::handle);
        CHANNEL.registerMessage(id++, CallStartedPacket.class,
                CallStartedPacket::encode, CallStartedPacket::decode, CallStartedPacket::handle);
        CHANNEL.registerMessage(id++, CallEndedPacket.class,
                CallEndedPacket::encode, CallEndedPacket::decode, CallEndedPacket::handle);
        CHANNEL.registerMessage(id++, CallEndPacket.class,
                CallEndPacket::encode, CallEndPacket::decode, CallEndPacket::handle);
            CHANNEL.registerMessage(id++, AnnulSelfDocPacket.class,
                    AnnulSelfDocPacket::encode, AnnulSelfDocPacket::decode, AnnulSelfDocPacket::handle);
        }
        CHANNEL.registerMessage(id++, AnnulDocumentPacket.class, AnnulDocumentPacket::encode, AnnulDocumentPacket::decode, AnnulDocumentPacket::handle);
        CHANNEL.registerMessage(id++, HistoryRequestPacket.class, HistoryRequestPacket::encode, HistoryRequestPacket::decode, HistoryRequestPacket::handle);
        CHANNEL.registerMessage(id++, HistoryPacket.class, HistoryPacket::encode, HistoryPacket::decode, HistoryPacket::handle);
        CHANNEL.registerMessage(id++, PrintFinesPacket.class, PrintFinesPacket::encode, PrintFinesPacket::decode, PrintFinesPacket::handle);
        CHANNEL.registerMessage(id++, BasicTabletAuthPacket.class, BasicTabletAuthPacket::encode, BasicTabletAuthPacket::decode, BasicTabletAuthPacket::handle);
        CHANNEL.registerMessage(id++, BasicTabletAuthResultPacket.class, BasicTabletAuthResultPacket::encode, BasicTabletAuthResultPacket::decode, BasicTabletAuthResultPacket::handle);
        CHANNEL.registerMessage(id++, BasicPlayersRequestPacket.class, BasicPlayersRequestPacket::encode, BasicPlayersRequestPacket::decode, BasicPlayersRequestPacket::handle);
        CHANNEL.registerMessage(id++, BasicPlayersListPacket.class, BasicPlayersListPacket::encode, BasicPlayersListPacket::decode, BasicPlayersListPacket::handle);
            CHANNEL.registerMessage(id++, BindGovCardPacket.class,
                BindGovCardPacket::encode, BindGovCardPacket::decode, BindGovCardPacket::handle);
        CHANNEL.registerMessage(id++, RequestBasicPlayersPacket.class,
                RequestBasicPlayersPacket::encode, RequestBasicPlayersPacket::decode, RequestBasicPlayersPacket::handle);
        CHANNEL.registerMessage(id++, ClearPlayerDocPacket.class,
                ClearPlayerDocPacket::encode, ClearPlayerDocPacket::decode, ClearPlayerDocPacket::handle);
        CHANNEL.registerMessage(id++, AtmActionPacket.class,
                AtmActionPacket::encode, AtmActionPacket::decode, AtmActionPacket::handle);
}
}