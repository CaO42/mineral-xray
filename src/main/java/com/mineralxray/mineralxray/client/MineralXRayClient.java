package com.mineralxray.mineralxray.client;

import com.mineralxray.mineralxray.MineralXRay;
import com.mineralxray.mineralxray.MineralXRayConfig;
import com.mineralxray.mineralxray.client.whitelist.WhitelistEditor;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = MineralXRay.MOD_ID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = MineralXRay.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public class MineralXRayClient {
    public MineralXRayClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            OreWhitelist.reload();
            XRayState.setTransparentTerrainEnabled(MineralXRayConfig.TRANSPARENT_MODE_DEFAULT.get());
        });
        MineralXRay.LOGGER.info("Mineral XRay client ready");
    }

    @SubscribeEvent
    static void onConfigLoad(ModConfigEvent.Loading event) {
        if (event.getConfig().getModId().equals(MineralXRay.MOD_ID)) {
            OreWhitelist.reload();
        }
    }

    @SubscribeEvent
    static void onConfigReload(ModConfigEvent.Reloading event) {
        if (!event.getConfig().getModId().equals(MineralXRay.MOD_ID)) {
            return;
        }
        // SPEC.save() from an in-game panel edit already reloaded and refreshed.
        if (WhitelistEditor.consumeSelfSaveEcho()) {
            return;
        }
        OreWhitelist.reload();
        Minecraft mc = Minecraft.getInstance();
        OreXRayRenderer.refreshAfterWhitelistChange(mc);
        if (XRayState.isTransparentTerrainEnabled()) {
            XRayState.requestChunkRebuild();
        }
    }
}
