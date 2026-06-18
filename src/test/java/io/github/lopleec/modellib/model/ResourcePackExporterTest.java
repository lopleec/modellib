package io.github.lopleec.modellib.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipFile;
import org.bukkit.Material;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ResourcePackExporterTest {

    @TempDir
    Path tempDir;

    @Test
    void exportsGeneratedFilesAndSupportsMixedAssetLayouts() throws Exception {
        Path modelDirectory = this.tempDir.resolve("source-model");
        Files.createDirectories(modelDirectory);

        Path modelFile = modelDirectory.resolve("model.json");
        Files.writeString(modelFile, "{\"parent\":\"minecraft:block/cube_all\"}");

        Files.createDirectories(modelDirectory.resolve("assets").resolve("textures").resolve("item"));
        Files.writeString(modelDirectory.resolve("assets").resolve("textures").resolve("item").resolve("local.txt"), "local");

        Files.createDirectories(modelDirectory.resolve("assets").resolve("shaders"));
        Files.writeString(modelDirectory.resolve("assets").resolve("shaders").resolve("test.json"), "{}");

        Files.createDirectories(modelDirectory.resolve("assets").resolve("minecraft").resolve("lang"));
        Files.writeString(modelDirectory.resolve("assets").resolve("minecraft").resolve("lang").resolve("en_us.json"), "{\"key\":\"value\"}");

        Files.createDirectories(modelDirectory.resolve("assets").resolve("customns").resolve("models"));
        Files.writeString(modelDirectory.resolve("assets").resolve("customns").resolve("models").resolve("extra.json"), "{\"parent\":\"minecraft:item/generated\"}");

        Files.createDirectories(modelDirectory.resolve("assets").resolve("modellib").resolve("models").resolve("entity"));
        Files.writeString(modelDirectory.resolve("assets").resolve("modellib").resolve("models").resolve("entity").resolve("demo.json"), "{\"broken\":true}");

        Files.writeString(modelDirectory.resolve("assets").resolve("note.txt"), "namespace-note");

        StoredModel model = new StoredModel(
                "demo",
                "Demo",
                Material.PAPER,
                "demo",
                "entity/demo",
                ItemDisplay.ItemDisplayTransform.FIXED,
                Display.Billboard.FIXED,
                new Vector3f(0.0f, 0.0f, 0.0f),
                new Vector3f(1.0f, 1.0f, 1.0f),
                new Vector3f(0.0f, 0.0f, 0.0f),
                32.0f,
                1.0f,
                1.0f,
                0.0f,
                0.0f,
                true,
                false,
                false,
                modelDirectory,
                modelFile
        );

        PluginSettings settings = new PluginSettings(
                "modellib",
                46,
                "Test Pack",
                this.tempDir.resolve("exports"),
                Material.PAPER,
                ItemDisplay.ItemDisplayTransform.FIXED,
                Display.Billboard.FIXED,
                new Vector3f(0.0f, 0.0f, 0.0f),
                new Vector3f(1.0f, 1.0f, 1.0f),
                new Vector3f(0.0f, 0.0f, 0.0f),
                32.0f,
                1.0f,
                1.0f,
                0.0f,
                0.0f,
                true,
                false,
                false
        );

        ResourcePackExporter exporter = new ResourcePackExporter();
        Path zipFile = exporter.export("demo pack", java.util.List.of(model), settings);

        assertEquals("demo pack.zip", zipFile.getFileName().toString());
        assertTrue(Files.exists(zipFile));

        try (ZipFile zip = new ZipFile(zipFile.toFile())) {
            assertZipEntryContains(zip, "pack.mcmeta", "\"pack_format\": 46");
            assertZipEntryContains(zip, "assets/modellib/models/entity/demo.json", "{\"parent\":\"minecraft:block/cube_all\"}");
            assertZipEntryContains(zip, "assets/modellib/items/demo.json", "\"model\": \"modellib:entity/demo\"");
            assertZipEntryContains(zip, "assets/modellib/textures/item/local.txt", "local");
            assertZipEntryContains(zip, "assets/modellib/shaders/test.json", "{}");
            assertZipEntryContains(zip, "assets/minecraft/lang/en_us.json", "{\"key\":\"value\"}");
            assertZipEntryContains(zip, "assets/customns/models/extra.json", "{\"parent\":\"minecraft:item/generated\"}");
            assertZipEntryContains(zip, "assets/modellib/note.txt", "namespace-note");

            String generatedModel = readZipEntry(zip, "assets/modellib/models/entity/demo.json");
            assertEquals("{\"parent\":\"minecraft:block/cube_all\"}", generatedModel);
        }
    }

    @Test
    void sanitizesDangerousZipNames() throws Exception {
        Path modelDirectory = this.tempDir.resolve("source-model-two");
        Files.createDirectories(modelDirectory);

        Path modelFile = modelDirectory.resolve("model.json");
        Files.writeString(modelFile, "{\"parent\":\"minecraft:item/generated\"}");

        StoredModel model = new StoredModel(
                "demo2",
                "Demo2",
                Material.PAPER,
                "demo2",
                "entity/demo2",
                ItemDisplay.ItemDisplayTransform.FIXED,
                Display.Billboard.FIXED,
                new Vector3f(0.0f, 0.0f, 0.0f),
                new Vector3f(1.0f, 1.0f, 1.0f),
                new Vector3f(0.0f, 0.0f, 0.0f),
                32.0f,
                1.0f,
                1.0f,
                0.0f,
                0.0f,
                true,
                false,
                false,
                modelDirectory,
                modelFile
        );

        PluginSettings settings = new PluginSettings(
                "modellib",
                46,
                "Test Pack",
                this.tempDir.resolve("exports"),
                Material.PAPER,
                ItemDisplay.ItemDisplayTransform.FIXED,
                Display.Billboard.FIXED,
                new Vector3f(0.0f, 0.0f, 0.0f),
                new Vector3f(1.0f, 1.0f, 1.0f),
                new Vector3f(0.0f, 0.0f, 0.0f),
                32.0f,
                1.0f,
                1.0f,
                0.0f,
                0.0f,
                true,
                false,
                false
        );

        ResourcePackExporter exporter = new ResourcePackExporter();
        Path zipFile = exporter.export("../bad:name", java.util.List.of(model), settings);

        assertEquals("bad_name.zip", zipFile.getFileName().toString());
        assertTrue(Files.exists(zipFile));
    }

    private void assertZipEntryContains(ZipFile zipFile, String entryName, String expectedContentPart) throws IOException {
        String content = readZipEntry(zipFile, entryName);
        assertTrue(content.contains(expectedContentPart), () -> "Expected " + entryName + " to contain " + expectedContentPart + " but was: " + content);
    }

    private String readZipEntry(ZipFile zipFile, String entryName) throws IOException {
        var entry = zipFile.getEntry(entryName);
        assertTrue(entry != null, () -> "Missing zip entry: " + entryName);
        try (var inputStream = zipFile.getInputStream(entry)) {
            return new String(inputStream.readAllBytes());
        }
    }
}
