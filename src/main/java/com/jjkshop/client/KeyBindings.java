package com.jjkshop.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public final class KeyBindings {

    public static final KeyMapping OPEN_SHOP = new KeyMapping(
            "key.jjkshop.open",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_Y,
            "key.categories.jjkshop");

    private KeyBindings() {
    }
}
