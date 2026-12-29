package com.mvd.wheel.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public class ClientSoundHelper {
    private static void play(String id, float volume, float pitch) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        SoundEvent ev = BuiltInRegistries.SOUND_EVENT.get(new ResourceLocation("minecraft", id));
        if (ev != null) mc.player.playSound(ev, volume, pitch);
    }

    public static void playWheelSelect() {
        play("ui.button.click", 0.7f, 1.5f);
        play("block.note_block.hat", 0.5f, 1.8f);
    }

    public static void playPageTurn() {
        play("item.book.page_turn", 0.8f, 1.0f);
    }

    public static void playTabletBeep() {
        play("note_block.pling", 0.7f, 2.0f);
    }

    public static void playError() {
        play("note_block.bass", 0.7f, 0.5f);
    }
}