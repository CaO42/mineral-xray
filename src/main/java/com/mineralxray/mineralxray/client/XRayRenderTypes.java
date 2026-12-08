package com.mineralxray.mineralxray.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;

/**
 * Custom render types for the ore x-ray overlay.
 * <p>
 * GREATER_DEPTH_TEST + COLOR_WRITE (no depth write): fragments pass where the depth
 * buffer already holds closer geometry (solid terrain), so ores paint through walls.
 * Ore-vs-ore occlusion is handled by drawing far ores before near ores (painter's algorithm),
 * since we intentionally do not write depth (writing depth with GREATER would still let
 * farther ores pass the test and paint over nearer ones).
 */
public final class XRayRenderTypes extends RenderType {
    public static final RenderType ORE_XRAY = create(
            "mineralxray_ore_xray",
            DefaultVertexFormat.BLOCK,
            VertexFormat.Mode.QUADS,
            2097152,
            false,
            false,
            CompositeState.builder()
                    .setShaderState(RenderStateShard.RENDERTYPE_SOLID_SHADER)
                    .setLightmapState(LIGHTMAP)
                    .setTextureState(BLOCK_SHEET)
                    .setTransparencyState(NO_TRANSPARENCY)
                    .setWriteMaskState(COLOR_WRITE)
                    .setDepthTestState(GREATER_DEPTH_TEST)
                    .setCullState(CULL)
                    .createCompositeState(false)
    );

    private XRayRenderTypes(String name, VertexFormat format, VertexFormat.Mode mode, int bufferSize,
                            boolean affectsCrumbling, boolean sortOnUpload, Runnable setupState, Runnable clearState) {
        super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, setupState, clearState);
    }
}
