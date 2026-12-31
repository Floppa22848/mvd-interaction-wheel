package com.mvd.wheel;

import com.mvd.wheel.network.ModNetwork;
import com.mvd.wheel.registry.ModBlocks;
import com.mvd.wheel.registry.ModItems;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(MvdWheelMod.MODID)
public class MvdWheelMod {
    public static final String MODID = "mvdwheel";

    public MvdWheelMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.register(modBus);
        ModItems.register(modBus);
        ModNetwork.register();
        MinecraftForge.EVENT_BUS.register(this);
    }
}