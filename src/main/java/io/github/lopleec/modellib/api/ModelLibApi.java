package io.github.lopleec.modellib.api;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Optional;
import org.bukkit.Location;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.inventory.ItemStack;

public interface ModelLibApi {

    Collection<ModelDescriptor> getModels();

    Optional<ModelDescriptor> getModel(String modelId);

    ModelDescriptor importModel(String modelId, Path sourceDirectory) throws IOException;

    Path exportResourcePack(String fileName) throws IOException;

    ItemStack createModelItem(String modelId);

    ItemDisplay spawnModel(String modelId, Location location);

    ItemDisplay spawnModel(String modelId, Location location, ModelSpawnOptions options);
}
