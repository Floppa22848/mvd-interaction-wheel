package com.mvd.wheel.client;

import com.mvd.wheel.MvdWheelMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.File;

@Mod.EventBusSubscriber(modid = MvdWheelMod.MODID, value = Dist.CLIENT)
public class CameraHelper {
    private static int pendingTicks = 0;
    private static Screen returnScreen = null;
    private static String lastPhotoName = "";

    public static void requestPhoto(Screen returnTo) {
        returnScreen = returnTo;
        pendingTicks = 3;
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (pendingTicks <= 0) return;
        pendingTicks--;
        Minecraft mc = Minecraft.getInstance();
        if (pendingTicks == 2) {
            mc.setScreen(null);
        } else if (pendingTicks == 1) {
            takeScreenshot();
        } else if (pendingTicks == 0) {
            if (returnScreen != null) mc.setScreen(returnScreen);
            returnScreen = null;
        }
    }

    private static void takeScreenshot() {
        Minecraft mc = Minecraft.getInstance();
        String name = "mvd_" + System.currentTimeMillis() + ".png";
        try {
            Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), (net.minecraft.network.chat.Component msg) -> {});
            lastPhotoName = name;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String getLastPhotoName() { return lastPhotoName; }

    public static File getScreenshotDir() {
        return new File(Minecraft.getInstance().gameDirectory, "screenshots");
    }
}