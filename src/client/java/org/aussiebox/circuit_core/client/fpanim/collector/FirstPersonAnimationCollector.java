package org.aussiebox.circuit_core.client.fpanim.collector;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.zigythebird.playeranimcore.easing.EasingType;
import com.zigythebird.playeranimcore.util.JsonUtil;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.fabricmc.fabric.impl.resource.FabricResourceReloader;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import org.aussiebox.circuit_core.CircuitCore;
import org.aussiebox.circuit_core.client.CircuitCoreClient;
import org.aussiebox.circuit_core.client.fpanim.FirstPersonAnimation;
import org.aussiebox.circuit_core.client.fpanim.keyframe.PositionKeyframe;
import org.aussiebox.circuit_core.client.fpanim.keyframe.RotationKeyframe;
import org.aussiebox.circuit_core.client.fpanim.keyframe.ScaleKeyframe;
import org.jspecify.annotations.NonNull;
import org.redlance.mocha.parser.MolangParser;
//? <26.4 {
/*import team.unnamed.mocha.parser.ast.Expression;
import team.unnamed.mocha.parser.ast.FloatExpression;
*///? }
//? 26.4 {
import org.redlance.mocha.parser.ast.Expression;
import org.redlance.mocha.parser.ast.FloatExpression;
//? }

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class FirstPersonAnimationCollector implements FabricResourceReloader {
    public static FirstPersonAnimationCollector INSTANCE = new FirstPersonAnimationCollector();
    public static final Object2ObjectOpenHashMap<Identifier, FirstPersonAnimation> ANIMATIONS = new Object2ObjectOpenHashMap<>();

    @Override
    public @NonNull Identifier fabric$getId() {
        return CircuitCore.id("first_person_animation_collector");
    }

    @Override
    public CompletableFuture<Void> reload(Store store, Executor prepareExecutor, Synchronizer reloadSynchronizer, Executor applyExecutor) {
        return CompletableFuture.supplyAsync(() -> {
            ResourceManager manager = store.getResourceManager();
            Object2ObjectOpenHashMap<Identifier, FirstPersonAnimation> animationMap = new Object2ObjectOpenHashMap<>();

            for (Map.Entry<Identifier, Resource> entry : manager.findResources("first_person_animations", path -> path.getPath().endsWith(".animation.json")).entrySet()) {
                try {
                    JsonObject jsonObject = JsonParser.parseReader(new InputStreamReader(entry.getValue().getInputStream(), StandardCharsets.UTF_8)).getAsJsonObject();

                    if (!jsonObject.has("animations") || !jsonObject.get("animations").isJsonObject()) throw new NullPointerException("Animations object not found");
                    JsonObject animations = jsonObject.get("animations").getAsJsonObject();

                    for (Map.Entry<String, JsonElement> animationEntry : animations.entrySet()) {
                        if (!animationEntry.getValue().isJsonObject()) continue;
                        JsonObject animation = animationEntry.getValue().getAsJsonObject();

                        Identifier id = Identifier.of(entry.getKey().getNamespace(), animationEntry.getKey());
                        float length = animation.get("animation_length").getAsFloat();

                        List<PositionKeyframe> itemPositionKeyframes = new ArrayList<>();
                        List<RotationKeyframe> itemRotationKeyframes = new ArrayList<>();
                        List<ScaleKeyframe> itemScaleKeyframes = new ArrayList<>();

                        List<PositionKeyframe> armPositionKeyframes = new ArrayList<>();
                        List<RotationKeyframe> armRotationKeyframes = new ArrayList<>();
                        List<ScaleKeyframe> armScaleKeyframes = new ArrayList<>();

                        List<PositionKeyframe> otherArmPositionKeyframes = new ArrayList<>();
                        List<RotationKeyframe> otherArmRotationKeyframes = new ArrayList<>();
                        List<ScaleKeyframe> otherArmScaleKeyframes = new ArrayList<>();

                        if (!animation.has("bones") || !animation.get("bones").isJsonObject()) continue;
                        JsonObject bones = animation.get("bones").getAsJsonObject();
                        for (Map.Entry<String, JsonElement> boneEntry : bones.entrySet()) {
                            if (!boneEntry.getValue().isJsonObject()) continue;
                            JsonObject bone = boneEntry.getValue().getAsJsonObject();
                            
                            /// - [ POSITION ] -

                            if (bone.has("position") && (bone.get("position").isJsonObject() || bone.get("position").isJsonArray())) {
                                if (bone.get("position").isJsonArray()) {
                                    JsonArray values = bone.get("position").getAsJsonArray();

                                    //? <26.4 {
                                            /*//? <26.4 {
                                            /^List<Expression> x = CircuitCoreClient.mocha.parse(String.valueOf(values.get(0).getAsString()));
                                            List<Expression> y = CircuitCoreClient.mocha.parse(String.valueOf(values.get(1).getAsString()));
                                            List<Expression> z = CircuitCoreClient.mocha.parse(String.valueOf(values.get(2).getAsString()));
                                            ^///? }
                                            //? 26.4 {
                                            List<Expression> x, y, z;
                                            try (
                                                    MolangParser px = MolangParser.parser(String.valueOf(values.get(0).getAsString()));
                                                    MolangParser py = MolangParser.parser(String.valueOf(values.get(1).getAsString()));
                                                    MolangParser pz = MolangParser.parser(String.valueOf(values.get(2).getAsString()))
                                            ) {
                                                x = px.parseAll();
                                                y = py.parseAll();
                                                z = pz.parseAll();
                                            }
                                            //? }
                                            *///? }
                                            //? 26.4 {
                                            List<Expression> x, y, z;
                                            try (
                                                    MolangParser px = MolangParser.parser(String.valueOf(values.get(0).getAsString()));
                                                    MolangParser py = MolangParser.parser(String.valueOf(values.get(1).getAsString()));
                                                    MolangParser pz = MolangParser.parser(String.valueOf(values.get(2).getAsString()))
                                            ) {
                                                x = px.parseAll();
                                                y = py.parseAll();
                                                z = pz.parseAll();
                                            }
                                            //? }

                                    List<List<Expression>> position = new ArrayList<>(List.of(x, y, z));

                                    if (Objects.equals(boneEntry.getKey(), "Arm")) {
                                        armPositionKeyframes.addLast(new PositionKeyframe(0, length, position, EasingType.LINEAR, null));
                                    } else if (Objects.equals(boneEntry.getKey(), "Other Arm")) {
                                        otherArmPositionKeyframes.addLast(new PositionKeyframe(0, length, position, EasingType.LINEAR, null));
                                    } else itemPositionKeyframes.addLast(new PositionKeyframe(0, length, position, EasingType.LINEAR, null));
                                } else {
                                    JsonObject positions = bone.get("position").getAsJsonObject();
                                    Map.Entry<String, JsonElement> prevEntry = null;

                                    for (Map.Entry<String, JsonElement> positionEntry : positions.entrySet()) {
                                        float start = 0;
                                        float end = Float.parseFloat(positionEntry.getKey());
                                        if (!positionEntry.getValue().isJsonArray()) {
                                            if (!positionEntry.getValue().isJsonObject()) continue;
                                            JsonObject frameData = positionEntry.getValue().getAsJsonObject();

                                            JsonArray values = frameData.get("vector").getAsJsonArray();
                                            EasingType easing = frameData.has("easing") ? EasingType.fromString(frameData.get("easing").getAsString()) : EasingType.LINEAR;
                                            List<List<Expression>> easingArgs = frameData.has("easingArgs") ?
                                                    JsonUtil.jsonArrayToList(JsonUtil.getAsJsonArray(frameData, "easingArgs"), ele -> Collections.singletonList(FloatExpression.of(ele.getAsFloat()))) :
                                                    new ArrayList<>();

                                            //? <26.4 {
                                            /*//? <26.4 {
                                            /^List<Expression> x = CircuitCoreClient.mocha.parse(String.valueOf(values.get(0).getAsString()));
                                            List<Expression> y = CircuitCoreClient.mocha.parse(String.valueOf(values.get(1).getAsString()));
                                            List<Expression> z = CircuitCoreClient.mocha.parse(String.valueOf(values.get(2).getAsString()));
                                            ^///? }
                                            //? 26.4 {
                                            List<Expression> x, y, z;
                                            try (
                                                    MolangParser px = MolangParser.parser(String.valueOf(values.get(0).getAsString()));
                                                    MolangParser py = MolangParser.parser(String.valueOf(values.get(1).getAsString()));
                                                    MolangParser pz = MolangParser.parser(String.valueOf(values.get(2).getAsString()))
                                            ) {
                                                x = px.parseAll();
                                                y = py.parseAll();
                                                z = pz.parseAll();
                                            }
                                            //? }
                                            *///? }
                                            //? 26.4 {
                                            List<Expression> x, y, z;
                                            try (
                                                    MolangParser px = MolangParser.parser(String.valueOf(values.get(0).getAsString()));
                                                    MolangParser py = MolangParser.parser(String.valueOf(values.get(1).getAsString()));
                                                    MolangParser pz = MolangParser.parser(String.valueOf(values.get(2).getAsString()))
                                            ) {
                                                x = px.parseAll();
                                                y = py.parseAll();
                                                z = pz.parseAll();
                                            }
                                            //? }

                                            List<List<Expression>> position = new ArrayList<>(List.of(x, y, z));

                                            if (prevEntry != null) start = Float.parseFloat(prevEntry.getKey());
                                            if (Objects.equals(boneEntry.getKey(), "Arm")) {
                                                armPositionKeyframes.addLast(new PositionKeyframe(start, end, position, easing, easingArgs));
                                            } else if (Objects.equals(boneEntry.getKey(), "Other Arm")) {
                                                otherArmPositionKeyframes.addLast(new PositionKeyframe(start, end, position, easing, easingArgs));
                                            } else itemPositionKeyframes.addLast(new PositionKeyframe(start, end, position, easing, easingArgs));

                                            prevEntry = positionEntry;
                                            continue;
                                        }
                                        JsonArray values = positionEntry.getValue().getAsJsonArray();
                                        
                                        //? <26.4 {
                                        /*List<Expression> x = CircuitCoreClient.mocha.parse(String.valueOf(values.get(0).getAsString()));
                                        List<Expression> y = CircuitCoreClient.mocha.parse(String.valueOf(values.get(1).getAsString()));
                                        List<Expression> z = CircuitCoreClient.mocha.parse(String.valueOf(values.get(2).getAsString()));
                                        *///? }
                                        //? 26.4 {
                                        List<Expression> x, y, z;
                                        try (
                                                MolangParser px = MolangParser.parser(String.valueOf(values.get(0).getAsString()));
                                                MolangParser py = MolangParser.parser(String.valueOf(values.get(1).getAsString()));
                                                MolangParser pz = MolangParser.parser(String.valueOf(values.get(2).getAsString()))
                                        ) {
                                            x = px.parseAll();
                                            y = py.parseAll();
                                            z = pz.parseAll();
                                        }
                                        //? }

                                        List<List<Expression>> position = new ArrayList<>(List.of(x, y, z));

                                        if (prevEntry != null) start = Float.parseFloat(prevEntry.getKey());
                                        if (Objects.equals(boneEntry.getKey(), "Arm")) {
                                            armPositionKeyframes.addLast(new PositionKeyframe(start, end, position, EasingType.LINEAR, null));
                                        } else if (Objects.equals(boneEntry.getKey(), "Other Arm")) {
                                            otherArmPositionKeyframes.addLast(new PositionKeyframe(start, end, position, EasingType.LINEAR, null));
                                        } else itemPositionKeyframes.addLast(new PositionKeyframe(start, end, position, EasingType.LINEAR, null));

                                        prevEntry = positionEntry;
                                    }
                                }
                            }

                            /// -[ ROTATION ] -

                            if (bone.has("rotation") && (bone.get("rotation").isJsonObject() || bone.get("rotation").isJsonArray())) {
                                if (bone.get("rotation").isJsonArray()) {
                                    JsonArray values = bone.get("rotation").getAsJsonArray();

                                    //? <26.4 {
                                            /*//? <26.4 {
                                            /^List<Expression> x = CircuitCoreClient.mocha.parse(String.valueOf(values.get(0).getAsString()));
                                            List<Expression> y = CircuitCoreClient.mocha.parse(String.valueOf(values.get(1).getAsString()));
                                            List<Expression> z = CircuitCoreClient.mocha.parse(String.valueOf(values.get(2).getAsString()));
                                            ^///? }
                                            //? 26.4 {
                                            List<Expression> x, y, z;
                                            try (
                                                    MolangParser px = MolangParser.parser(String.valueOf(values.get(0).getAsString()));
                                                    MolangParser py = MolangParser.parser(String.valueOf(values.get(1).getAsString()));
                                                    MolangParser pz = MolangParser.parser(String.valueOf(values.get(2).getAsString()))
                                            ) {
                                                x = px.parseAll();
                                                y = py.parseAll();
                                                z = pz.parseAll();
                                            }
                                            //? }
                                            *///? }
                                            //? 26.4 {
                                            List<Expression> x, y, z;
                                            try (
                                                    MolangParser px = MolangParser.parser(String.valueOf(values.get(0).getAsString()));
                                                    MolangParser py = MolangParser.parser(String.valueOf(values.get(1).getAsString()));
                                                    MolangParser pz = MolangParser.parser(String.valueOf(values.get(2).getAsString()))
                                            ) {
                                                x = px.parseAll();
                                                y = py.parseAll();
                                                z = pz.parseAll();
                                            }
                                            //? }

                                    List<List<Expression>> rotation = new ArrayList<>(List.of(x, y, z));

                                    if (Objects.equals(boneEntry.getKey(), "Arm")) {
                                        armRotationKeyframes.addLast(new RotationKeyframe(0, length, rotation, EasingType.LINEAR, null));
                                    } else if (Objects.equals(boneEntry.getKey(), "Other Arm")) {
                                        otherArmRotationKeyframes.addLast(new RotationKeyframe(0, length, rotation, EasingType.LINEAR, null));
                                    } else itemRotationKeyframes.addLast(new RotationKeyframe(0, length, rotation, EasingType.LINEAR, null));
                                } else {
                                    JsonObject rotations = bone.get("rotation").getAsJsonObject();
                                    Map.Entry<String, JsonElement> prevEntry = null;

                                    for (Map.Entry<String, JsonElement> rotationEntry : rotations.entrySet()) {
                                        float start = 0;
                                        float end = Float.parseFloat(rotationEntry.getKey());
                                        if (!rotationEntry.getValue().isJsonArray()) {
                                            if (!rotationEntry.getValue().isJsonObject()) continue;
                                            JsonObject frameData = rotationEntry.getValue().getAsJsonObject();

                                            JsonArray values = frameData.get("vector").getAsJsonArray();
                                            EasingType easing = frameData.has("easing") ? EasingType.fromString(frameData.get("easing").getAsString()) : EasingType.LINEAR;
                                            List<List<Expression>> easingArgs = frameData.has("easingArgs") ?
                                                    JsonUtil.jsonArrayToList(JsonUtil.getAsJsonArray(frameData, "easingArgs"), ele -> Collections.singletonList(FloatExpression.of(ele.getAsFloat()))) :
                                                    new ArrayList<>();
                                            
                                            //? <26.4 {
                                            /*List<Expression> x = CircuitCoreClient.mocha.parse(String.valueOf(values.get(0).getAsString()));
                                            List<Expression> y = CircuitCoreClient.mocha.parse(String.valueOf(values.get(1).getAsString()));
                                            List<Expression> z = CircuitCoreClient.mocha.parse(String.valueOf(values.get(2).getAsString()));
                                            *///? }
                                            //? 26.4 {
                                            List<Expression> x, y, z;
                                            try (
                                                    MolangParser px = MolangParser.parser(String.valueOf(values.get(0).getAsString()));
                                                    MolangParser py = MolangParser.parser(String.valueOf(values.get(1).getAsString()));
                                                    MolangParser pz = MolangParser.parser(String.valueOf(values.get(2).getAsString()))
                                            ) {
                                                x = px.parseAll();
                                                y = py.parseAll();
                                                z = pz.parseAll();
                                            }
                                            //? }

                                            List<List<Expression>> rotation = new ArrayList<>(List.of(x, y, z));

                                            if (prevEntry != null) start = Float.parseFloat(prevEntry.getKey());
                                            if (Objects.equals(boneEntry.getKey(), "Arm")) {
                                                armRotationKeyframes.addLast(new RotationKeyframe(start, end, rotation, easing, easingArgs));
                                            } else if (Objects.equals(boneEntry.getKey(), "Other Arm")) {
                                                otherArmRotationKeyframes.addLast(new RotationKeyframe(start, end, rotation, easing, easingArgs));
                                            } else itemRotationKeyframes.addLast(new RotationKeyframe(start, end, rotation, easing, easingArgs));

                                            prevEntry = rotationEntry;
                                            continue;
                                        }
                                        JsonArray values = rotationEntry.getValue().getAsJsonArray();

                                        //? <26.4 {
                                        /*List<Expression> x = CircuitCoreClient.mocha.parse(String.valueOf(values.get(0).getAsString()));
                                        List<Expression> y = CircuitCoreClient.mocha.parse(String.valueOf(values.get(1).getAsString()));
                                        List<Expression> z = CircuitCoreClient.mocha.parse(String.valueOf(values.get(2).getAsString()));
                                        *///? }
                                        //? 26.4 {
                                        List<Expression> x, y, z;
                                        try (
                                                MolangParser px = MolangParser.parser(String.valueOf(values.get(0).getAsString()));
                                                MolangParser py = MolangParser.parser(String.valueOf(values.get(1).getAsString()));
                                                MolangParser pz = MolangParser.parser(String.valueOf(values.get(2).getAsString()))
                                        ) {
                                            x = px.parseAll();
                                            y = py.parseAll();
                                            z = pz.parseAll();
                                        }
                                        //? }

                                        List<List<Expression>> rotation = new ArrayList<>(List.of(x, y, z));

                                        if (prevEntry != null) start = Float.parseFloat(prevEntry.getKey());
                                        if (Objects.equals(boneEntry.getKey(), "Arm")) {
                                            armRotationKeyframes.addLast(new RotationKeyframe(start, end, rotation, EasingType.LINEAR, null));
                                        } else if (Objects.equals(boneEntry.getKey(), "Other Arm")) {
                                            otherArmRotationKeyframes.addLast(new RotationKeyframe(start, end, rotation, EasingType.LINEAR, null));
                                        } else itemRotationKeyframes.addLast(new RotationKeyframe(start, end, rotation, EasingType.LINEAR, null));

                                        prevEntry = rotationEntry;
                                    }
                                }
                            }

                            /// - [ SCALE ] -

                            if (bone.has("scale") && (bone.get("scale").isJsonObject() || bone.get("scale").isJsonArray())) {
                                if (bone.get("scale").isJsonArray()) {
                                    JsonArray values = bone.get("scale").getAsJsonArray();

                                    //? <26.4 {
                                            /*//? <26.4 {
                                            /^List<Expression> x = CircuitCoreClient.mocha.parse(String.valueOf(values.get(0).getAsString()));
                                            List<Expression> y = CircuitCoreClient.mocha.parse(String.valueOf(values.get(1).getAsString()));
                                            List<Expression> z = CircuitCoreClient.mocha.parse(String.valueOf(values.get(2).getAsString()));
                                            ^///? }
                                            //? 26.4 {
                                            List<Expression> x, y, z;
                                            try (
                                                    MolangParser px = MolangParser.parser(String.valueOf(values.get(0).getAsString()));
                                                    MolangParser py = MolangParser.parser(String.valueOf(values.get(1).getAsString()));
                                                    MolangParser pz = MolangParser.parser(String.valueOf(values.get(2).getAsString()))
                                            ) {
                                                x = px.parseAll();
                                                y = py.parseAll();
                                                z = pz.parseAll();
                                            }
                                            //? }
                                            *///? }
                                            //? 26.4 {
                                            List<Expression> x, y, z;
                                            try (
                                                    MolangParser px = MolangParser.parser(String.valueOf(values.get(0).getAsString()));
                                                    MolangParser py = MolangParser.parser(String.valueOf(values.get(1).getAsString()));
                                                    MolangParser pz = MolangParser.parser(String.valueOf(values.get(2).getAsString()))
                                            ) {
                                                x = px.parseAll();
                                                y = py.parseAll();
                                                z = pz.parseAll();
                                            }
                                            //? }

                                    List<List<Expression>> scale = new ArrayList<>(List.of(x, y, z));

                                    if (Objects.equals(boneEntry.getKey(), "Arm")) {
                                        armScaleKeyframes.addLast(new ScaleKeyframe(0, length, scale, EasingType.LINEAR, null));
                                    } else if (Objects.equals(boneEntry.getKey(), "Other Arm")) {
                                        otherArmScaleKeyframes.addLast(new ScaleKeyframe(0, length, scale, EasingType.LINEAR, null));
                                    } else itemScaleKeyframes.addLast(new ScaleKeyframe(0, length, scale, EasingType.LINEAR, null));
                                } else {
                                    JsonObject scales = bone.get("scale").getAsJsonObject();
                                    Map.Entry<String, JsonElement> prevEntry = null;

                                    for (Map.Entry<String, JsonElement> scaleEntry : scales.entrySet()) {
                                        float start = 0;
                                        float end = Float.parseFloat(scaleEntry.getKey());
                                        if (!scaleEntry.getValue().isJsonArray()) {
                                            if (!scaleEntry.getValue().isJsonObject()) continue;
                                            JsonObject frameData = scaleEntry.getValue().getAsJsonObject();

                                            JsonArray values = frameData.get("vector").getAsJsonArray();
                                            EasingType easing = frameData.has("easing") ? EasingType.fromString(frameData.get("easing").getAsString()) : EasingType.LINEAR;
                                            List<List<Expression>> easingArgs = frameData.has("easingArgs") ?
                                                    JsonUtil.jsonArrayToList(JsonUtil.getAsJsonArray(frameData, "easingArgs"), ele -> Collections.singletonList(FloatExpression.of(ele.getAsFloat()))) :
                                                    new ArrayList<>();

                                            //? <26.4 {
                                            /*List<Expression> x = CircuitCoreClient.mocha.parse(String.valueOf(values.get(0).getAsString()));
                                            List<Expression> y = CircuitCoreClient.mocha.parse(String.valueOf(values.get(1).getAsString()));
                                            List<Expression> z = CircuitCoreClient.mocha.parse(String.valueOf(values.get(2).getAsString()));
                                            *///? }
                                            //? 26.4 {
                                            List<Expression> x, y, z;
                                            try (
                                                    MolangParser px = MolangParser.parser(String.valueOf(values.get(0).getAsString()));
                                                    MolangParser py = MolangParser.parser(String.valueOf(values.get(1).getAsString()));
                                                    MolangParser pz = MolangParser.parser(String.valueOf(values.get(2).getAsString()))
                                            ) {
                                                x = px.parseAll();
                                                y = py.parseAll();
                                                z = pz.parseAll();
                                            }
                                            //? }

                                            List<List<Expression>> scale = new ArrayList<>(List.of(x, y, z));

                                            if (prevEntry != null) start = Float.parseFloat(prevEntry.getKey());
                                            if (Objects.equals(boneEntry.getKey(), "Arm")) {
                                                armScaleKeyframes.addLast(new ScaleKeyframe(start, end, scale, easing, easingArgs));
                                            } else if (Objects.equals(boneEntry.getKey(), "Other Arm")) {
                                                otherArmScaleKeyframes.addLast(new ScaleKeyframe(start, end, scale, easing, easingArgs));
                                            } else itemScaleKeyframes.addLast(new ScaleKeyframe(start, end, scale, easing, easingArgs));

                                            prevEntry = scaleEntry;
                                            continue;
                                        }
                                        JsonArray values = scaleEntry.getValue().getAsJsonArray();

                                        //? <26.4 {
                                        /*List<Expression> x = CircuitCoreClient.mocha.parse(String.valueOf(values.get(0).getAsString()));
                                        List<Expression> y = CircuitCoreClient.mocha.parse(String.valueOf(values.get(1).getAsString()));
                                        List<Expression> z = CircuitCoreClient.mocha.parse(String.valueOf(values.get(2).getAsString()));
                                        *///? }
                                        //? 26.4 {
                                        List<Expression> x, y, z;
                                        try (
                                                MolangParser px = MolangParser.parser(String.valueOf(values.get(0).getAsString()));
                                                MolangParser py = MolangParser.parser(String.valueOf(values.get(1).getAsString()));
                                                MolangParser pz = MolangParser.parser(String.valueOf(values.get(2).getAsString()))
                                        ) {
                                            x = px.parseAll();
                                            y = py.parseAll();
                                            z = pz.parseAll();
                                        }
                                        //? }

                                        List<List<Expression>> scale = new ArrayList<>(List.of(x, y, z));

                                        if (prevEntry != null) start = Float.parseFloat(prevEntry.getKey());
                                        if (Objects.equals(boneEntry.getKey(), "Arm")) {
                                            armScaleKeyframes.addLast(new ScaleKeyframe(start, end, scale, EasingType.LINEAR, null));
                                        } else if (Objects.equals(boneEntry.getKey(), "Other Arm")) {
                                            otherArmScaleKeyframes.addLast(new ScaleKeyframe(start, end, scale, EasingType.LINEAR, null));
                                        } else itemScaleKeyframes.addLast(new ScaleKeyframe(start, end, scale, EasingType.LINEAR, null));

                                        prevEntry = scaleEntry;
                                    }
                                }
                            }
                        }

                        animationMap.put(id, new FirstPersonAnimation(length,
                                itemPositionKeyframes, itemRotationKeyframes, itemScaleKeyframes,
                                armPositionKeyframes, armRotationKeyframes, armScaleKeyframes,
                                otherArmPositionKeyframes, otherArmRotationKeyframes, otherArmScaleKeyframes
                        ));
                    }
                } catch (Exception e) {
                    CircuitCore.LOGGER.error("Failed to parse first person animation file: {}", e.toString());
                }
            }

            return new CollectedData(animationMap);
        }).thenCompose(reloadSynchronizer::whenPrepared).thenAccept(collectedData -> ANIMATIONS.putAll(collectedData.animations));
    }

    private record CollectedData(Object2ObjectOpenHashMap<Identifier, FirstPersonAnimation> animations) {

    }
}
