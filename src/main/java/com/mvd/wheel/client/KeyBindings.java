package com.mvd.wheel.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class KeyBindings {
    public static final KeyMapping WHEEL = new KeyMapping(
            "key.mvdwheel.wheel",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_Y,
            "category.mvdwheel"
    );
}