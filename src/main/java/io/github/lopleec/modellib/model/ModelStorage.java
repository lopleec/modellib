package io.github.lopleec.modellib.model;

import io.github.lopleec.modellib.util.ConfigUtils;
import io.github.lopleec.modellib.util.FileUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Stream;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.plugin.java.JavaPlugin;
import org.joml.Vector3f;

public final class ModelStorage {

    private static final String MODEL_FILE_NAME = "model.json";
    private static final String MODEL_META_NAME = "model.yml";

    private final JavaPlugin plugin;
    private final Path modelsDirectory;

    public ModelStorage(JavaPlugin plugin) {
        this.plugin = plugin;
        this.modelsDirectory = plugin.getDataFolder().toPath().resolve("models");
    }

    public List<StoredModel> loadAll(PluginSettings settings) throws IOException {
        Files.createDirectories(this.modelsDirectory);

        List<StoredModel> models = new ArrayList<>();
        Set<String> loadedIds = new HashSet<>();
        try (Stream<Path> stream = Files.list(this.modelsDirectory)) {
            stream.filter(Files::isDirectory)
                    .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                    .forEach(path -> {
                        try {
                            String modelId = normalizeExistingModelId(path.getFileName().toString());
                            if (!loadedIds.add(modelId)) {
                                this.plugin.getLogger().warning("Skipping duplicate normalized model id '" + modelId + "' from " + path);
                                return;
                            }

                            models.add(loadModel(modelId, path, settings));
                        } catch (IOException exception) {
                            this.plugin.getLogger().warning("Failed to load model from " + path + ": " + exception.getMessage());
                        } catch (IllegalArgumentException exception) {
                            this.plugin.getLogger().warning("Skipping invalid model directory " + path + ": " + exception.getMessage());
                        }
                    });
        }

        return models;
    }

    public StoredModel importModel(String modelId, Path sourceDirectory, PluginSettings settings) throws IOException {
        String normalizedModelId = normalizeModelId(modelId);
        validateSourceDirectory(sourceDirectory);

        Path targetDirectory = this.modelsDirectory.resolve(normalizedModelId);
        Files.createDirectories(this.modelsDirectory);

        if (Files.exists(targetDirectory)) {
            FileUtils.deleteRecursively(targetDirectory);
        }

        Files.createDirectories(targetDirectory);
        FileUtils.copyDirectoryContents(sourceDirectory, targetDirectory);

        YamlConfiguration metadata = loadMetadata(targetDirectory.resolve(MODEL_META_NAME));
        boolean changed = applyDefaults(metadata, normalizedModelId, settings);
        if (changed) {
            metadata.save(targetDirectory.resolve(MODEL_META_NAME).toFile());
        }

        return loadModel(normalizedModelId, targetDirectory, settings);
    }

    private StoredModel loadModel(String modelId, Path directory, PluginSettings settings) throws IOException {
        Path modelFile = directory.resolve(MODEL_FILE_NAME);
        if (!Files.exists(modelFile)) {
            throw new IOException("Missing " + MODEL_FILE_NAME);
        }

        Path metadataFile = directory.resolve(MODEL_META_NAME);
        YamlConfiguration metadata = loadMetadata(metadataFile);
        boolean changed = applyDefaults(metadata, modelId, settings);
        if (changed) {
            metadata.save(metadataFile.toFile());
        }

        Material material = parseMaterial(metadata.getString("material"), settings.defaultMaterial());

        return new StoredModel(
                modelId,
                metadata.getString("display-name", modelId),
                material,
                validateRelativePath(metadata.getString("item-model"), modelId),
                validateRelativePath(metadata.getString("model-path"), "entity/" + modelId),
                ConfigUtils.enumValue(
                        ItemDisplay.ItemDisplayTransform.class,
                        metadata.getString("item-display-transform"),
                        settings.defaultItemDisplayTransform()
                ),
                ConfigUtils.enumValue(
                        Display.Billboard.class,
                        metadata.getString("billboard"),
                        settings.defaultBillboard()
                ),
                ConfigUtils.vector3f(metadata, "translation", settings.defaultTranslation()),
                ConfigUtils.vector3f(metadata, "scale", settings.defaultScale()),
                ConfigUtils.vector3f(metadata, "rotation", settings.defaultRotation()),
                (float) metadata.getDouble("view-range", settings.defaultViewRange()),
                (float) metadata.getDouble("display-width", settings.defaultDisplayWidth()),
                (float) metadata.getDouble("display-height", settings.defaultDisplayHeight()),
                (float) metadata.getDouble("shadow-radius", settings.defaultShadowRadius()),
                (float) metadata.getDouble("shadow-strength", settings.defaultShadowStrength()),
                metadata.getBoolean("persistent", settings.defaultPersistent()),
                metadata.getBoolean("gravity", settings.defaultGravity()),
                metadata.getBoolean("hand-animation-on-swap", settings.defaultHandAnimationOnSwap()),
                directory,
                modelFile
        );
    }

