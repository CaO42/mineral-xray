package com.mineralxray.mineralxray.client.mixin;

import com.mineralxray.mineralxray.client.XRayState;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * H+X: skip smooth lighting so buried ore faces are not darkened by solid neighbors.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftAmbientOcclusionMixin {

    @Inject(method = "useAmbientOcclusion", at = @At("HEAD"), cancellable = true)
    private static void mineralxray$disableAoInFlatMode(CallbackInfoReturnable<Boolean> cir) {
        if (XRayState.isFlatFullbrightOreMode()) {
            cir.setReturnValue(false);
        }
    }
}
