package com.mvd.wheel.registry;

import com.mvd.wheel.MvdWheelMod;
import com.mvd.wheel.item.BasicTabletItem;
import com.mvd.wheel.item.MvdTabletItem;
import com.mvd.wheel.item.PhoneItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = MvdWheelMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MvdWheelMod.MODID);

    public static final RegistryObject<Item> MVD_TABLET = ITEMS.register("mvd_tablet",
            () -> new MvdTabletItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> BASIC_TABLET = ITEMS.register("basic_tablet",
            () -> new BasicTabletItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> PHONE = ITEMS.register("phone",
            () -> new PhoneItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> ATM = ITEMS.register("atm",
            () -> new BlockItem(ModBlocks.ATM.get(), new Item.Properties()));

    public static final RegistryObject<Item> PRINTED_FINE = ITEMS.register("printed_fine",
            () -> new Item(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> COIN_1 = ITEMS.register("coin_1", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> COIN_5 = ITEMS.register("coin_5", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> COIN_10 = ITEMS.register("coin_10", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> NOTE_50 = ITEMS.register("note_50", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> NOTE_100 = ITEMS.register("note_100", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> NOTE_200 = ITEMS.register("note_200", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> NOTE_500 = ITEMS.register("note_500", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> NOTE_1000 = ITEMS.register("note_1000", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> NOTE_2000 = ITEMS.register("note_2000", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> NOTE_5000 = ITEMS.register("note_5000", () -> new Item(new Item.Properties()));

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }

    @SubscribeEvent
    public static void addToTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(MVD_TABLET.get());
            event.accept(BASIC_TABLET.get());
            event.accept(PHONE.get());
            event.accept(ATM.get());
            event.accept(PRINTED_FINE.get());
            event.accept(COIN_1.get());
            event.accept(COIN_5.get());
            event.accept(COIN_10.get());
            event.accept(NOTE_50.get());
            event.accept(NOTE_100.get());
            event.accept(NOTE_200.get());
            event.accept(NOTE_500.get());
            event.accept(NOTE_1000.get());
            event.accept(NOTE_2000.get());
            event.accept(NOTE_5000.get());
        }
    }
}