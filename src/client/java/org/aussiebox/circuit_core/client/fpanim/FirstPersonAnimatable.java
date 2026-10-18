package org.aussiebox.circuit_core.client.fpanim;

import net.minecraft.util.Identifier;

public interface FirstPersonAnimatable {
    void circuitCore$startAnimation(Identifier animation);
    void circuitCore$startAnimation(Identifier animation, int sourcePriority);
    Identifier circuitCore$getAnimation();
    void circuitCore$stopAnimation();
    float circuitCore$getAnimTicks();
    int circuitCore$getSourcePriority();
    void circuitCore$animTick();
}
