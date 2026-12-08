package com.mineralxray.mineralxray.client.jei;

import net.neoforged.fml.ModList;

/**
 * Safe entry points from non-JEI code. Never classloads JEI classes unless JEI is present.
 */
public final class JeiCompat {
    private static final boolean JEI_LOADED = ModList.get().isLoaded("jei");

    private JeiCompat() {}

    public static boolean isJeiLoaded() {
        return JEI_LOADED;
    }

    /**
     * Show the whitelist panel when JEI is installed and its ingredient list is open.
     * If JEI is absent, returns false (panel is JEI-linked UI).
     */
    public static boolean shouldShowWhitelistPanel() {
        if (!JEI_LOADED) {
            return false;
        }
        return JeiRuntimeAccess.isIngredientListDisplayed();
    }
}