    private boolean applyDefaults(YamlConfiguration metadata, String modelId, PluginSettings settings) {
        boolean changed = false;

        changed |= setDefault(metadata, "display-name", modelId);
        changed |= setDefault(metadata, "material", settings.defaultMaterial().name());
        changed |= setDefault(metadata, "item-model", modelId);
        changed |= setDefault(metadata, "model-path", "entity/" + modelId);
        changed |= setDefault(metadata, "item-display-transform", settings.defaultItemDisplayTransform().name());
        changed |= setDefault(metadata, "billboard", settings.defaultBillboard().name());
        changed |= setDefault(metadata, "translation", List.of(
                settings.defaultTranslation().x,
                settings.defaultTranslation().y,
                settings.defaultTranslation().z
        ));
        changed |= setDefault(metadata, "scale", List.of(
                settings.defaultScale().x,
                settings.defaultScale().y,
                settings.defaultScale().z
        ));
        changed |= setDefault(metadata, "rotation", List.of(
                settings.defaultRotation().x,
                settings.defaultRotation().y,
                settings.defaultRotation().z
        ));
        changed |= setDefault(metadata, "view-range", settings.defaultViewRange());
        changed |= setDefault(metadata, "display-width", settings.defaultDisplayWidth());
        changed |= setDefault(metadata, "display-height", settings.defaultDisplayHeight());
        changed |= setDefault(metadata, "shadow-radius", settings.defaultShadowRadius());
        changed |= setDefault(metadata, "shadow-strength", settings.defaultShadowStrength());
        changed |= setDefault(metadata, "persistent", settings.defaultPersistent());
        changed |= setDefault(metadata, "gravity", settings.defaultGravity());
        changed |= setDefault(metadata, "hand-animation-on-swap", settings.defaultHandAnimationOnSwap());

        return changed;
    }

    private boolean setDefault(YamlConfiguration config, String path, Object value) {
        if (config.contains(path)) {
            return false;
        }

        config.set(path, value);
        return true;
    }

    private YamlConfiguration loadMetadata(Path metadataFile) {
        if (!Files.exists(metadataFile)) {
            return new YamlConfiguration();
        }

        return YamlConfiguration.loadConfiguration(metadataFile.toFile());
    }

    private void validateSourceDirectory(Path sourceDirectory) throws IOException {
        if (!Files.isDirectory(sourceDirectory)) {
            throw new IOException("Source directory does not exist: " + sourceDirectory);
        }

        if (!Files.exists(sourceDirectory.resolve(MODEL_FILE_NAME))) {
            throw new IOException("Source directory must contain " + MODEL_FILE_NAME);
        }
    }

    private Material parseMaterial(String rawValue, Material fallback) {
        if (rawValue == null || rawValue.isBlank()) {
            return fallback;
        }

        Material material = Material.matchMaterial(rawValue.trim().toUpperCase(Locale.ROOT));
        if (material == null || !material.isItem()) {
            return fallback;
        }

        return material;
    }

    private String validateRelativePath(String rawValue, String fallback) {
        if (rawValue == null || rawValue.isBlank()) {
            return fallback;
        }

        String normalized = rawValue.trim().replace('\\', '/');
        if (normalized.startsWith("/") || normalized.endsWith("/") || normalized.contains("..")) {
            return fallback;
        }

        if (!normalized.matches("[a-z0-9_./-]+")) {
            return fallback;
        }

        return normalized;
    }

    private String normalizeModelId(String rawValue) {
        String normalized = rawValue.trim().toLowerCase(Locale.ROOT);
        if (!normalized.matches("[a-z0-9_-]+")) {
            throw new IllegalArgumentException("Invalid model id: " + rawValue + ". Allowed: [a-z0-9_-]");
        }

        return normalized;
    }

    private String normalizeExistingModelId(String rawValue) {
        return normalizeModelId(rawValue);
    }
}
