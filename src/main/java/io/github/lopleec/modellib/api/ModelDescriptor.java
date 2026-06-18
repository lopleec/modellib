package io.github.lopleec.modellib.api;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.joml.Vector3f;

public record ModelDescriptor(
        String id,
        String displayName,
        Material material,
        NamespacedKey itemModelKey,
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
        boolean handAnimationOnSwap
) {
    public ModelDescriptor {
        translation = new Vector3f(translation);
        scale = new Vector3f(scale);
        rotation = new Vector3f(rotation);
    }
}
