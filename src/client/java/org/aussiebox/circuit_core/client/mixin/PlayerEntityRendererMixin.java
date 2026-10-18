package org.aussiebox.circuit_core.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.aussiebox.circuit_core.client.fpanim.FirstPersonAnimation;
import org.aussiebox.circuit_core.client.fpanim.collector.FirstPersonAnimationCollector;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public class PlayerEntityRendererMixin {
    private static long DEBUG_LAST = 0;

    @Inject(method = "renderArm", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/ModelPart;resetTransform()V", shift = At.Shift.AFTER))
    private void circuitCore$animateArm(MatrixStack matrices, OrderedRenderCommandQueue queue, int light, Identifier skinTexture, ModelPart arm, boolean sleeveVisible, CallbackInfo ci, @Local(ordinal = 0) PlayerEntityModel model) {
        if (!(MinecraftClient.getInstance().player instanceof AbstractClientPlayerEntity abstractPlayer)) return;
        FirstPersonAnimation animation = FirstPersonAnimationCollector.ANIMATIONS.getOrDefault(abstractPlayer.circuitCore$getAnimation(), null);
        if (animation == null) return;

        ModelPart otherArm = abstractPlayer.getMainArm() == Arm.LEFT ? model.rightArm : model.leftArm;
        float t = abstractPlayer.circuitCore$getAnimTicks();

        Vec3d position, rotation, scale;
        if (arm == otherArm) {
            position = animation.currentOtherArmPosition(t);
            rotation = animation.currentOtherArmRotation(t);
            scale = animation.currentOtherArmScale(t);
        } else {
            position = animation.currentArmPosition(t);
            rotation = animation.currentArmRotation(t);
            scale = animation.currentArmScale(t);
        }

        // Animations are authored for a right-handed player, so mirror them across X for left-handed players.
        if (abstractPlayer.getMainArm() == Arm.LEFT) {
            position = new Vec3d(-position.x, position.y, position.z);
            rotation = new Vec3d(rotation.x, -rotation.y, -rotation.z);
        }

        // The bone's pivot (the shoulder), in blocks. resetTransform() has just restored it.
        float px = (arm == model.leftArm ? 6.5F : -6.5F) / 16F;
        float py = 6.0F / 16F;

        // Blockbench animates the "Arm" bone inside the tilted "Arm (EDIT CHILD GROUP)" wrapper, so keyframes happen
        // in the wrapper's space. Build them there, move them to camera space, then into arm-local space.
        // The vanilla pose depends on which side the arm is on, not on which hand is the main one.
        Quaternionf wrapperRot = arm == model.leftArm
                ? new Quaternionf().rotationZYX((float) Math.toRadians(-64.01), (float) Math.toRadians(40.58), (float) Math.toRadians(-95.42))
                : new Quaternionf().rotationZYX((float) Math.toRadians(64.01), (float) Math.toRadians(-40.58), (float) Math.toRadians(-95.42));
        // renderHand() seeds the stack with the camera rotation, so remove it to get the arm's orientation relative to the view.
        Quaternionf stackRot = new Quaternionf(MinecraftClient.getInstance().gameRenderer.getCamera().getRotation()).conjugate()
                .mul(matrices.peek().getPositionMatrix().getNormalizedRotation(new Quaternionf()));

// 1. Position: Blockbench applies bone positions as (-x, y, z) in the parent (wrapper) space.
        Vector3f offset = new Vector3f(
                (float) (-position.x / 16.0),
                (float) (position.y / 16.0),
                (float) (position.z / 16.0)
        );
        wrapperRot.transform(offset);
        new Quaternionf(stackRot).conjugate().transform(offset);
        matrices.translate(offset.x, offset.y, offset.z);

// 2. Rotate and scale about the arm's middle (Blockbench's Euler order is ZYX)
        matrices.translate(px, py, 0.0F);
        Quaternionf boneRot = new Quaternionf().rotationZYX(
                (float) Math.toRadians(rotation.z),
                (float) Math.toRadians(-rotation.y),
                (float) Math.toRadians(-rotation.x));
        Quaternionf cameraRot = new Quaternionf(wrapperRot).mul(boneRot).mul(new Quaternionf(wrapperRot).conjugate());
        matrices.multiply(new Quaternionf(stackRot).conjugate().mul(cameraRot).mul(stackRot));
        matrices.scale((float) scale.x, (float) scale.y, (float) scale.z);
        matrices.translate(-px, -py, 0.0F);
    }

    @Inject(method = "renderArm", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;submitModelPart(Lnet/minecraft/client/model/ModelPart;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/RenderLayer;IILnet/minecraft/client/texture/Sprite;)V", shift = At.Shift.BEFORE))
    private void circuitCore$realignArm(MatrixStack matrices, OrderedRenderCommandQueue queue, int light, Identifier skinTexture, ModelPart arm, boolean sleeveVisible, CallbackInfo ci, @Local(ordinal = 0) PlayerEntityModel model) {
//        if (arm == model.leftArm) matrices.translate(-7.0F / 16F, -6.0F / 16F, 0.0F / 16F);
//        else matrices.translate(7.0F / 16F, -6.0F / 16F, 0.0F / 16F);
    }

    @ModifyReturnValue(method = "getArmPose(Lnet/minecraft/entity/PlayerLikeEntity;Lnet/minecraft/util/Arm;)Lnet/minecraft/client/render/entity/model/BipedEntityModel$ArmPose;", at = @At("RETURN"))
    private static BipedEntityModel.ArmPose circuitCore$forceArmsToRender(BipedEntityModel.ArmPose original) {
        if (!(MinecraftClient.getInstance().player instanceof AbstractClientPlayerEntity abstractPlayer)) return original;
        FirstPersonAnimation animation = FirstPersonAnimationCollector.ANIMATIONS.getOrDefault(abstractPlayer.circuitCore$getAnimation(), null);
        if (animation == null) return original;
        else return BipedEntityModel.ArmPose.EMPTY;
    }

    @ModifyReturnValue(method = "getArmPose(Lnet/minecraft/entity/PlayerLikeEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/util/Hand;)Lnet/minecraft/client/render/entity/model/BipedEntityModel$ArmPose;", at = @At("RETURN"))
    private static BipedEntityModel.ArmPose circuitCore$forceArmsToRenderButForLikeAnotherMethod(BipedEntityModel.ArmPose original) {
        if (!(MinecraftClient.getInstance().player instanceof AbstractClientPlayerEntity abstractPlayer)) return original;
        FirstPersonAnimation animation = FirstPersonAnimationCollector.ANIMATIONS.getOrDefault(abstractPlayer.circuitCore$getAnimation(), null);
        if (animation == null) return original;
        else return BipedEntityModel.ArmPose.EMPTY;
    }
}
