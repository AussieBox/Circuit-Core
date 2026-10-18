package org.aussiebox.circuit_core.pal.handler.fp;

import org.aussiebox.circuit_core.pal.PALAnimation;
import org.aussiebox.circuit_core.pal.animation.AnimationData;
import org.aussiebox.circuit_core.pal.animation.fp.FirstPersonAnimationData;
import org.aussiebox.circuit_core.pal.handler.HandlerData;
import org.jetbrains.annotations.Nullable;

public class FirstPersonHandlerData implements HandlerData {
    @Nullable
    private PALAnimation<FirstPersonAnimationData> animation;

    @Override
    public @Nullable PALAnimation<FirstPersonAnimationData> getAnimation() {
        return animation;
    }

    @SuppressWarnings("unchecked")
    @Override
    public void setAnimation(@Nullable PALAnimation<? extends AnimationData> animation) {
        if (animation == null) {
            this.animation = null;
            return;
        }
        if (animation.data instanceof FirstPersonAnimationData) this.animation = (PALAnimation<FirstPersonAnimationData>) animation;
    }

    @Override
    public Class<? extends AnimationData> getAnimationDataClass() {
        return FirstPersonAnimationData.class;
    }
}
