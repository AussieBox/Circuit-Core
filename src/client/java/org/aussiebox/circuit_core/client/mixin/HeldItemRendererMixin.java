package org.aussiebox.circuit_core.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.render.model.json.Transformation;
//? 26.4 {
/*import net.minecraft.client.render.state.ArmsRenderState;
import net.minecraft.client.render.state.OverlayRenderState;
*///? }
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import org.aussiebox.circuit_core.client.fpanim.FirstPersonAnimation;
import org.aussiebox.circuit_core.client.fpanim.ItemModelExporter;
import org.aussiebox.circuit_core.client.fpanim.collector.FirstPersonAnimationCollector;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {
    //? <26.4
    @Shadow protected abstract void renderArmHoldingItem(MatrixStack par1, OrderedRenderCommandQueue par2, int par3, float par4, float par5, Arm par6);
    //? 26.4
    //@Shadow protected abstract void renderArmHoldingItem(final MatrixStack matrices, final OrderedRenderCommandQueue queue, final int light, final float equipProgress, final float swingProgress, final Hand hand, final Arm arm, final OverlayRenderState overlayRenderState);

    //? <26.4
    @Shadow @Final private ItemModelManager itemModelManager;

    //? <26.4 {
    //@Inject(method = "renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V", at = @At("HEAD"), cancellable = true)
    private void circuitCore$animateItem(LivingEntity entity, ItemStack stack, ItemDisplayContext renderMode, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int light, CallbackInfo ci) {
    //? }
    //? 26.4 {
    /*@Inject(method = "renderFirstPersonItem", at = @At("HEAD"), cancellable = true)
    private void circuitCore$animateItem(OverlayRenderState overlayRenderState, ArmsRenderState armsRenderState, float tickProgress, float pitch, Hand hand, float swingProgress, ItemStack stack, float equipProgress, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int light, CallbackInfo ci) {
    *///? }

        if (stack.isEmpty() || !(MinecraftClient.getInstance().player instanceof AbstractClientPlayerEntity player)) return;
        //? 26.4 {
        /*Arm arm = hand == Hand.MAIN_HAND
                ? overlayRenderState.player.mainArm
                : overlayRenderState.player.mainArm.getOpposite();

        ItemDisplayContext renderMode = arm == Arm.RIGHT
                ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
                : ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
        *///? }
        //? <26.4
        if (renderMode != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND && renderMode != ItemDisplayContext.FIRST_PERSON_LEFT_HAND) return;
        boolean leftHanded = renderMode == ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
//        if (leftHanded != (player.getMainArm() == Arm.LEFT)) return;

        FirstPersonAnimation animation = FirstPersonAnimationCollector.ANIMATIONS.getOrDefault(player.circuitCore$getAnimation(), null);
        if (animation == null || !animation.hasItemKeyframes()) return;

        float t = player.circuitCore$getAnimTicks();
        Vec3d position = animation.currentPosition(t);
        Vec3d rotation = animation.currentRotation(t);
        Vec3d scale = animation.currentScale(t);

        matrices.push();

        // renderHand() seeds the stack with the camera rotation, so remove it to get the arm's orientation relative to the view.
        Quaternionf stackRot = new Quaternionf(MinecraftClient.getInstance().gameRenderer.getCamera().getRotation()).conjugate()
                .mul(matrices.peek().getPositionMatrix().getNormalizedRotation(new Quaternionf()));
        Quaternionf stackRotInv = new Quaternionf(stackRot).conjugate();

        // Blockbench applies bone positions as (-x, y, z) in the parent (camera) space.
        // Mirror X for the left hand so the animation offset is reflected across the view.
        Vector3f offset = new Vector3f(
                (float) ((leftHanded ? position.x : -position.x) / 16.0),
                (float) (position.y / 16.0),
                (float) (position.z / 16.0)
        );
        stackRotInv.transform(offset);
        matrices.translate(offset.x, offset.y, offset.z);

        ItemRenderState itemRenderState = new ItemRenderState();
        //? <26.4
        this.itemModelManager.clearAndUpdate(itemRenderState, stack, renderMode, player.getEntityWorld(), player, player.getId() + renderMode.ordinal());
        //? 26.4
        //MinecraftClient.getInstance().getItemModelManager().clearAndUpdate(itemRenderState, stack, renderMode, player.getEntityWorld(), player, player.getId() + renderMode.ordinal());
        Transformation display = ItemModelExporter.getDisplay(itemRenderState);
        Quaternionf displayRot = ItemModelExporter.getDisplayRotation(display, leftHanded);
        Vector3f pivot = ItemModelExporter.getDisplayTranslation(display, leftHanded);

        // Animations are authored against the right-hand Blockbench rig. For the left hand, mirror the right hand's
        // rotation delta across the view's vertical plane (x -> -x), then apply it on top of the left-hand rest pose.
        Quaternionf restRot = new Quaternionf(displayRot);
        if (leftHanded) {
            ItemRenderState rightHandState = new ItemRenderState();
            //? <26.4
            this.itemModelManager.clearAndUpdate(rightHandState, stack, ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, player.getEntityWorld(), player, player.getId() + ItemDisplayContext.FIRST_PERSON_RIGHT_HAND.ordinal());
            //? 26.4
            //MinecraftClient.getInstance().getItemModelManager().clearAndUpdate(rightHandState, stack, ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, player.getEntityWorld(), player, player.getId() + ItemDisplayContext.FIRST_PERSON_RIGHT_HAND.ordinal());
            restRot = ItemModelExporter.getDisplayRotation(ItemModelExporter.getDisplay(rightHandState), false);
        }
        Vector3f rest = ItemModelExporter.toBlockbenchRotation(restRot);
        // Blockbench adds keyframe rotations to the bone's Euler angles as (-x, -y, +z), around the item's centre.
        Quaternionf deltaRot = new Quaternionf().rotationZYX(
                (float) Math.toRadians(rest.z + rotation.z),
                (float) Math.toRadians(rest.y - rotation.y),
                (float) Math.toRadians(rest.x - rotation.x)).mul(restRot.conjugate());
        if (leftHanded) deltaRot.set(deltaRot.x, -deltaRot.y, -deltaRot.z, deltaRot.w);

        matrices.translate(pivot.x, pivot.y, pivot.z);
        matrices.multiply(new Quaternionf(stackRotInv).mul(deltaRot).mul(stackRot));
        matrices.multiply(displayRot);
        matrices.scale(display.scale().x() * (float) scale.x, display.scale().y() * (float) scale.y, display.scale().z() * (float) scale.z);

        ci.cancel();
        for (ItemRenderState.LayerRenderState layer : ItemModelExporter.getLayers(itemRenderState)) layer.setTransform(Transformation.IDENTITY);
        itemRenderState.render(matrices, orderedRenderCommandQueue, light, OverlayTexture.DEFAULT_UV, 0);

        matrices.pop();
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    //? <26.4
    private void circuitCore$renderArmIfNecessary(AbstractClientPlayerEntity player, float tickProgress, float pitch, Hand hand, float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int light, CallbackInfo ci) {
    //? 26.4
    //private void circuitCore$renderArmIfNecessary(OverlayRenderState overlayRenderState, ArmsRenderState armsRenderState, float tickProgress, float pitch, Hand hand, float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int light, CallbackInfo ci) {
        //? 26.4 {
        /*AbstractClientPlayerEntity player = MinecraftClient.getInstance().player;
        if (player == null) return;
        *///?}

        FirstPersonAnimation animation = FirstPersonAnimationCollector.ANIMATIONS.getOrDefault(player.circuitCore$getAnimation(), null);
        if (animation == null || !animation.hasArmKeyframes()) return;

        boolean bl = hand == Hand.MAIN_HAND;
        Arm arm = bl ? player.getMainArm() : player.getMainArm().getOpposite();

        if (!item.isEmpty()) {
            matrices.push();
            //? <26.4
            renderArmHoldingItem(matrices, orderedRenderCommandQueue, light, equipProgress, swingProgress, arm);
            //? 26.4
            //renderArmHoldingItem(matrices, orderedRenderCommandQueue, light, equipProgress, swingProgress, hand, arm, overlayRenderState);
            matrices.pop();
        }

        if (arm == player.getMainArm().getOpposite()) {
            matrices.push();
            //? <26.4
            renderArmHoldingItem(matrices, orderedRenderCommandQueue, light, equipProgress, swingProgress, arm);
            //? 26.4
            //renderArmHoldingItem(matrices, orderedRenderCommandQueue, light, equipProgress, swingProgress, hand, arm, overlayRenderState);
            matrices.pop();
        }
    }
}
