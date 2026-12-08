package com.mineralxray.mineralxray.client;

import com.mineralxray.mineralxray.MineralXRay;
import com.mineralxray.mineralxray.client.jei.JeiCompat;
import com.mineralxray.mineralxray.client.whitelist.WhitelistPanel;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

@EventBusSubscriber(modid = MineralXRay.MOD_ID, value = Dist.CLIENT)
public final class WhitelistPanelEvents {
    private WhitelistPanelEvents() {}

    @SubscribeEvent
    public static void onScreenRender(ScreenEvent.Render.Post event) {
        if (!JeiCompat.shouldShowWhitelistPanel()) {
            return;
        }
        Screen screen = event.getScreen();
        if (!WhitelistPanel.shouldShow(screen)) {
            return;
        }
        WhitelistPanel.render(event.getGuiGraphics(), screen, event.getMouseX(), event.getMouseY());
    }

    @SubscribeEvent
    public static void onMouseClicked(ScreenEvent.MouseButtonPressed.Pre event) {
        if (!JeiCompat.shouldShowWhitelistPanel()) {
            return;
        }
        Screen screen = event.getScreen();
        if (!WhitelistPanel.shouldShow(screen)) {
            return;
        }
        if (WhitelistPanel.mouseClicked(screen, event.getMouseX(), event.getMouseY(), event.getButton())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onMouseScrolled(ScreenEvent.MouseScrolled.Pre event) {
        if (!JeiCompat.shouldShowWhitelistPanel()) {
            return;
        }
        Screen screen = event.getScreen();
        if (!WhitelistPanel.shouldShow(screen)) {
            return;
        }
        if (WhitelistPanel.mouseScrolled(screen, event.getMouseX(), event.getMouseY(), event.getScrollDeltaY())) {
            event.setCanceled(true);
        }
    }
}
