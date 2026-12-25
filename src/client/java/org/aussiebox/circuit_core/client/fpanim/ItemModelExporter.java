package org.aussiebox.circuit_core.client.fpanim;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
//? <26.4
//import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
//? 26.4
import it.unimi.dsi.fastutil.ints.IntList;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.json.Transformation;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.Vector2f;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.resource.Resource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.aussiebox.circuit_core.client.mixin.ItemRenderStateAccessor;
import org.aussiebox.circuit_core.client.mixin.LayerRenderStateAccessor;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class ItemModelExporter {
    public static final String FORMAT = "circuit_core_item";
    public static final int VERSION = 1;

    private ItemModelExporter() {
    }

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(
                ClientCommands.literal("circuitcore").then(ClientCommands.literal("export_item").executes(context -> {
                    MinecraftClient client = context.getSource().getClient();
                    ItemStack stack = client.player == null ? ItemStack.EMPTY : client.player.getMainHandStack();
                    if (stack.isEmpty()) {
                        context.getSource().sendError(Text.literal("Hold an item in your main hand to export it."));
                        return 0;
                    }
                    try {
                        Path path = export(client, stack);
                        context.getSource().sendFeedback(Text.literal("Exported item model to " + path.toAbsolutePath()));
                        return 1;
                    } catch (IOException | RuntimeException e) {
                        context.getSource().sendError(Text.literal("Failed to export item model: " + e.getMessage()));
                        return 0;
                    }
                }))));
    }

    public static ItemRenderState.LayerRenderState[] getLayers(ItemRenderState state) {
        ItemRenderStateAccessor accessor = (ItemRenderStateAccessor) state;
        ItemRenderState.LayerRenderState[] layers = accessor.circuitCore$getLayers();
        int count = Math.min(accessor.circuitCore$getLayerCount(), layers.length);
        ItemRenderState.LayerRenderState[] result = new ItemRenderState.LayerRenderState[count];
        System.arraycopy(layers, 0, result, 0, count);
        return result;
    }

    public static Transformation getDisplay(ItemRenderState state) {
        for (ItemRenderState.LayerRenderState layer : getLayers(state)) {
            Transformation transform = ((LayerRenderStateAccessor) layer).circuitCore$getTransform();
            if (transform != null && transform != Transformation.IDENTITY) return transform;
        }
        return Transformation.IDENTITY;
    }

    public static Quaternionf getDisplayRotation(Transformation transform, boolean leftHanded) {
        float side = leftHanded ? -1.0F : 1.0F;
        return new Quaternionf().rotationXYZ(
                (float) Math.toRadians(transform.rotation().x()),
                (float) Math.toRadians(side * transform.rotation().y()),
                (float) Math.toRadians(side * transform.rotation().z()));
    }

    public static Vector3f getDisplayTranslation(Transformation transform, boolean leftHanded) {
        return new Vector3f((leftHanded ? -1.0F : 1.0F) * transform.translation().x(), transform.translation().y(), transform.translation().z());
    }

    public static Vector3f toBlockbenchRotation(Quaternionf rotation) {
        Vector3f euler = rotation.getEulerAnglesZYX(new Vector3f());
        return new Vector3f((float) Math.toDegrees(euler.x), (float) Math.toDegrees(euler.y), (float) Math.toDegrees(euler.z));
    }

    public static Path export(MinecraftClient client, ItemStack stack) throws IOException {
        Identifier itemId = Registries.ITEM.getId(stack.getItem());

        ItemRenderState right = new ItemRenderState();
        client.getItemModelManager().clearAndUpdate(right, stack, ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, client.world, client.player, 0);
        ItemRenderState left = new ItemRenderState();
        client.getItemModelManager().clearAndUpdate(left, stack, ItemDisplayContext.FIRST_PERSON_LEFT_HAND, client.world, client.player, 0);

        JsonObject root = new JsonObject();
        root.addProperty("format", FORMAT);
        root.addProperty("version", VERSION);
        root.addProperty("item", itemId.toString());

        JsonObject display = new JsonObject();
        display.add("firstperson_righthand", writeDisplay(getDisplay(right), false));
        display.add("firstperson_lefthand", writeDisplay(getDisplay(left), true));
        root.add("display", display);

        Map<Identifier, Integer> textureIndices = new LinkedHashMap<>();
        JsonArray textures = new JsonArray();
        JsonArray faces = new JsonArray();
        boolean special = false;

        for (ItemRenderState.LayerRenderState layer : getLayers(right)) {
            //? <26.4 {
            /*List<BakedQuad> quads = layer.getQuads();
            if (quads.isEmpty()) special = true;
            *///? }
            //? 26.4 {
            List<BakedQuad> quads = ((LayerRenderStateAccessor) layer).circuitCore$getQuads().all();
            if (quads.isEmpty()) special = true;
            //? }
            //? <26.4
            //int[] tints = ((LayerRenderStateAccessor) layer).circuitCore$getTints();
            //? 26.4
            int[] tints = ((LayerRenderStateAccessor) layer).circuitCore$getTints().toIntArray();
            for (BakedQuad quad : new ArrayList<>(quads)) {
                //? <26.4
                //Sprite sprite = quad.sprite();
                //? 26.4
                Sprite sprite = quad.materialInfo().sprite();
                Identifier spriteId = sprite.getContents().getId();
                Integer textureIndex = textureIndices.get(spriteId);
                if (textureIndex == null) {
                    textureIndex = textures.size();
                    textureIndices.put(spriteId, textureIndex);
                    textures.add(writeTexture(client, sprite));
                }
                faces.add(writeFace(quad, sprite, textureIndex, tints));
            }
        }

        root.addProperty("has_special_model", special && faces.isEmpty());
        root.add("textures", textures);
        root.add("faces", faces);

        Path directory = client.runDirectory.toPath().resolve("circuit_core").resolve("exports");
        Files.createDirectories(directory);
        Path path = directory.resolve(itemId.getNamespace() + "_" + itemId.getPath().replace('/', '_') + ".ccitem.json");
        Files.writeString(path, new GsonBuilder().setPrettyPrinting().create().toJson(root), StandardCharsets.UTF_8);
        return path;
    }

    private static JsonObject writeDisplay(Transformation transform, boolean leftHanded) {
        JsonObject object = new JsonObject();
        object.add("rotation", array(transform.rotation().x(), transform.rotation().y(), transform.rotation().z()));
        object.add("translation", array(transform.translation().x() * 16.0F, transform.translation().y() * 16.0F, transform.translation().z() * 16.0F));
        object.add("scale", array(transform.scale().x(), transform.scale().y(), transform.scale().z()));
        Vector3f applied = getDisplayTranslation(transform, leftHanded).mul(16.0F);
        object.add("applied_translation", array(applied.x, applied.y, applied.z));
        Vector3f euler = toBlockbenchRotation(getDisplayRotation(transform, leftHanded));
        object.add("blockbench_rotation", array(euler.x, euler.y, euler.z));
        return object;
    }

    private static JsonObject writeTexture(MinecraftClient client, Sprite sprite) throws IOException {
        Identifier spriteId = sprite.getContents().getId();
        JsonObject object = new JsonObject();
        object.addProperty("name", spriteId.toString());
        object.addProperty("atlas", sprite.getAtlasId().toString());
        object.addProperty("width", sprite.getContents().getWidth());
        object.addProperty("height", sprite.getContents().getHeight());
        Identifier file = Identifier.of(spriteId.getNamespace(), "textures/" + spriteId.getPath() + ".png");
        Optional<Resource> resource = client.getResourceManager().getResource(file);
        if (resource.isPresent()) {
            try (InputStream stream = resource.get().getInputStream()) {
                object.addProperty("source", "data:image/png;base64," + Base64.getEncoder().encodeToString(stream.readAllBytes()));
            }
        }
        Optional<Resource> meta = client.getResourceManager().getResource(Identifier.of(spriteId.getNamespace(), "textures/" + spriteId.getPath() + ".png.mcmeta"));
        if (meta.isPresent()) {
            try (InputStream stream = meta.get().getInputStream()) {
                object.addProperty("mcmeta", new String(stream.readAllBytes(), StandardCharsets.UTF_8));
            }
        }
        return object;
    }

    private static JsonObject writeFace(BakedQuad quad, Sprite sprite, int textureIndex, int[] tints) {
        JsonObject object = new JsonObject();
        object.addProperty("texture", textureIndex);
        object.addProperty("direction", quad.face() == null ? "none" : quad.face().asString());
        //? <26.4
        //object.addProperty("shade", quad.shade());
        //? 26.4
        object.addProperty("shade", true);
        //? <26.4
        //int tint = quad.tintIndex() >= 0 && quad.tintIndex() < tints.length ? tints[quad.tintIndex()] : -1;
        //? 26.4
        int tint = quad.materialInfo().tintIndex() >= 0 && quad.materialInfo().tintIndex() < tints.length ? tints[quad.materialInfo().tintIndex()] : -1;
        object.addProperty("tint", tint == -1 ? null : String.format("#%06x", tint & 0xFFFFFF));

        float width = sprite.getContents().getWidth();
        float height = sprite.getContents().getHeight();
        float uSpan = sprite.getMaxU() - sprite.getMinU();
        float vSpan = sprite.getMaxV() - sprite.getMinV();

        JsonArray vertices = new JsonArray();
        JsonArray uvs = new JsonArray();
        for (int i = 0; i < BakedQuad.NUM_VERTICES; i++) {
            Vector3fc position = quad.getPosition(i);
            vertices.add(array(position.x() * 16.0F, position.y() * 16.0F, position.z() * 16.0F));
            long packed = quad.getTexcoords(i);
            float u = uSpan == 0.0F ? 0.0F : (Vector2f.getX(packed) - sprite.getMinU()) / uSpan * width;
            float v = vSpan == 0.0F ? 0.0F : (Vector2f.getY(packed) - sprite.getMinV()) / vSpan * height;
            uvs.add(array(u, v));
        }
        object.add("vertices", vertices);
        object.add("uv", uvs);
        return object;
    }

    private static JsonArray array(float... values) {
        JsonArray array = new JsonArray();
        for (float value : values) array.add(Math.round(value * 10000.0F) / 10000.0F);
        return array;
    }
}
