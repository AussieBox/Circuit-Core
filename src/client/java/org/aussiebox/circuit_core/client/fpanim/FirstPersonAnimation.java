package org.aussiebox.circuit_core.client.fpanim;

import net.minecraft.util.math.Vec3d;
import org.aussiebox.circuit_core.client.CircuitCoreClient;
import org.aussiebox.circuit_core.client.fpanim.keyframe.PositionKeyframe;
import org.aussiebox.circuit_core.client.fpanim.keyframe.RotationKeyframe;
import org.aussiebox.circuit_core.client.fpanim.keyframe.ScaleKeyframe;
import org.jspecify.annotations.Nullable;
import org.redlance.mocha.parser.ast.Expression;
import org.redlance.mocha.runtime.value.Value;
//? <26.4 {
/*import team.unnamed.mocha.parser.ast.Expression;
import team.unnamed.mocha.runtime.value.Value;
*///?}
//? <26.4 {

//?}

import java.util.ArrayList;
import java.util.List;

public record FirstPersonAnimation(float length, List<PositionKeyframe> itemPositionKeyframes, List<RotationKeyframe> itemRotationKeyframes, List<ScaleKeyframe> itemScaleKeyframes, List<PositionKeyframe> armPositionKeyframes, List<RotationKeyframe> armRotationKeyframes, List<ScaleKeyframe> armScaleKeyframes, List<PositionKeyframe> otherArmPositionKeyframes, List<RotationKeyframe> otherArmRotationKeyframes, List<ScaleKeyframe> otherArmScaleKeyframes) {

    public FirstPersonAnimation(float length, List<PositionKeyframe> itemPositionKeyframes, List<RotationKeyframe> itemRotationKeyframes, List<ScaleKeyframe> itemScaleKeyframes, List<PositionKeyframe> armPositionKeyframes, List<RotationKeyframe> armRotationKeyframes, List<ScaleKeyframe> armScaleKeyframes, List<PositionKeyframe> otherArmPositionKeyframes, List<RotationKeyframe> otherArmRotationKeyframes, List<ScaleKeyframe> otherArmScaleKeyframes) {
        this.length = length * 20;
        this.itemPositionKeyframes = itemPositionKeyframes;
        this.itemRotationKeyframes = itemRotationKeyframes;
        this.itemScaleKeyframes = itemScaleKeyframes;
        this.armPositionKeyframes = armPositionKeyframes;
        this.armRotationKeyframes = armRotationKeyframes;
        this.armScaleKeyframes = armScaleKeyframes;
        this.otherArmPositionKeyframes = otherArmPositionKeyframes;
        this.otherArmRotationKeyframes = otherArmRotationKeyframes;
        this.otherArmScaleKeyframes = otherArmScaleKeyframes;
    }

    @Nullable
    public PositionKeyframe posKeyAt(float tick) {
        for (PositionKeyframe keyframe : itemPositionKeyframes) {
            if (keyframe.start <= tick && keyframe.end >= tick) return keyframe;
        }
        return null;
    }

    @Nullable
    public RotationKeyframe rotKeyAt(float tick) {
        for (RotationKeyframe keyframe : itemRotationKeyframes) {
            if (keyframe.start <= tick && keyframe.end >= tick) return keyframe;
        }
        return null;
    }

    @Nullable
    public ScaleKeyframe scaleKeyAt(float tick) {
        for (ScaleKeyframe keyframe : itemScaleKeyframes) {
            if (keyframe.start <= tick && keyframe.end >= tick) return keyframe;
        }
        return null;
    }

    @Nullable
    public PositionKeyframe prevPosKeyAt(float tick) {
        PositionKeyframe last = null;
        for (PositionKeyframe keyframe : itemPositionKeyframes) {
            if (keyframe.start <= tick && keyframe.end >= tick) return last;
            else last = keyframe;
        }
        return last;
    }

    @Nullable
    public RotationKeyframe prevRotKeyAt(float tick) {
        RotationKeyframe last = null;
        for (RotationKeyframe keyframe : itemRotationKeyframes) {
            if (keyframe.start <= tick && keyframe.end >= tick) return last;
            else last = keyframe;
        }
        return last;
    }

