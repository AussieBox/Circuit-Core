package org.aussiebox.circuit_core.pal.handler.fp;

import net.minecraft.item.ItemStack;
import org.aussiebox.circuit_core.pal.PALAnimation;
import org.aussiebox.circuit_core.pal.animation.AnimationData;
import org.aussiebox.circuit_core.pal.animation.fp.FirstPersonStackAnimationData;
import org.aussiebox.circuit_core.pal.handler.HandlerData;
import org.aussiebox.circuit_core.util.Hand;
import org.aussiebox.circuit_core.util.Observable;
import org.jetbrains.annotations.Nullable;

public class FirstPersonStackHandlerData implements HandlerData {
    @Nullable
    private PALAnimation<FirstPersonStackAnimationData> animation;

    public Observable<ItemStack> stack = Observable.of(null);
    public Observable<Hand> activeHand = Observable.of(Hand.NONE);

    @Override
    public @Nullable PALAnimation<FirstPersonStackAnimationData> getAnimation() {
        return animation;
    }

    @SuppressWarnings("unchecked")
    @Override
    public void setAnimation(@Nullable PALAnimation<? extends AnimationData> animation) {
        if (animation == null) {
            this.animation = null;
            return;
        }
        if (animation.data instanceof FirstPersonStackAnimationData) this.animation = (PALAnimation<FirstPersonStackAnimationData>) animation;
    }

    @Override
    public Class<? extends AnimationData> getAnimationDataClass() {
        return FirstPersonStackAnimationData.class;
    }

    public @Nullable net.minecraft.util.Hand getVanillaHand() {
        if (activeHand.get() == Hand.MAIN_HAND) return net.minecraft.util.Hand.MAIN_HAND;
        if (activeHand.get() == Hand.OFF_HAND) return net.minecraft.util.Hand.OFF_HAND;
        return null;
    }
}
