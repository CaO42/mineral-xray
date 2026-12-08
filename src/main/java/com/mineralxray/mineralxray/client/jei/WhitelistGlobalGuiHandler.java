package com.mineralxray.mineralxray.client.jei;

import com.mineralxray.mineralxray.client.whitelist.WhitelistPanel;
import mezz.jei.api.gui.handlers.IGlobalGuiHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;

import java.util.Collection;
import java.util.List;

/**
 * Tells JEI about our left panel so its overlays can avoid covering it.
 */
public final class WhitelistGlobalGuiHandler implements IGlobalGuiHandler {
    @Override
    public Collection<Rect2i> getGuiExtraAreas() {
        if (!JeiCompat.shouldShowWhitelistPanel()) {
            return List.of();
        }
        Screen screen = Minecraft.getInstance().screen;
        if (screen == null || !WhitelistPanel.shouldShow(screen)) {
            return List.of();
        }
        return List.of(WhitelistPanel.absoluteBounds(screen));
    }
}
