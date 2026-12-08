package com.mineralxray.mineralxray.client.mixin;

import com.mineralxray.mineralxray.client.OreWhitelist;
import com.mineralxray.mineralxray.client.XRayState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Transparent-terrain mode skips non-ore chunk geometry, but Minecraft still treats
 * those neighbors as occluding for face culling. Force every face of whitelist ores
 * to mesh so buried ores keep a full cube.
 */
@Mixin(Block.class)
public abstract class BlockShouldRenderFaceMixin {

    @Inject(method = "shouldRenderFace", at = @At("HEAD"), cancellable = true)
    private static void mineralxray$forceOreFaces(
            BlockState state,
            BlockGetter level,
            BlockPos offset,
            Direction face,
            BlockPos pos,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (XRayState.isTransparentTerrainEnabled() && OreWhitelist.isWhitelisted(state)) {
            cir.setReturnValue(true);
        }
    }
}
