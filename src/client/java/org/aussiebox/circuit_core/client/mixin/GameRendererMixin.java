package org.aussiebox.circuit_core.client.mixin;

import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    //? <26.4 {
    /*@ModifyArg(method = "getBasicProjectionMatrix(F)Lorg/joml/Matrix4f;", at = @At(value = "INVOKE", target = "Lorg/joml/Matrix4f;perspective(FFFF)Lorg/joml/Matrix4f;"), index = 2)
    private float circuitCore$disableFirstPersonCulling(float originalZNear) {
        return 0.001F;
    }
    *///? }
}
