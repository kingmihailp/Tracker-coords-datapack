package dev.tracker.coordstracker;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class TrackCommand implements CommandExecutor, TabCompleter {

    private final CoordsTrackerPlugin plugin;

    public TrackCommand(CoordsTrackerPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        switch (command.getName().toLowerCase()) {
            case "settrackedplayer" -> handleSet(sender, args);
            case "removetrackedplayer" -> handleRemove(sender, args);
            case "listtrackedplayers" -> handleList(sender);
        }
        return true;
    }

    private void handleSet(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("§cИспользование: /settrackedplayer <мир> <ник>");
            return;
        }

        String worldName = args[0];
        String playerName = args[1];

        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            sender.sendMessage("§cМир §f'" + worldName + "' §cне найден.");
            return;
        }

        plugin.setTrackedPlayer(worldName, playerName);
        sender.sendMessage("§aТеперь координаты игрока §f" + playerName
                + " §aбудут транслироваться в мире §f" + worldName
                + " §aкаждые §e2 минуты§a.");
    }

    private void handleRemove(CommandSender sender, String[] args) {
        if (args.length < 1) {
            sender.sendMessage("§cИспользование: /removetrackedplayer <мир>");
            return;
        }

        String worldName = args[0];
        if (plugin.removeTrackedPlayer(worldName)) {
            sender.sendMessage("§aОтслеживание в мире §f" + worldName + " §aотключено.");
        } else {
            sender.sendMessage("§cВ мире §f" + worldName + " §cнет активного отслеживания.");
        }
    }

    private void handleList(CommandSender sender) {
        Map<String, String> tracked = plugin.getTrackedPlayers();
        if (tracked.isEmpty()) {
            sender.sendMessage("§eНет активных отслеживаний.");
            return;
        }
        sender.sendMessage("§eАктивные отслеживания:");
        tracked.forEach((world, player) ->
                sender.sendMessage("§f  " + world + " §7-> §b" + player));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        switch (command.getName().toLowerCase()) {
            case "settrackedplayer" -> {
                if (args.length == 1) {
                    String input = args[0].toLowerCase();
                    Bukkit.getWorlds().stream()
                            .map(World::getName)
                            .filter(name -> name.toLowerCase().startsWith(input))
                            .forEach(completions::add);
                } else if (args.length == 2) {
                    String input = args[1].toLowerCase();
                    Bukkit.getOnlinePlayers().stream()
                            .map(p -> p.getName())
                            .filter(name -> name.toLowerCase().startsWith(input))
                            .forEach(completions::add);
                }
            }
            case "removetrackedplayer" -> {
                if (args.length == 1) {
                    String input = args[0].toLowerCase();
                    plugin.getTrackedPlayers().keySet().stream()
                            .filter(name -> name.toLowerCase().startsWith(input))
                            .forEach(completions::add);
                }
            }
        }

        return completions;
    }
}
