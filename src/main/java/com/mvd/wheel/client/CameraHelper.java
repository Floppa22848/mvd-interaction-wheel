package com.mvd.wheel.client;

import com.mvd.wheel.MvdWheelMod;
import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.File;
import java.lang.reflect.Method;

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
        if (pendingTicks > 0) {
            pendingTicks--;
            if (pendingTicks == 0) {
                Minecraft mc = Minecraft.getInstance();
                mc.setScreen(null);
                takeScreenshot();
                if (returnScreen != null) mc.setScreen(returnScreen);
                returnScreen = null;
            }
        }
    }

    private static void takeScreenshot() {
        Minecraft mc = Minecraft.getInstance();
        File dir = new File(mc.gameDirectory, "screenshots/mvd_phone");
        if (!dir.exists()) dir.mkdirs();
        String name = "mvd_" + System.currentTimeMillis() + ".png";
        try {
            Class<?> cls = Screenshot.class;
            for (Method m : cls.getMethods()) {
                if (!m.getName().equals("grab")) continue;
                Class<?>[] p = m.getParameterTypes();
                if (p.length == 2 && p[0] == File.class && p[1] == String.class) {
                    m.invoke(null, dir, name);
                    lastPhotoName = name; return;
                }
                if (p.length == 3 && p[0] == File.class && p[1] == String.class && p[2] == RenderTarget.class) {
                    m.invoke(null, dir, name, mc.getMainRenderTarget());
                    lastPhotoName = name; return;
                }
                if (p.length == 4 && p[0] == File.class && p[1] == String.class && p[2] == RenderTarget.class) {
                    m.invoke(null, dir, name, mc.getMainRenderTarget(), null);
                    lastPhotoName = name; return;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String getLastPhotoName() { return lastPhotoName; }
    public static File getPhotoDir() {
        return new File(Minecraft.getInstance().gameDirectory, "screenshots/mvd_phone");
    }
}