    @Nullable
    public ScaleKeyframe prevScaleKeyAt(float tick) {
        ScaleKeyframe last = null;
        for (ScaleKeyframe keyframe : itemScaleKeyframes) {
            if (keyframe.start <= tick && keyframe.end >= tick) return last;
            else last = keyframe;
        }
        return last;
    }

    public Vec3d currentPosition(float tick) {
        PositionKeyframe keyframe = this.posKeyAt(tick);
        PositionKeyframe prevKeyframe = this.prevPosKeyAt(tick);
        if (keyframe == null) return Vec3d.ZERO;

        float start = keyframe.start;
        float end = keyframe.end;
        float progress = 0.0F;
        if (start != end) progress = (tick - start) / (end - start);

        if (this.itemPositionKeyframes.size() == 1) progress = 1.0F;

        float animSeconds = tick * 0.05f;
        CircuitCoreClient.mocha.scope().set("query.anim_time", Value.of(animSeconds));

        List<Float> startValues = new ArrayList<>();
        if (prevKeyframe == null) startValues = new ArrayList<>(List.of(0.0F, 0.0F, 0.0F));
        else {
            for (List<Expression> expressions : prevKeyframe.position) {
                //? <26.4
                //startValues.add(CircuitCoreClient.mocha.eval(expressions));
                //? 26.4
                startValues.add(CircuitCoreClient.mocha.interpreter().eval(expressions));
            }
        }

        List<Float> endValues = new ArrayList<>();
        for (List<Expression> expressions : keyframe.position) {
            //? <26.4
            ////? <26.4
            //endValues.add(CircuitCoreClient.mocha.eval(expressions));
            //? 26.4
            endValues.add(CircuitCoreClient.mocha.interpreter().eval(expressions));
            //? 26.4
            endValues.add(CircuitCoreClient.mocha.interpreter().eval(expressions));
        }

        if (startValues.size() < 3 || endValues.size() < 3) return Vec3d.ZERO;

        //? <26.4
        //float easingArg = keyframe.easingArgs != null && !keyframe.easingArgs.isEmpty() ? CircuitCoreClient.mocha.eval(keyframe.easingArgs.getFirst()) : 0;
        //? 26.4
        float easingArg = keyframe.easingArgs != null && !keyframe.easingArgs.isEmpty() ? CircuitCoreClient.mocha.interpreter().eval(keyframe.easingArgs.getFirst()) : 0;
        double finalX = keyframe.easingType.apply(startValues.get(0), endValues.get(0), easingArg, progress);
        double finalY = keyframe.easingType.apply(startValues.get(1), endValues.get(1), easingArg, progress);
        double finalZ = keyframe.easingType.apply(startValues.get(2), endValues.get(2), easingArg, progress);

//        double finalX = MathHelper.lerp(progress, startValues.get(0), endValues.get(0));
//        double finalY = MathHelper.lerp(progress, startValues.get(1), endValues.get(1));
//        double finalZ = MathHelper.lerp(progress, startValues.get(2), endValues.get(2));

        return new Vec3d(finalX, finalY, finalZ);
    }

