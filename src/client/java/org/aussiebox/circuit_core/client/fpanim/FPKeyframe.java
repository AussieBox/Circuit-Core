package org.aussiebox.circuit_core.client.fpanim;

import com.zigythebird.playeranimcore.easing.EasingType;
import org.jetbrains.annotations.Nullable;
//? <26.4
import team.unnamed.mocha.parser.ast.Expression;
//? 26.4
//import org.redlance.mocha.parser.ast.Expression;

import java.util.List;

public class FPKeyframe {
    public final float start, end;
    public final EasingType easingType;
    @Nullable public final List<List<Expression>> easingArgs;

    public FPKeyframe(float start, float end, EasingType easingType, @Nullable List<List<Expression>> easingArgs) {
        this.start = start * 20;
        this.end = end * 20;
        this.easingType = easingType;
        this.easingArgs = easingArgs;
    }
}
