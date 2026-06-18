package io.github.lopleec.modellib.model;

import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

public final class ModelRegistry {

    private final Map<String, StoredModel> models = new LinkedHashMap<>();

    public synchronized void replaceAll(Collection<StoredModel> storedModels) {
        this.models.clear();
        storedModels.stream()
                .sorted(Comparator.comparing(StoredModel::id))
                .forEach(model -> this.models.put(model.id(), model));
    }

    public synchronized void put(StoredModel model) {
        this.models.put(model.id(), model);
    }

    public synchronized Optional<StoredModel> find(String modelId) {
        return Optional.ofNullable(this.models.get(modelId));
    }

    public synchronized StoredModel require(String modelId) {
        return find(modelId).orElseThrow(() -> new NoSuchElementException("Unknown model: " + modelId));
    }

    public synchronized List<StoredModel> all() {
        return List.copyOf(this.models.values());
    }
}