    public Vec3d currentRotation(float tick) {
        RotationKeyframe keyframe = this.rotKeyAt(tick);
        RotationKeyframe prevKeyframe = this.prevRotKeyAt(tick);
        if (keyframe == null) return Vec3d.ZERO;

        float start = keyframe.start;
        float end = keyframe.end;
        float progress = 0.0F;
        if (start != end) progress = (tick - start) / (end - start);

        if (this.itemRotationKeyframes.size() == 1) progress = 1.0F;

        float animSeconds = tick * 0.05f;
        CircuitCoreClient.mocha.scope().set("query.anim_time", Value.of(animSeconds));

        List<Float> startValues = new ArrayList<>();
        if (prevKeyframe == null) startValues = new ArrayList<>(List.of(0.0F, 0.0F, 0.0F));
        else {
            for (List<Expression> expressions : prevKeyframe.rotation) {
                //? <26.4
                //startValues.add(CircuitCoreClient.mocha.eval(expressions));
                //? 26.4
                startValues.add(CircuitCoreClient.mocha.interpreter().eval(expressions));
            }
        }

        List<Float> endValues = new ArrayList<>();
        for (List<Expression> expressions : keyframe.rotation) {
            //? <26.4
            //endValues.add(CircuitCoreClient.mocha.eval(expressions));
            //? 26.4
            endValues.add(CircuitCoreClient.mocha.interpreter().eval(expressions));
        }

        if (startValues.size() < 3 || endValues.size() < 3) return Vec3d.ZERO;

        //? <26.4
        //float easingArg = keyframe.easingArgs != null && !keyframe.easingArgs.isEmpty() ? CircuitCoreClient.mocha.eval(keyframe.easingArgs.getFirst()) : 0;
        //? 26.4
        float easingArg = keyframe.easingArgs != null && !keyframe.easingArgs.isEmpty() ? CircuitCoreClient.mocha.interpreter().eval(keyframe.easingArgs.getFirst()) : 0;
        double finalX = keyframe.easingType.apply(startValues.get(0), endValues.get(0), easingArg, progress);
        double finalY = keyframe.easingType.apply(startValues.get(1), endValues.get(1), easingArg, progress);
        double finalZ = keyframe.easingType.apply(startValues.get(2), endValues.get(2), easingArg, progress);

//        double finalX = MathHelper.lerp(progress, startValues.get(0), endValues.get(0));
//        double finalY = MathHelper.lerp(progress, startValues.get(1), endValues.get(1));
//        double finalZ = MathHelper.lerp(progress, startValues.get(2), endValues.get(2));

        return new Vec3d(finalX, finalY, finalZ);
    }

    public Vec3d currentScale(float tick) {
        ScaleKeyframe keyframe = this.scaleKeyAt(tick);
        ScaleKeyframe prevKeyframe = this.prevScaleKeyAt(tick);
        if (keyframe == null) return new Vec3d(1, 1, 1);

        float start = keyframe.start;
        float end = keyframe.end;
        float progress = 0.0F;
        if (start != end) progress = (tick - start) / (end - start);

        if (this.itemScaleKeyframes.size() == 1) progress = 1.0F;

        float animSeconds = tick * 0.05f;
        CircuitCoreClient.mocha.scope().set("query.anim_time", Value.of(animSeconds));

        List<Float> startValues = new ArrayList<>();
        if (prevKeyframe == null) startValues = new ArrayList<>(List.of(0.0F, 0.0F, 0.0F));
        else {
            for (List<Expression> expressions : prevKeyframe.scale) {
                //? <26.4
                //startValues.add(CircuitCoreClient.mocha.eval(expressions));
                //? 26.4
                startValues.add(CircuitCoreClient.mocha.interpreter().eval(expressions));
            }
        }

        List<Float> endValues = new ArrayList<>();
        for (List<Expression> expressions : keyframe.scale) {
            //? <26.4
            //endValues.add(CircuitCoreClient.mocha.eval(expressions));
            //? 26.4
            endValues.add(CircuitCoreClient.mocha.interpreter().eval(expressions));
        }

        if (startValues.size() < 3 || endValues.size() < 3) return new Vec3d(1, 1, 1);

        //? <26.4
        //float easingArg = keyframe.easingArgs != null && !keyframe.easingArgs.isEmpty() ? CircuitCoreClient.mocha.eval(keyframe.easingArgs.getFirst()) : 0;
        //? 26.4
        float easingArg = keyframe.easingArgs != null && !keyframe.easingArgs.isEmpty() ? CircuitCoreClient.mocha.interpreter().eval(keyframe.easingArgs.getFirst()) : 0;
        double finalX = keyframe.easingType.apply(startValues.get(0), endValues.get(0), easingArg, progress);
        double finalY = keyframe.easingType.apply(startValues.get(1), endValues.get(1), easingArg, progress);
        double finalZ = keyframe.easingType.apply(startValues.get(2), endValues.get(2), easingArg, progress);

//        double finalX = MathHelper.lerp(progress, startValues.get(0), endValues.get(0));
//        double finalY = MathHelper.lerp(progress, startValues.get(1), endValues.get(1));
//        double finalZ = MathHelper.lerp(progress, startValues.get(2), endValues.get(2));

        return new Vec3d(finalX, finalY, finalZ);
    }

