package io.github.lopleec.modellib.command;

import io.github.lopleec.modellib.ModelLibPlugin;
import io.github.lopleec.modellib.api.ModelDescriptor;
import io.github.lopleec.modellib.model.StoredModel;
import io.github.lopleec.modellib.util.ConfigUtils;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;

public final class ModelLibCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS = List.of("reload", "list", "import", "export", "spawn");

    private final ModelLibPlugin plugin;

    public ModelLibCommand(ModelLibPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender, label);
            return true;
        }

        String subcommand = args[0].toLowerCase(Locale.ROOT);

        try {
            return switch (subcommand) {
                case "reload" -> handleReload(sender);
                case "list" -> handleList(sender);
                case "import" -> handleImport(sender, args);
                case "export" -> handleExport(sender, args);
                case "spawn" -> handleSpawn(sender, args);
                default -> {
                    sendHelp(sender, label);
                    yield true;
                }
            };
        } catch (IllegalArgumentException | IOException exception) {
            sender.sendMessage(Component.text(exception.getMessage(), NamedTextColor.RED));
            return true;
        }
    }

    private boolean handleReload(CommandSender sender) throws IOException {
        this.plugin.reloadPluginState();
        sender.sendMessage(Component.text(
                "ModelLib reloaded. Loaded " + this.plugin.getRegistry().all().size() + " model(s).",
                NamedTextColor.GREEN
        ));
        return true;
    }

    private boolean handleList(CommandSender sender) {
        List<StoredModel> models = this.plugin.getRegistry().all();
        if (models.isEmpty()) {
            sender.sendMessage(Component.text("No imported models.", NamedTextColor.YELLOW));
            return true;
        }

        sender.sendMessage(Component.text("Imported models:", NamedTextColor.GOLD));
        for (StoredModel model : models) {
            sender.sendMessage(
                    Component.text("- " + model.id(), NamedTextColor.GRAY)
                            .append(Component.text(" -> " + model.modelPath(), NamedTextColor.DARK_GRAY))
            );
        }

        return true;
    }

    private boolean handleImport(CommandSender sender, String[] args) throws IOException {
        if (args.length < 3) {
            sender.sendMessage(Component.text("Usage: /modellib import <model-id> <source-dir>", NamedTextColor.RED));
            return true;
        }

        String modelId = args[1];
        String source = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
        Path sourceDirectory = Path.of(source).toAbsolutePath().normalize();

        ModelDescriptor descriptor = this.plugin.getService().importModel(modelId, sourceDirectory);
        sender.sendMessage(Component.text(
                "Imported model " + descriptor.id() + " from " + sourceDirectory,
                NamedTextColor.GREEN
        ));
        return true;
    }

    private boolean handleExport(CommandSender sender, String[] args) throws IOException {
        String fileName = args.length >= 2
                ? String.join(" ", Arrays.copyOfRange(args, 1, args.length))
                : "modellib-pack.zip";
        Path exportedPack = this.plugin.getService().exportResourcePack(fileName);
        sender.sendMessage(Component.text("Exported resource pack to " + exportedPack, NamedTextColor.GREEN));
        return true;
    }

    private boolean handleSpawn(CommandSender sender, String[] args) {
        if (args.length < 5) {
            sender.sendMessage(Component.text("Usage:", NamedTextColor.RED));
            sender.sendMessage(Component.text("/modellib spawn <model-id> <x> <y> <z> [yaw] [pitch]", NamedTextColor.RED));
            sender.sendMessage(Component.text("/modellib spawn <model-id> <world> <x> <y> <z> [yaw] [pitch]", NamedTextColor.RED));
            return true;
        }

        String modelId = args[1];
        Location location = parseLocation(sender, args);
        ItemDisplay display = this.plugin.getService().spawnModel(modelId, location);
        sender.sendMessage(Component.text(
                "Spawned model " + modelId + " as ItemDisplay " + display.getUniqueId(),
                NamedTextColor.GREEN
        ));
        return true;
    }

    private Location parseLocation(CommandSender sender, String[] args) {
        if (sender instanceof Player player && isNumericCoordinateTriplet(args, 2) && args.length >= 5 && args.length <= 7) {
            double x = ConfigUtils.toDouble(args[2]);
            double y = ConfigUtils.toDouble(args[3]);
            double z = ConfigUtils.toDouble(args[4]);
            float yaw = args.length >= 6 ? ConfigUtils.toFloat(args[5]) : player.getLocation().getYaw();
            float pitch = args.length >= 7 ? ConfigUtils.toFloat(args[6]) : player.getLocation().getPitch();
            return new Location(player.getWorld(), x, y, z, yaw, pitch);
        }

        if (!(sender instanceof Player) && isNumericCoordinateTriplet(args, 2)) {
            throw new IllegalArgumentException("Non-player senders must specify a world: /modellib spawn <model-id> <world> <x> <y> <z> [yaw] [pitch]");
        }

        if (args.length >= 6 && args.length <= 8) {
            World world = Bukkit.getWorld(args[2]);
            if (world == null) {
                throw new IllegalArgumentException("Unknown world: " + args[2]);
            }

            double x = ConfigUtils.toDouble(args[3]);
            double y = ConfigUtils.toDouble(args[4]);
            double z = ConfigUtils.toDouble(args[5]);
            float yaw = args.length >= 7 ? ConfigUtils.toFloat(args[6]) : 0.0f;
            float pitch = args.length >= 8 ? ConfigUtils.toFloat(args[7]) : 0.0f;
            return new Location(world, x, y, z, yaw, pitch);
        }

        throw new IllegalArgumentException("Invalid spawn arguments");
    }

    private boolean isNumericCoordinateTriplet(String[] args, int startIndex) {
        if (args.length <= startIndex + 2) {
            return false;
        }

        try {
            ConfigUtils.toDouble(args[startIndex]);
            ConfigUtils.toDouble(args[startIndex + 1]);
            ConfigUtils.toDouble(args[startIndex + 2]);
            return true;
        } catch (NumberFormatException exception) {
            return false;
        }
    }

    private void sendHelp(CommandSender sender, String label) {
        sender.sendMessage(Component.text("ModelLib commands:", NamedTextColor.GOLD));
        sender.sendMessage(Component.text("/" + label + " reload", NamedTextColor.GRAY));
        sender.sendMessage(Component.text("/" + label + " list", NamedTextColor.GRAY));
        sender.sendMessage(Component.text("/" + label + " import <model-id> <source-dir>", NamedTextColor.GRAY));
        sender.sendMessage(Component.text("/" + label + " export [zip-name]", NamedTextColor.GRAY));
        sender.sendMessage(Component.text("/" + label + " spawn <model-id> <x> <y> <z> [yaw] [pitch]", NamedTextColor.GRAY));
        sender.sendMessage(Component.text("/" + label + " spawn <model-id> <world> <x> <y> <z> [yaw] [pitch]", NamedTextColor.GRAY));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return partialMatches(args[0], SUBCOMMANDS);
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("spawn")) {
            List<String> modelIds = this.plugin.getRegistry().all().stream()
                    .map(StoredModel::id)
                    .collect(Collectors.toList());
            return partialMatches(args[1], modelIds);
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("spawn")) {
            List<String> worlds = Bukkit.getWorlds().stream()
                    .map(World::getName)
                    .collect(Collectors.toList());
            return partialMatches(args[2], worlds);
        }

        return List.of();
    }

    private List<String> partialMatches(String current, List<String> candidates) {
        String lowered = current.toLowerCase(Locale.ROOT);
        List<String> matches = new ArrayList<>();

        for (String candidate : candidates) {
            if (candidate.toLowerCase(Locale.ROOT).startsWith(lowered)) {
                matches.add(candidate);
            }
        }

        return matches;
    }
}
