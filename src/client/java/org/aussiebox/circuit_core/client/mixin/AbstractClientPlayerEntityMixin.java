package org.aussiebox.circuit_core.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.Identifier;
import org.aussiebox.circuit_core.CircuitCore;
import org.aussiebox.circuit_core.client.fpanim.FirstPersonAnimatable;
import org.aussiebox.circuit_core.client.fpanim.FirstPersonAnimation;
import org.aussiebox.circuit_core.client.fpanim.collector.FirstPersonAnimationCollector;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractClientPlayerEntity.class)
public class AbstractClientPlayerEntityMixin implements FirstPersonAnimatable {
    @Unique @Nullable Identifier animation = null;
    @Unique float animTicks = 0;
    @Unique int sourcePriority = 0;

    @Override
    public void circuitCore$startAnimation(Identifier animation) {
        this.animTicks = 0;
        this.animation = animation;
        this.animTicks = 0; // juuuuust in case lol
    }

    @Override
    public void circuitCore$startAnimation(Identifier animation, int sourcePriority) {
        if (this.sourcePriority > sourcePriority) return;

        this.sourcePriority = sourcePriority;
        this.circuitCore$startAnimation(animation);
    }

    @Override
    public Identifier circuitCore$getAnimation() {
        return animation;
    }

    @Override
    public void circuitCore$stopAnimation() {
        this.animation = null;
        this.animTicks = 0;
    }

    @Override
    public float circuitCore$getAnimTicks() {
        return animTicks + MinecraftClient.getInstance().getRenderTickCounter().getTickProgress(false);
    }

    @Override
    public int circuitCore$getSourcePriority() {
        return sourcePriority;
    }

    @Override
    public void circuitCore$animTick() {
        if (animation == null) this.circuitCore$startAnimation(CircuitCore.id("animation"));

        if (animation != null && FirstPersonAnimationCollector.ANIMATIONS.containsKey(animation)) {
            animTicks++;
            FirstPersonAnimation anim = FirstPersonAnimationCollector.ANIMATIONS.get(animation);
            if (animTicks > anim.length()) this.circuitCore$stopAnimation();
        }
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void circuitCore$tickAnimations(CallbackInfo ci) {
        this.circuitCore$animTick();
    }
}