    public boolean hasItemKeyframes() {
        return !itemPositionKeyframes.isEmpty() || !itemRotationKeyframes.isEmpty() || !itemScaleKeyframes.isEmpty();
    }

    @Nullable
    public PositionKeyframe armPosKeyAt(float tick) {
        for (PositionKeyframe keyframe : armPositionKeyframes) {
            if (keyframe.start <= tick && keyframe.end >= tick) return keyframe;
        }
        return null;
    }

    @Nullable
    public RotationKeyframe armRotKeyAt(float tick) {
        for (RotationKeyframe keyframe : armRotationKeyframes) {
            if (keyframe.start <= tick && keyframe.end >= tick) return keyframe;
        }
        return null;
    }

    @Nullable
    public ScaleKeyframe armScaleKeyAt(float tick) {
        for (ScaleKeyframe keyframe : armScaleKeyframes) {
            if (keyframe.start <= tick && keyframe.end >= tick) return keyframe;
        }
        return null;
    }

    @Nullable
    public PositionKeyframe prevArmPosKeyAt(float tick) {
        PositionKeyframe last = null;
        for (PositionKeyframe keyframe : armPositionKeyframes) {
            if (keyframe.start <= tick && keyframe.end >= tick) return last;
            else last = keyframe;
        }
        return last;
    }

    @Nullable
    public RotationKeyframe prevArmRotKeyAt(float tick) {
        RotationKeyframe last = null;
        for (RotationKeyframe keyframe : armRotationKeyframes) {
            if (keyframe.start <= tick && keyframe.end >= tick) return last;
            else last = keyframe;
        }
        return last;
    }

    @Nullable
    public ScaleKeyframe prevArmScaleKeyAt(float tick) {
        ScaleKeyframe last = null;
        for (ScaleKeyframe keyframe : armScaleKeyframes) {
            if (keyframe.start <= tick && keyframe.end >= tick) return last;
            else last = keyframe;
        }
        return last;
    }

    public Vec3d currentArmPosition(float tick) {
        PositionKeyframe keyframe = this.armPosKeyAt(tick);
        PositionKeyframe prevKeyframe = this.prevArmPosKeyAt(tick);
        if (keyframe == null) return Vec3d.ZERO;

        float start = keyframe.start;
        float end = keyframe.end;
        float progress = 0.0F;
        if (start != end) progress = (tick - start) / (end - start);

        if (this.armPositionKeyframes.size() == 1) progress = 1.0F;

        float animSeconds = tick * 0.05f;
        CircuitCoreClient.mocha.scope().set("query.anim_time", Value.of(animSeconds));

        List<Float> startValues = new ArrayList<>();
        if (prevKeyframe == null) startValues = new ArrayList<>(List.of(0.0F, 0.0F, 0.0F));
        else {
            for (List<Expression> expressions : prevKeyframe.position) {
                //? <26.4
                //startValues.add(CircuitCoreClient.mocha.eval(expressions));
                //? 26.4
                startValues.add(CircuitCoreClient.mocha.interpreter().eval(expressions));
            }
        }

        List<Float> endValues = new ArrayList<>();
        for (List<Expression> expressions : keyframe.position) {
            //? <26.4
            //endValues.add(CircuitCoreClient.mocha.eval(expressions));
            //? 26.4
            endValues.add(CircuitCoreClient.mocha.interpreter().eval(expressions));
        }

        if (startValues.size() < 3 || endValues.size() < 3) return Vec3d.ZERO;

        //? <26.4
        //float easingArg = keyframe.easingArgs != null && !keyframe.easingArgs.isEmpty() ? CircuitCoreClient.mocha.eval(keyframe.easingArgs.getFirst()) : 0;
        //? 26.4
        float easingArg = keyframe.easingArgs != null && !keyframe.easingArgs.isEmpty() ? CircuitCoreClient.mocha.interpreter().eval(keyframe.easingArgs.getFirst()) : 0;
        double finalX = keyframe.easingType.apply(startValues.get(0), endValues.get(0), easingArg, progress);
        double finalY = keyframe.easingType.apply(startValues.get(1), endValues.get(1), easingArg, progress);
        double finalZ = keyframe.easingType.apply(startValues.get(2), endValues.get(2), easingArg, progress);

//        double finalX = MathHelper.lerp(progress, startValues.get(0), endValues.get(0));
//        double finalY = MathHelper.lerp(progress, startValues.get(1), endValues.get(1));
//        double finalZ = MathHelper.lerp(progress, startValues.get(2), endValues.get(2));

        return new Vec3d(finalX, finalY, finalZ);
    }

