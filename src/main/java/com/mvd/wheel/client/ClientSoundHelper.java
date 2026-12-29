package com.mvd.wheel.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public class ClientSoundHelper {
    private static void play(String id, float volume, float pitch) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getSoundManager() == null) return;
        SoundEvent ev = BuiltInRegistries.SOUND_EVENT.get(new ResourceLocation("minecraft", id));
        if (ev != null) {
            mc.getSoundManager().play(SimpleSoundInstance.forUI(ev, pitch, volume));
        }
    }

    public static void playWheelSelect() {
        play("ui.button.click", 0.9f, 1.9f);
        play("block.note_block.hat", 0.8f, 1.6f);
        play("block.stone_button.click_on", 0.6f, 1.4f);
    }

    public static void playPageTurn() {
        play("item.book.page_turn", 0.9f, 1.1f);
    }

    public static void playTabletBeep() {
        play("block.note_block.pling", 0.9f, 1.8f);
        play("ui.button.click", 0.5f, 1.0f);
    }

    public static void playError() {
        play("block.note_block.bass", 0.9f, 0.6f);
    }

    public static void playSuccess() {
        play("block.note_block.chime", 0.9f, 1.4f);
    }

    public static void playStamp() {
        play("block.wood.place", 0.9f, 0.55f);
        play("ui.button.click", 0.7f, 0.6f);
        play("block.stone_button.click_on", 0.5f, 0.7f);
    }
}