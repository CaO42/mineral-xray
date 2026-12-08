package com.mineralxray.mineralxray.client.mixin;

import com.mineralxray.mineralxray.client.XRayState;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Transparent-terrain mode meshes buried ore faces that sit against solid neighbors.
 * Those faces normally sample light from the neighbor cell (often 0 → pitch black).
 * Force fullbright for all block light queries while that mode is on so ore textures
 * stay readable; only ores are meshed in this mode anyway.
 */
@Mixin(LevelRenderer.class)
public abstract class LevelRendererLightMixin {

    @Inject(
            method = "getLightColor(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)I",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void mineralxray$fullbrightInTransparentMode(
            BlockAndTintGetter level,
            BlockState state,
            BlockPos pos,
            CallbackInfoReturnable<Integer> cir
    ) {
        if (XRayState.isTransparentTerrainEnabled()) {
            cir.setReturnValue(LightTexture.FULL_BRIGHT);
        }
    }
}