    public Vec3d currentArmRotation(float tick) {
        RotationKeyframe keyframe = this.armRotKeyAt(tick);
        RotationKeyframe prevKeyframe = this.prevArmRotKeyAt(tick);
        if (keyframe == null) return Vec3d.ZERO;

        float start = keyframe.start;
        float end = keyframe.end;
        float progress = 0.0F;
        if (start != end) progress = (tick - start) / (end - start);

        if (this.armRotationKeyframes.size() == 1) progress = 1.0F;

        float animSeconds = tick * 0.05f;
        CircuitCoreClient.mocha.scope().set("query.anim_time", Value.of(animSeconds));

        List<Float> startValues = new ArrayList<>();
        if (prevKeyframe == null) startValues = new ArrayList<>(List.of(0.0F, 0.0F, 0.0F));
        else {
            for (List<Expression> expressions : prevKeyframe.rotation) {
                //? <26.4
                //startValues.add(CircuitCoreClient.mocha.eval(expressions));
                //? 26.4
                startValues.add(CircuitCoreClient.mocha.interpreter().eval(expressions));
            }
        }

        List<Float> endValues = new ArrayList<>();
        for (List<Expression> expressions : keyframe.rotation) {
            //? <26.4
            //endValues.add(CircuitCoreClient.mocha.eval(expressions));
            //? 26.4
            endValues.add(CircuitCoreClient.mocha.interpreter().eval(expressions));
        }

        if (startValues.size() < 3 || endValues.size() < 3) return Vec3d.ZERO;

        //? <26.4
        //float easingArg = keyframe.easingArgs != null && !keyframe.easingArgs.isEmpty() ? CircuitCoreClient.mocha.eval(keyframe.easingArgs.getFirst()) : 0;
        //? 26.4
        float easingArg = keyframe.easingArgs != null && !keyframe.easingArgs.isEmpty() ? CircuitCoreClient.mocha.interpreter().eval(keyframe.easingArgs.getFirst()) : 0;
        double finalX = keyframe.easingType.apply(startValues.get(0), endValues.get(0), easingArg, progress);
        double finalY = keyframe.easingType.apply(startValues.get(1), endValues.get(1), easingArg, progress);
        double finalZ = keyframe.easingType.apply(startValues.get(2), endValues.get(2), easingArg, progress);

//        double finalX = MathHelper.lerp(progress, startValues.get(0), endValues.get(0));
//        double finalY = MathHelper.lerp(progress, startValues.get(1), endValues.get(1));
//        double finalZ = MathHelper.lerp(progress, startValues.get(2), endValues.get(2));

        return new Vec3d(finalX, finalY, finalZ);
    }

