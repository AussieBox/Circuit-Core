package org.aussiebox.circuit_core.client.fpanim.keyframe;

import com.zigythebird.playeranimcore.easing.EasingType;
import org.aussiebox.circuit_core.client.fpanim.FPKeyframe;
import team.unnamed.mocha.parser.ast.Expression;

import java.util.List;

public class RotationKeyframe extends FPKeyframe {
    public final List<List<Expression>> rotation;

    public RotationKeyframe(float start, float end, List<List<Expression>> rotation, EasingType easingType, List<List<Expression>> easingArgs) {
        super(start, end, easingType, easingArgs);
        this.rotation = rotation;
    }
}