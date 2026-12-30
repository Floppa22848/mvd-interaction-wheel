package com.mvd.wheel.registry;

import com.mvd.wheel.MvdWheelMod;
import com.mvd.wheel.item.BasicTabletItem;
import com.mvd.wheel.item.MvdTabletItem;
import com.mvd.wheel.item.PrintedFineItem;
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
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MvdWheelMod.MODID);

    public static final RegistryObject<Item> MVD_TABLET = ITEMS.register("mvd_tablet",
            () -> new MvdTabletItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> PHONE = ITEMS.register("phone", () -> new com.mvd.wheel.item.PhoneItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> MVD_BASIC_TABLET = ITEMS.register("mvd_basic_tablet",
            () -> new BasicTabletItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> PRINTED_FINE = ITEMS.register("printed_fine",
            () -> new PrintedFineItem(new Item.Properties().stacksTo(16)));

    public static void register(IEventBus bus) { ITEMS.register(bus); }

    @SubscribeEvent
    public static void addToTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(MVD_TABLET.get());
            event.accept(PHONE.get());
            event.accept(MVD_BASIC_TABLET.get());
            event.accept(PRINTED_FINE.get());
        }
    }
}