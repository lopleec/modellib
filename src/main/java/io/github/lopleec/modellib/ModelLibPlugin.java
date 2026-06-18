package io.github.lopleec.modellib;

import io.github.lopleec.modellib.api.ModelLibApi;
import io.github.lopleec.modellib.command.ModelLibCommand;
import io.github.lopleec.modellib.model.ModelLibService;
import io.github.lopleec.modellib.model.ModelRegistry;
import io.github.lopleec.modellib.model.ModelStorage;
import io.github.lopleec.modellib.model.PluginSettings;
import io.github.lopleec.modellib.model.ResourcePackExporter;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Objects;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

public final class ModelLibPlugin extends JavaPlugin {

    private PluginSettings settings;
    private ModelStorage storage;
    private ModelRegistry registry;
    private ResourcePackExporter exporter;
    private ModelLibService service;
    private NamespacedKey modelIdKey;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.modelIdKey = new NamespacedKey(this, "model_id");
        this.storage = new ModelStorage(this);
        this.registry = new ModelRegistry();
        this.exporter = new ResourcePackExporter();
        this.service = new ModelLibService(this, this.registry, this.storage, this.exporter);

        try {
            reloadPluginState();
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to load ModelLib state", exception);
        }

        Bukkit.getServicesManager().register(ModelLibApi.class, this.service, this, ServicePriority.Normal);

        ModelLibCommand commandHandler = new ModelLibCommand(this);
        PluginCommand pluginCommand = Objects.requireNonNull(getCommand("modellib"), "Command modellib not defined");
        pluginCommand.setExecutor(commandHandler);
        pluginCommand.setTabCompleter(commandHandler);
    }

    @Override
    public void onDisable() {
        Bukkit.getServicesManager().unregister(ModelLibApi.class, this.service);
    }

    public void reloadPluginState() throws IOException {
        reloadConfig();
        this.settings = PluginSettings.load(this);
        Files.createDirectories(getDataFolder().toPath());
        Files.createDirectories(this.settings.exportDirectory());
        this.registry.replaceAll(this.storage.loadAll(this.settings));
    }

    public PluginSettings getSettings() {
        return this.settings;
    }

    public ModelLibService getService() {
        return this.service;
    }

    public ModelRegistry getRegistry() {
        return this.registry;
    }

    public NamespacedKey getModelIdKey() {
        return this.modelIdKey;
    }
}
