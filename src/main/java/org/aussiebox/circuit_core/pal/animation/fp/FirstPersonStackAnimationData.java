package org.aussiebox.circuit_core.pal.animation.fp;

import com.zigythebird.playeranimcore.animation.Animation;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import org.aussiebox.circuit_core.CircuitCoreConstants;
import org.aussiebox.circuit_core.pal.animation.StackAnimationData;
import org.aussiebox.circuit_core.pal.handler.HandlerData;
import org.aussiebox.circuit_core.pal.handler.fp.FirstPersonHandlerData;
import org.aussiebox.circuit_core.pal.handler.fp.FirstPersonStackHandlerData;
import org.aussiebox.circuit_core.util.Observable;

public class FirstPersonStackAnimationData extends FirstPersonAnimationData {
    public final Observable<Item> expectedItem;
    public final Observable<StackAnimationData.Behavior> behavior;

    public FirstPersonStackAnimationData() {
        super();
        this.expectedItem = Observable.of(Items.AIR);
        this.behavior = Observable.of(StackAnimationData.DEFAULT_BEHAVIOR);
    }

    public FirstPersonStackAnimationData(Identifier id, Identifier leftHandedId, Identifier rightHandedId, Animation.LoopType loopType, Item expectedItem, StackAnimationData.Behavior behavior) {
        super(id, leftHandedId, rightHandedId, loopType);
        this.expectedItem = Observable.of(expectedItem);
        this.behavior = Observable.of(behavior);

        this.expectedItem.observe(item -> notifyObservers());
        this.behavior.observe(behavior1 -> notifyObservers());
    }

    public FirstPersonStackAnimationData(Identifier id, Animation.LoopType loopType, Item expectedItem, StackAnimationData.Behavior behavior) {
        super(id, loopType);
        this.expectedItem = Observable.of(expectedItem);
        this.behavior = Observable.of(behavior);

        this.expectedItem.observe(item -> notifyObservers());
        this.behavior.observe(behavior1 -> notifyObservers());
    }

    public FirstPersonStackAnimationData(Identifier id, Identifier leftHandedId, Identifier rightHandedId, Animation.LoopType loopType, Item expectedItem) {
        super(id, leftHandedId, rightHandedId, loopType);
        this.expectedItem = Observable.of(expectedItem);
        this.behavior = Observable.of(StackAnimationData.DEFAULT_BEHAVIOR);

        this.expectedItem.observe(item -> notifyObservers());
        this.behavior.observe(behavior1 -> notifyObservers());
    }

    public FirstPersonStackAnimationData(Identifier id, Animation.LoopType loopType, Item expectedItem) {
        super(id, loopType);
        this.expectedItem = Observable.of(expectedItem);
        this.behavior = Observable.of(StackAnimationData.DEFAULT_BEHAVIOR);

        this.expectedItem.observe(item -> notifyObservers());
        this.behavior.observe(behavior1 -> notifyObservers());
    }

    @Override
    public HandlerData newHandlerData() {
        return new FirstPersonStackHandlerData();
    }

    @Override
    public Class<? extends HandlerData> handlerDataClass() {
        return FirstPersonStackHandlerData.class;
    }
}