    public Vec3d currentArmScale(float tick) {
        ScaleKeyframe keyframe = this.armScaleKeyAt(tick);
        ScaleKeyframe prevKeyframe = this.prevArmScaleKeyAt(tick);
        if (keyframe == null) return new Vec3d(1, 1, 1);

        float start = keyframe.start;
        float end = keyframe.end;
        float progress = 0.0F;
        if (start != end) progress = (tick - start) / (end - start);

        if (this.armScaleKeyframes.size() == 1) progress = 1.0F;

        float animSeconds = tick * 0.05f;
        CircuitCoreClient.mocha.scope().set("query.anim_time", Value.of(animSeconds));

        List<Float> startValues = new ArrayList<>();
        if (prevKeyframe == null) startValues = new ArrayList<>(List.of(0.0F, 0.0F, 0.0F));
        else {
            for (List<Expression> expressions : prevKeyframe.scale) {
                //? <26.4
                //startValues.add(CircuitCoreClient.mocha.eval(expressions));
                //? 26.4
                startValues.add(CircuitCoreClient.mocha.interpreter().eval(expressions));
            }
        }

        List<Float> endValues = new ArrayList<>();
        for (List<Expression> expressions : keyframe.scale) {
            //? <26.4
            //endValues.add(CircuitCoreClient.mocha.eval(expressions));
            //? 26.4
            endValues.add(CircuitCoreClient.mocha.interpreter().eval(expressions));
        }

        if (startValues.size() < 3 || endValues.size() < 3) return new Vec3d(1, 1, 1);

        //? <26.4
        //float easingArg = keyframe.easingArgs != null && !keyframe.easingArgs.isEmpty() ? CircuitCoreClient.mocha.eval(keyframe.easingArgs.getFirst()) : 0;
        //? 26.4
        float easingArg = keyframe.easingArgs != null && !keyframe.easingArgs.isEmpty() ? CircuitCoreClient.mocha.interpreter().eval(keyframe.easingArgs.getFirst()) : 0;
        double finalX = keyframe.easingType.apply(startValues.get(0), endValues.get(0), easingArg, progress);
        double finalY = keyframe.easingType.apply(startValues.get(1), endValues.get(1), easingArg, progress);
        double finalZ = keyframe.easingType.apply(startValues.get(2), endValues.get(2), easingArg, progress);

//        double finalX = MathHelper.lerp(progress, startValues.get(0), endValues.get(0));
//        double finalY = MathHelper.lerp(progress, startValues.get(1), endValues.get(1));
//        double finalZ = MathHelper.lerp(progress, startValues.get(2), endValues.get(2));

        return new Vec3d(finalX, finalY, finalZ);
    }

    public boolean hasArmKeyframes() {
        return !armPositionKeyframes.isEmpty() || !armRotationKeyframes.isEmpty() || !armScaleKeyframes.isEmpty();
    }

    @Nullable
    public PositionKeyframe otherArmPosKeyAt(float tick) {
        for (PositionKeyframe keyframe : otherArmPositionKeyframes) {
            if (keyframe.start <= tick && keyframe.end >= tick) return keyframe;
        }
        return null;
    }

    @Nullable
    public RotationKeyframe otherArmRotKeyAt(float tick) {
        for (RotationKeyframe keyframe : otherArmRotationKeyframes) {
            if (keyframe.start <= tick && keyframe.end >= tick) return keyframe;
        }
        return null;
    }

    @Nullable
    public ScaleKeyframe otherArmScaleKeyAt(float tick) {
        for (ScaleKeyframe keyframe : otherArmScaleKeyframes) {
            if (keyframe.start <= tick && keyframe.end >= tick) return keyframe;
        }
        return null;
    }

    @Nullable
    public PositionKeyframe prevOtherArmPosKeyAt(float tick) {
        PositionKeyframe last = null;
        for (PositionKeyframe keyframe : otherArmPositionKeyframes) {
            if (keyframe.start <= tick && keyframe.end >= tick) return last;
            else last = keyframe;
        }
        return last;
    }

    @Nullable
    public RotationKeyframe prevOtherArmRotKeyAt(float tick) {
        RotationKeyframe last = null;
        for (RotationKeyframe keyframe : otherArmRotationKeyframes) {
            if (keyframe.start <= tick && keyframe.end >= tick) return last;
            else last = keyframe;
        }
        return last;
    }

    @Nullable
    public ScaleKeyframe prevOtherArmScaleKeyAt(float tick) {
        ScaleKeyframe last = null;
        for (ScaleKeyframe keyframe : otherArmScaleKeyframes) {
            if (keyframe.start <= tick && keyframe.end >= tick) return last;
            else last = keyframe;
        }
        return last;
    }

