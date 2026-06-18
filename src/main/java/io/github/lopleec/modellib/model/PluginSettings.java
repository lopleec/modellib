package io.github.lopleec.modellib.model;

import io.github.lopleec.modellib.util.ConfigUtils;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Objects;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.plugin.java.JavaPlugin;
import org.joml.Vector3f;

public record PluginSettings(
        String namespace,
        int packFormat,
        String packDescription,
        Path exportDirectory,
        Material defaultMaterial,
        ItemDisplay.ItemDisplayTransform defaultItemDisplayTransform,
        Display.Billboard defaultBillboard,
        Vector3f defaultTranslation,
        Vector3f defaultScale,
        Vector3f defaultRotation,
        float defaultViewRange,
        float defaultDisplayWidth,
        float defaultDisplayHeight,
        float defaultShadowRadius,
        float defaultShadowStrength,
        boolean defaultPersistent,
        boolean defaultGravity,
        boolean defaultHandAnimationOnSwap
) {

    public PluginSettings {
        defaultTranslation = new Vector3f(defaultTranslation);
        defaultScale = new Vector3f(defaultScale);
        defaultRotation = new Vector3f(defaultRotation);
    }

    public static PluginSettings load(JavaPlugin plugin) {
        FileConfiguration config = plugin.getConfig();

        String rawNamespace = config.getString("namespace");
        if (rawNamespace == null || rawNamespace.isBlank()) {
            rawNamespace = "modellib";
        }

        String namespace = rawNamespace.trim().toLowerCase(Locale.ROOT);

        if (!namespace.matches("[a-z0-9._-]+")) {
            namespace = "modellib";
        }

        String exportDirectoryName = config.getString("pack.output-directory", "exports");
        if (exportDirectoryName == null || exportDirectoryName.isBlank()) {
            exportDirectoryName = "exports";
        }

        String sanitizedExportDirectory = exportDirectoryName.replace('\\', '/').trim();
        if (sanitizedExportDirectory.startsWith("/") || sanitizedExportDirectory.contains("..")) {
            sanitizedExportDirectory = "exports";
        }

        Path exportDirectory = plugin.getDataFolder().toPath().resolve(sanitizedExportDirectory).normalize();

        Material material = Material.matchMaterial(config.getString("defaults.material", "PAPER"));
        if (material == null || !material.isItem()) {
            material = Material.PAPER;
        }

        return new PluginSettings(
                namespace,
                config.getInt("pack.format", 46),
                Objects.requireNonNullElse(config.getString("pack.description"), "ModelLib generated resource pack"),
                exportDirectory,
                material,
                ConfigUtils.enumValue(
                        ItemDisplay.ItemDisplayTransform.class,
                        config.getString("defaults.item-display-transform"),
                        ItemDisplay.ItemDisplayTransform.FIXED
                ),
                ConfigUtils.enumValue(
                        Display.Billboard.class,
                        config.getString("defaults.billboard"),
                        Display.Billboard.FIXED
                ),
                ConfigUtils.vector3f(config, "defaults.translation", new Vector3f(0.0f, 0.0f, 0.0f)),
                ConfigUtils.vector3f(config, "defaults.scale", new Vector3f(1.0f, 1.0f, 1.0f)),
                ConfigUtils.vector3f(config, "defaults.rotation", new Vector3f(0.0f, 0.0f, 0.0f)),
                (float) config.getDouble("defaults.view-range", 32.0),
                (float) config.getDouble("defaults.display-width", 1.0),
                (float) config.getDouble("defaults.display-height", 1.0),
                (float) config.getDouble("defaults.shadow-radius", 0.0),
                (float) config.getDouble("defaults.shadow-strength", 0.0),
                config.getBoolean("defaults.persistent", true),
                config.getBoolean("defaults.gravity", false),
                config.getBoolean("defaults.hand-animation-on-swap", false)
        );
    }
}
