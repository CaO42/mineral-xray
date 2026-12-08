package com.mineralxray.mineralxray.client.jei;

import com.mineralxray.mineralxray.MineralXRay;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.ResourceLocation;

/**
 * JEI plugin — only loaded by JEI when the mod is present.
 */
@JeiPlugin
public final class MineralXRayJeiPlugin implements IModPlugin {
    public static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(MineralXRay.MOD_ID, "jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGhostIngredientHandler(AbstractContainerScreen.class, new WhitelistGhostIngredientHandler());
        registration.addGlobalGuiHandler(new WhitelistGlobalGuiHandler());
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        JeiRuntimeAccess.set(jeiRuntime);
        MineralXRay.LOGGER.info("JEI runtime available — mineral whitelist panel enabled");
    }

    @Override
    public void onRuntimeUnavailable() {
        JeiRuntimeAccess.set(null);
    }
}
