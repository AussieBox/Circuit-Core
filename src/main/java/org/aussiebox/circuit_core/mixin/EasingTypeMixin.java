package org.aussiebox.circuit_core.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.zigythebird.playeranimcore.easing.EasingType;
import com.zigythebird.playeranimcore.easing.EasingTypeTransformer;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EasingType.class)
public class EasingTypeMixin {
    @Shadow @Final private EasingTypeTransformer transformer;

    @ModifyReturnValue(method = "apply(FFLjava/lang/Float;F)F", at = @At("RETURN"))
    private float circuitCore$whyAreWeIgnoringParametersEntirelyWhatTheFuck(float original, float startValue, float endValue, @Nullable Float easingValue, float lerpValue) {
        return transformer.apply(startValue, endValue, easingValue, lerpValue);
    }
}