    public Vec3d currentOtherArmPosition(float tick) {
        PositionKeyframe keyframe = this.otherArmPosKeyAt(tick);
        PositionKeyframe prevKeyframe = this.prevOtherArmPosKeyAt(tick);
        if (keyframe == null) return Vec3d.ZERO;

        float start = keyframe.start;
        float end = keyframe.end;
        float progress = 0.0F;
        if (start != end) progress = (tick - start) / (end - start);

        if (this.otherArmPositionKeyframes.size() == 1) progress = 1.0F;

        float animSeconds = tick * 0.05f;
        CircuitCoreClient.mocha.scope().set("query.anim_time", Value.of(animSeconds));

        List<Float> startValues = new ArrayList<>();
        if (prevKeyframe == null) startValues = new ArrayList<>(List.of(0.0F, 0.0F, 0.0F));
        else {
            for (List<Expression> expressions : prevKeyframe.position) {
                //? <26.4
                //startValues.add(CircuitCoreClient.mocha.eval(expressions));
                //? 26.4
                startValues.add(CircuitCoreClient.mocha.interpreter().eval(expressions));
            }
        }

        List<Float> endValues = new ArrayList<>();
        for (List<Expression> expressions : keyframe.position) {
            //? <26.4
            //endValues.add(CircuitCoreClient.mocha.eval(expressions));
            //? 26.4
            endValues.add(CircuitCoreClient.mocha.interpreter().eval(expressions));
        }

        if (startValues.size() < 3 || endValues.size() < 3) return Vec3d.ZERO;

        //? <26.4
        //float easingArg = keyframe.easingArgs != null && !keyframe.easingArgs.isEmpty() ? CircuitCoreClient.mocha.eval(keyframe.easingArgs.getFirst()) : 0;
        //? 26.4
        float easingArg = keyframe.easingArgs != null && !keyframe.easingArgs.isEmpty() ? CircuitCoreClient.mocha.interpreter().eval(keyframe.easingArgs.getFirst()) : 0;
        double finalX = keyframe.easingType.apply(startValues.get(0), endValues.get(0), easingArg, progress);
        double finalY = keyframe.easingType.apply(startValues.get(1), endValues.get(1), easingArg, progress);
        double finalZ = keyframe.easingType.apply(startValues.get(2), endValues.get(2), easingArg, progress);

//        double finalX = MathHelper.lerp(progress, startValues.get(0), endValues.get(0));
//        double finalY = MathHelper.lerp(progress, startValues.get(1), endValues.get(1));
//        double finalZ = MathHelper.lerp(progress, startValues.get(2), endValues.get(2));

        return new Vec3d(finalX, finalY, finalZ);
    }

    public Vec3d currentOtherArmRotation(float tick) {
        RotationKeyframe keyframe = this.otherArmRotKeyAt(tick);
        RotationKeyframe prevKeyframe = this.prevOtherArmRotKeyAt(tick);
        if (keyframe == null) return Vec3d.ZERO;

        float start = keyframe.start;
        float end = keyframe.end;
        float progress = 0.0F;
        if (start != end) progress = (tick - start) / (end - start);

        if (this.otherArmRotationKeyframes.size() == 1) progress = 1.0F;

        float animSeconds = tick * 0.05f;
        CircuitCoreClient.mocha.scope().set("query.anim_time", Value.of(animSeconds));

        List<Float> startValues = new ArrayList<>();
        if (prevKeyframe == null) startValues = new ArrayList<>(List.of(0.0F, 0.0F, 0.0F));
        else {
            for (List<Expression> expressions : prevKeyframe.rotation) {
                //? <26.4
                //startValues.add(CircuitCoreClient.mocha.eval(expressions));
                //? 26.4
                startValues.add(CircuitCoreClient.mocha.interpreter().eval(expressions));
            }
        }

        List<Float> endValues = new ArrayList<>();
        for (List<Expression> expressions : keyframe.rotation) {
            //? <26.4
            //endValues.add(CircuitCoreClient.mocha.eval(expressions));
            //? 26.4
            endValues.add(CircuitCoreClient.mocha.interpreter().eval(expressions));
        }

        if (startValues.size() < 3 || endValues.size() < 3) return Vec3d.ZERO;

        //? <26.4
        //float easingArg = keyframe.easingArgs != null && !keyframe.easingArgs.isEmpty() ? CircuitCoreClient.mocha.eval(keyframe.easingArgs.getFirst()) : 0;
        //? 26.4
        float easingArg = keyframe.easingArgs != null && !keyframe.easingArgs.isEmpty() ? CircuitCoreClient.mocha.interpreter().eval(keyframe.easingArgs.getFirst()) : 0;
        double finalX = keyframe.easingType.apply(startValues.get(0), endValues.get(0), easingArg, progress);
        double finalY = keyframe.easingType.apply(startValues.get(1), endValues.get(1), easingArg, progress);
        double finalZ = keyframe.easingType.apply(startValues.get(2), endValues.get(2), easingArg, progress);

//        double finalX = MathHelper.lerp(progress, startValues.get(0), endValues.get(0));
//        double finalY = MathHelper.lerp(progress, startValues.get(1), endValues.get(1));
//        double finalZ = MathHelper.lerp(progress, startValues.get(2), endValues.get(2));

        return new Vec3d(finalX, finalY, finalZ);
    }

