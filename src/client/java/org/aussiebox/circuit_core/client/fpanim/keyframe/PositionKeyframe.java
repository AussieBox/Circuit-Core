package org.aussiebox.circuit_core.client.fpanim.keyframe;

import com.zigythebird.playeranimcore.easing.EasingType;
import net.minecraft.util.math.Vec3d;
import org.aussiebox.circuit_core.client.fpanim.FPKeyframe;
//? <26.4
import team.unnamed.mocha.parser.ast.Expression;
//? 26.4
//import org.redlance.mocha.parser.ast.Expression;

import java.util.List;

public class PositionKeyframe extends FPKeyframe {
    public final List<List<Expression>> position;

    public PositionKeyframe(float start, float end, List<List<Expression>> position, EasingType easingType, List<List<Expression>> easingArgs) {
        super(start, end, easingType, easingArgs);
        this.position = position;
    }
}
