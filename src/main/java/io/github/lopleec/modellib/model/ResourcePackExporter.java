package io.github.lopleec.modellib.model;

import io.github.lopleec.modellib.util.FileUtils;
import io.github.lopleec.modellib.util.JsonUtils;
import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

public final class ResourcePackExporter {

    private static final List<String> COMPATIBILITY_ASSET_DIRECTORIES = List.of(
            "textures",
            "models",
            "items",
            "atlases",
            "font",
            "lang",
            "equipment",
            "particles",
            "post_effect",
            "shaders",
            "sounds",
            "blockstates",
            "texts"
    );

    public ResourcePackExporter() {
    }

    public Path export(String requestedFileName, Collection<StoredModel> models, PluginSettings settings) throws IOException {
        String fileName = normalizeFileName(requestedFileName);
        Path outputFile = settings.exportDirectory().resolve(fileName);
        Files.createDirectories(settings.exportDirectory());

        Path tempDirectory = Files.createTempDirectory("modellib-pack");
        try {
            Path namespaceRoot = tempDirectory.resolve("assets").resolve(settings.namespace());
            Path itemsRoot = namespaceRoot.resolve("items");
            Path modelsRoot = namespaceRoot.resolve("models");

            Files.createDirectories(itemsRoot);
            Files.createDirectories(modelsRoot);

            writePackMcmeta(tempDirectory.resolve("pack.mcmeta"), settings);

            for (StoredModel model : models) {
                copySupplementalAssets(model, namespaceRoot);
                writeMainModel(model, modelsRoot);
                writeItemDefinition(model, itemsRoot, settings.namespace());
            }

            if (Files.exists(outputFile)) {
                Files.delete(outputFile);
            }

            FileUtils.zipDirectory(tempDirectory, outputFile);
            return outputFile;
        } finally {
            FileUtils.deleteRecursively(tempDirectory);
        }
    }

    private void writePackMcmeta(Path targetFile, PluginSettings settings) throws IOException {
        String content = """
                {
                  "pack": {
                    "pack_format": %d,
                    "description": "%s"
                  }
                }
                """.formatted(settings.packFormat(), JsonUtils.escapeJson(settings.packDescription()));

        Files.writeString(targetFile, content);
    }

    private void writeMainModel(StoredModel model, Path modelsRoot) throws IOException {
        Path targetFile = modelsRoot.resolve(model.modelPath() + ".json");
        Files.createDirectories(targetFile.getParent());
        Files.copy(model.modelFile(), targetFile, StandardCopyOption.REPLACE_EXISTING);
    }

    private void writeItemDefinition(StoredModel model, Path itemsRoot, String namespace) throws IOException {
        Path targetFile = itemsRoot.resolve(model.itemModelPath() + ".json");
        Files.createDirectories(targetFile.getParent());

        String content = """
                {
                  "hand_animation_on_swap": %s,
                  "model": {
                    "type": "minecraft:model",
                    "model": "%s:%s"
                  }
                }
                """.formatted(Boolean.toString(model.handAnimationOnSwap()), namespace, model.modelPath());

        Files.writeString(targetFile, content);
    }

    private void copySupplementalAssets(StoredModel model, Path namespaceRoot) throws IOException {
        Path assetsDirectory = model.directory().resolve("assets");
        if (Files.isDirectory(assetsDirectory)) {
            copyStructuredAssetsDirectory(assetsDirectory, namespaceRoot);
        }

        for (String directoryName : COMPATIBILITY_ASSET_DIRECTORIES) {
            Path compatibilityDirectory = model.directory().resolve(directoryName);
            if (Files.isDirectory(compatibilityDirectory)) {
                FileUtils.copyDirectoryContents(compatibilityDirectory, namespaceRoot.resolve(directoryName));
            }
        }
    }

    private void copyStructuredAssetsDirectory(Path assetsDirectory, Path namespaceRoot) throws IOException {
        Path assetsRoot = namespaceRoot.getParent();

        try (var stream = Files.list(assetsDirectory)) {
            for (Path child : stream.toList()) {
                String name = child.getFileName().toString();

                if (Files.isDirectory(child)) {
                    Path targetRoot = COMPATIBILITY_ASSET_DIRECTORIES.contains(name)
                            ? namespaceRoot.resolve(name)
                            : assetsRoot.resolve(name);

                    FileUtils.copyDirectoryContents(child, targetRoot);
                    continue;
                }

                Files.createDirectories(namespaceRoot);
                Files.copy(child, namespaceRoot.resolve(name), StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }

    private String normalizeFileName(String rawValue) {
        String fileName = rawValue == null || rawValue.isBlank() ? "modellib-pack.zip" : rawValue.trim();
        try {
            fileName = Path.of(fileName).getFileName().toString();
        } catch (InvalidPathException exception) {
            return "modellib-pack.zip";
        }

        fileName = fileName.replaceAll("[\\\\/:*?\"<>|]", "_");
        if (fileName.isBlank() || ".".equals(fileName) || "..".equals(fileName)) {
            return "modellib-pack.zip";
        }

        if (!fileName.toLowerCase(Locale.ROOT).endsWith(".zip")) {
            fileName = fileName + ".zip";
        }

        return fileName;
    }
}
