package org.aussiebox.circuit_core.pal.animation.fp;

import com.zigythebird.playeranimcore.animation.Animation;
import net.minecraft.util.Identifier;
import org.aussiebox.circuit_core.CircuitCoreConstants;
import org.aussiebox.circuit_core.pal.animation.AnimationData;
import org.aussiebox.circuit_core.pal.handler.HandlerData;
import org.aussiebox.circuit_core.pal.handler.StackHandlerData;
import org.aussiebox.circuit_core.pal.handler.fp.FirstPersonHandlerData;

public class FirstPersonAnimationData extends AnimationData {
    public final Identifier leftHandedId;
    public final Identifier rightHandedId;

    public FirstPersonAnimationData() {
        super();
        this.leftHandedId = CircuitCoreConstants.NO_ANIMATION;
        this.rightHandedId = CircuitCoreConstants.NO_ANIMATION;
    }

    public FirstPersonAnimationData(Identifier id, Identifier leftHandedId, Identifier rightHandedId, Animation.LoopType loopType) {
        super(id, loopType);
        this.leftHandedId = leftHandedId;
        this.rightHandedId = rightHandedId;
    }

    public FirstPersonAnimationData(Identifier id, Animation.LoopType loopType) {
        super(id, loopType);
        this.leftHandedId = id.withSuffixedPath("_left");
        this.rightHandedId = id.withSuffixedPath("_right");
    }

    @Override
    public boolean matchesId(Identifier id) {
        return this.id.equals(id) || this.leftHandedId.equals(id) || this.rightHandedId.equals(id);
    }

    @Override
    public HandlerData newHandlerData() {
        return new FirstPersonHandlerData();
    }

    @Override
    public Class<? extends HandlerData> handlerDataClass() {
        return FirstPersonHandlerData.class;
    }
}
