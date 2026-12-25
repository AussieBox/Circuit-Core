package org.aussiebox.circuit_core.client.mixin;

//? 26.4
//import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.client.render.item.ItemRenderState;
//? 26.4
//import net.minecraft.client.render.model.ClassifiedQuadList;
import net.minecraft.client.render.model.json.Transformation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ItemRenderState.LayerRenderState.class)
public interface LayerRenderStateAccessor {
    @Accessor("transform")
    Transformation circuitCore$getTransform();

    @Accessor("tints")
    //? <26.4
    int[] circuitCore$getTints();
    //? 26.4
    //IntList circuitCore$getTints();

    //? 26.4 {
    /*@Accessor("quads")
    ClassifiedQuadList circuitCore$getQuads();
    *///? }
}