    public Vec3d currentOtherArmScale(float tick) {
        ScaleKeyframe keyframe = this.otherArmScaleKeyAt(tick);
        ScaleKeyframe prevKeyframe = this.prevOtherArmScaleKeyAt(tick);
        if (keyframe == null) return new Vec3d(1, 1, 1);

        float start = keyframe.start;
        float end = keyframe.end;
        float progress = 0.0F;
        if (start != end) progress = (tick - start) / (end - start);

        if (this.otherArmScaleKeyframes.size() == 1) progress = 1.0F;

        float animSeconds = tick * 0.05f;
        CircuitCoreClient.mocha.scope().set("query.anim_time", Value.of(animSeconds));

        List<Float> startValues = new ArrayList<>();
        if (prevKeyframe == null) startValues = new ArrayList<>(List.of(0.0F, 0.0F, 0.0F));
        else {
            for (List<Expression> expressions : prevKeyframe.scale) {
                //? <26.4
                //startValues.add(CircuitCoreClient.mocha.eval(expressions));
                //? 26.4
                startValues.add(CircuitCoreClient.mocha.interpreter().eval(expressions));
            }
        }

        List<Float> endValues = new ArrayList<>();
        for (List<Expression> expressions : keyframe.scale) {
            //? <26.4
            //endValues.add(CircuitCoreClient.mocha.eval(expressions));
            //? 26.4
            endValues.add(CircuitCoreClient.mocha.interpreter().eval(expressions));
        }

        if (startValues.size() < 3 || endValues.size() < 3) return new Vec3d(1, 1, 1);
        
        //? <26.4
        //float easingArg = keyframe.easingArgs != null && !keyframe.easingArgs.isEmpty() ? CircuitCoreClient.mocha.eval(keyframe.easingArgs.getFirst()) : 0;
        //? 26.4
        float easingArg = keyframe.easingArgs != null && !keyframe.easingArgs.isEmpty() ? CircuitCoreClient.mocha.interpreter().eval(keyframe.easingArgs.getFirst()) : 0;
        double finalX = keyframe.easingType.apply(startValues.get(0), endValues.get(0), easingArg, progress);
        double finalY = keyframe.easingType.apply(startValues.get(1), endValues.get(1), easingArg, progress);
        double finalZ = keyframe.easingType.apply(startValues.get(2), endValues.get(2), easingArg, progress);

//        double finalX = MathHelper.lerp(progress, startValues.get(0), endValues.get(0));
//        double finalY = MathHelper.lerp(progress, startValues.get(1), endValues.get(1));
//        double finalZ = MathHelper.lerp(progress, startValues.get(2), endValues.get(2));

        return new Vec3d(finalX, finalY, finalZ);
    }

    public boolean hasOtherArmKeyframes() {
        return !otherArmPositionKeyframes.isEmpty() || !otherArmRotationKeyframes.isEmpty() || !otherArmScaleKeyframes.isEmpty();
    }
}
