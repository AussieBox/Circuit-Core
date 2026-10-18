package org.aussiebox.circuit_core.client;

import net.fabricmc.fabric.impl.resource.FabricResourceReloader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceFinder;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import org.aussiebox.circuit_core.CircuitCore;
import org.jspecify.annotations.NonNull;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class SecretSillyDetector implements FabricResourceReloader {
    public static final SecretSillyDetector INSTANCE = new SecretSillyDetector();

    @Override
    public @NonNull Identifier fabric$getId() {
        return CircuitCore.id("tf2");
    }

    @Override
    public CompletableFuture<Void> reload(Store store, Executor prepareExecutor, Synchronizer reloadSynchronizer, Executor applyExecutor) {
        return CompletableFuture.supplyAsync(() -> {
            ResourceManager manager = store.getResourceManager();

            ResourceFinder finder = new ResourceFinder("textures", "important_file.png");
            boolean pass = false;
            for (Resource resource : finder.findResources(manager).values()) {
                if (resource.getKnownPackInfo().isPresent()) {
                    if (Objects.equals(resource.getKnownPackInfo().get().id(), CircuitCore.MOD_ID)) pass = true;
                }
            }

            return pass;
        }).thenCompose(reloadSynchronizer::whenPrepared).thenAccept(pass -> {
            if (!pass) {
                MinecraftClient.getInstance().scheduleStop();
                throw new IllegalStateException("https://www.reddit.com/r/tf2/comments/il8yyq/this_is_inside_the_tf2_game_files_as_coconutjpg/");
            }
        });
    }
}
