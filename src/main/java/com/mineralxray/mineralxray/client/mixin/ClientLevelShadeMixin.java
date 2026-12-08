package com.mineralxray.mineralxray.client.mixin;

import com.mineralxray.mineralxray.client.XRayState;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * H+X: force directional cube shade to 1.0 so down/side faces match up faces.
 */
@Mixin(ClientLevel.class)
public abstract class ClientLevelShadeMixin {

    @Inject(method = "getShade(Lnet/minecraft/core/Direction;Z)F", at = @At("HEAD"), cancellable = true)
    private void mineralxray$flatShade(Direction direction, boolean shade, CallbackInfoReturnable<Float> cir) {
        if (XRayState.isFlatFullbrightOreMode()) {
            cir.setReturnValue(1.0F);
        }
    }

    @Inject(method = "getShade(FFFZ)F", at = @At("HEAD"), cancellable = true)
    private void mineralxray$flatShadeNormals(float normalX, float normalY, float normalZ, boolean shade, CallbackInfoReturnable<Float> cir) {
        if (XRayState.isFlatFullbrightOreMode()) {
            cir.setReturnValue(1.0F);
        }
    }
}
