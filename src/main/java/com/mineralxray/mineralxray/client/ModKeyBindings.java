package com.mineralxray.mineralxray.client;

import com.mineralxray.mineralxray.MineralXRay;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = MineralXRay.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class ModKeyBindings {
    public static final String CATEGORY = "key.categories.mineralxray";

    public static final KeyMapping TOGGLE_ORE_XRAY = new KeyMapping(
            "key.mineralxray.toggle_ore_xray",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_X,
            CATEGORY
    );

    public static final KeyMapping TOGGLE_TRANSPARENT = new KeyMapping(
            "key.mineralxray.toggle_transparent",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_H,
            CATEGORY
    );

    private ModKeyBindings() {}

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(TOGGLE_ORE_XRAY);
        event.register(TOGGLE_TRANSPARENT);
    }
}
