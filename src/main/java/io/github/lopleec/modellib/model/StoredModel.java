package io.github.lopleec.modellib.model;

import io.github.lopleec.modellib.api.ModelDescriptor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.joml.Vector3f;

import java.nio.file.Path;

public record StoredModel(
        String id,
        String displayName,
        Material material,
        String itemModelPath,
        String modelPath,
        ItemDisplay.ItemDisplayTransform itemDisplayTransform,
        Display.Billboard billboard,
        Vector3f translation,
        Vector3f scale,
        Vector3f rotation,
        float viewRange,
        float displayWidth,
        float displayHeight,
        float shadowRadius,
        float shadowStrength,
        boolean persistent,
        boolean gravity,
        boolean handAnimationOnSwap,
        Path directory,
        Path modelFile
) {

    public StoredModel {
        translation = new Vector3f(translation);
        scale = new Vector3f(scale);
        rotation = new Vector3f(rotation);
    }

    public NamespacedKey itemModelKey(String namespace) {
        return new NamespacedKey(namespace, this.itemModelPath);
    }

    public ModelDescriptor descriptor(String namespace) {
        return new ModelDescriptor(
                this.id,
                this.displayName,
                this.material,
                itemModelKey(namespace),
                this.modelPath,
                this.itemDisplayTransform,
                this.billboard,
                this.translation,
                this.scale,
                this.rotation,
                this.viewRange,
                this.displayWidth,
                this.displayHeight,
                this.shadowRadius,
                this.shadowStrength,
                this.persistent,
                this.gravity,
                this.handAnimationOnSwap
        );
    }
}
