package com.mvd.wheel.client;

import com.mvd.wheel.MvdWheelMod;
import com.mvd.wheel.client.gui.WheelScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MvdWheelMod.MODID, value = Dist.CLIENT)
public class ClientEvents {
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        while (KeyBindings.WHEEL.consumeClick()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.screen != null) return;
            if (mc.hitResult instanceof EntityHitResult hit
                    && hit.getEntity() instanceof Player target
                    && target != mc.player) {
                ClientSoundHelper.playWheelSelect();
                mc.setScreen(new WheelScreen(target));
            }
        }
    }
}