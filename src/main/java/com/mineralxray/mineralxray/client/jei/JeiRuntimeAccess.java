package com.mineralxray.mineralxray.client.jei;

import mezz.jei.api.runtime.IJeiRuntime;
import org.jetbrains.annotations.Nullable;

/**
 * Holds JEI runtime when the plugin is active. Only touched while JEI is loaded.
 */
public final class JeiRuntimeAccess {
    private static @Nullable IJeiRuntime runtime;

    private JeiRuntimeAccess() {}

    public static void set(@Nullable IJeiRuntime value) {
        runtime = value;
    }

    public static boolean isIngredientListDisplayed() {
        if (runtime == null) {
            return false;
        }
        try {
            return runtime.getGuiRuntime().getIngredientListOverlay().isListDisplayed();
        } catch (Throwable t) {
            return false;
        }
    }
}
