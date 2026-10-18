package org.aussiebox.circuit_core.client.fpanim.keyframe;

import com.zigythebird.playeranimcore.easing.EasingType;
import org.aussiebox.circuit_core.client.fpanim.FPKeyframe;
import team.unnamed.mocha.parser.ast.Expression;

import java.util.List;

public class ScaleKeyframe extends FPKeyframe {
    public final List<List<Expression>> scale;

    public ScaleKeyframe(float start, float end, List<List<Expression>> scale, EasingType easingType, List<List<Expression>> easingArgs) {
        super(start, end, easingType, easingArgs);
        this.scale = scale;
    }
}