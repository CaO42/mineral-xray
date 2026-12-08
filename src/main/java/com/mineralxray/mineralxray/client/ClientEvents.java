package com.mineralxray.mineralxray.client;

import com.mineralxray.mineralxray.MineralXRay;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;

@EventBusSubscriber(modid = MineralXRay.MOD_ID, value = Dist.CLIENT)
public final class ClientEvents {
    private ClientEvents() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }

        while (ModKeyBindings.TOGGLE_ORE_XRAY.consumeClick()) {
            boolean enabled = XRayState.toggleOreXRay();
            mc.player.displayClientMessage(
                    Component.translatable(enabled
                            ? "message.mineralxray.ore_xray_on"
                            : "message.mineralxray.ore_xray_off"),
                    true
            );
        }

        while (ModKeyBindings.TOGGLE_TRANSPARENT.consumeClick()) {
            boolean enabled = XRayState.toggleTransparentTerrain();
            mc.player.displayClientMessage(
                    Component.translatable(enabled
                            ? "message.mineralxray.transparent_on"
                            : "message.mineralxray.transparent_off"),
                    true
            );
        }

        if (XRayState.consumeChunkRebuildRequest() && mc.levelRenderer != null) {
            mc.levelRenderer.allChanged();
        }

        OreXRayRenderer.clientTick(mc);
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        OreXRayRenderer.onRenderLevel(event);
    }

    @SubscribeEvent
    public static void onTagsUpdated(TagsUpdatedEvent event) {
        OreWhitelist.reload();
        OreXRayRenderer.clearCache();
    }
}
