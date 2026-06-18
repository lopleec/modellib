package io.github.lopleec.modellib.model;

import io.github.lopleec.modellib.ModelLibPlugin;
import io.github.lopleec.modellib.api.ModelDescriptor;
import io.github.lopleec.modellib.api.ModelLibApi;
import io.github.lopleec.modellib.api.ModelSpawnOptions;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class ModelLibService implements ModelLibApi {

    private final ModelLibPlugin plugin;
    private final ModelRegistry registry;
    private final ModelStorage storage;
    private final ResourcePackExporter exporter;

    public ModelLibService(
            ModelLibPlugin plugin,
            ModelRegistry registry,
            ModelStorage storage,
            ResourcePackExporter exporter
    ) {
        this.plugin = plugin;
        this.registry = registry;
        this.storage = storage;
        this.exporter = exporter;
    }

    @Override
    public Collection<ModelDescriptor> getModels() {
        String namespace = this.plugin.getSettings().namespace();
        return this.registry.all().stream()
                .map(model -> model.descriptor(namespace))
                .collect(Collectors.toList());
    }

    @Override
    public Optional<ModelDescriptor> getModel(String modelId) {
        String normalizedModelId = normalizeModelId(modelId);
        String namespace = this.plugin.getSettings().namespace();
        return this.registry.find(normalizedModelId).map(model -> model.descriptor(namespace));
    }

    @Override
    public ModelDescriptor importModel(String modelId, Path sourceDirectory) throws IOException {
        StoredModel model = this.storage.importModel(modelId, sourceDirectory, this.plugin.getSettings());
        this.registry.put(model);
        return model.descriptor(this.plugin.getSettings().namespace());
    }

    @Override
    public Path exportResourcePack(String fileName) throws IOException {
        return this.exporter.export(fileName, this.registry.all(), this.plugin.getSettings());
    }

    @Override
    public ItemStack createModelItem(String modelId) {
        StoredModel model = requireModel(modelId);
        ItemStack itemStack = new ItemStack(model.material());
        ItemMeta itemMeta = itemStack.getItemMeta();

        itemMeta.setItemModel(model.itemModelKey(this.plugin.getSettings().namespace()));
        itemMeta.displayName(Component.text(model.displayName()));
        itemMeta.getPersistentDataContainer().set(this.plugin.getModelIdKey(), PersistentDataType.STRING, model.id());

        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }

    @Override
    public ItemDisplay spawnModel(String modelId, Location location) {
        return spawnModel(modelId, location, null);
    }

    @Override
    public ItemDisplay spawnModel(String modelId, Location location, ModelSpawnOptions options) {
        if (location == null || location.getWorld() == null) {
            throw new IllegalArgumentException("Location and world must not be null");
        }

        ModelSpawnOptions effectiveOptions = options == null ? ModelSpawnOptions.builder().build() : options;
        StoredModel model = requireModel(modelId);
        World world = location.getWorld();
        ItemStack itemStack = createModelItem(model.id());

        Vector3f translation = effectiveOptions.translation() == null ? new Vector3f(model.translation()) : effectiveOptions.translation();
        Vector3f scale = effectiveOptions.scale() == null ? new Vector3f(model.scale()) : effectiveOptions.scale();
        Vector3f rotation = effectiveOptions.rotation() == null ? new Vector3f(model.rotation()) : effectiveOptions.rotation();

        return world.spawn(location, ItemDisplay.class, display -> {
            display.setItemStack(itemStack);
            display.setItemDisplayTransform(effectiveOptions.itemDisplayTransform() == null
                    ? model.itemDisplayTransform()
                    : effectiveOptions.itemDisplayTransform());
            display.setBillboard(effectiveOptions.billboard() == null ? model.billboard() : effectiveOptions.billboard());
            display.setTransformation(buildTransformation(translation, scale, rotation));
            display.setViewRange(effectiveOptions.viewRange() == null ? model.viewRange() : effectiveOptions.viewRange());
            display.setDisplayWidth(effectiveOptions.displayWidth() == null ? model.displayWidth() : effectiveOptions.displayWidth());
            display.setDisplayHeight(effectiveOptions.displayHeight() == null ? model.displayHeight() : effectiveOptions.displayHeight());
            display.setShadowRadius(effectiveOptions.shadowRadius() == null ? model.shadowRadius() : effectiveOptions.shadowRadius());
            display.setShadowStrength(effectiveOptions.shadowStrength() == null ? model.shadowStrength() : effectiveOptions.shadowStrength());
            display.setPersistent(effectiveOptions.persistent() == null ? model.persistent() : effectiveOptions.persistent());
            display.setGravity(effectiveOptions.gravity() == null ? model.gravity() : effectiveOptions.gravity());
            display.getPersistentDataContainer().set(this.plugin.getModelIdKey(), PersistentDataType.STRING, model.id());
        });
    }

    private StoredModel requireModel(String modelId) {
        try {
            return this.registry.require(normalizeModelId(modelId));
        } catch (NoSuchElementException exception) {
            throw new IllegalArgumentException(exception.getMessage(), exception);
        }
    }

    private Transformation buildTransformation(Vector3f translation, Vector3f scale, Vector3f rotation) {
        Quaternionf leftRotation = new Quaternionf().rotationXYZ(
                (float) Math.toRadians(rotation.x),
                (float) Math.toRadians(rotation.y),
                (float) Math.toRadians(rotation.z)
        );

        return new Transformation(new Vector3f(translation), leftRotation, new Vector3f(scale), new Quaternionf());
    }

    private String normalizeModelId(String rawValue) {
        if (rawValue == null) {
            throw new IllegalArgumentException("Model id must not be null");
        }

        return rawValue.trim().toLowerCase(Locale.ROOT);
    }
}
