package dev.tracker.coordstracker;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;

public class CoordsTrackerPlugin extends JavaPlugin {

    // worldName -> trackedPlayerName
    private final Map<String, String> trackedPlayers = new HashMap<>();
    // worldName -> scheduled task
    private final Map<String, BukkitTask> trackingTasks = new HashMap<>();

    private static final long BROADCAST_INTERVAL_TICKS = 20L * 120; // 2 minutes

    @Override
    public void onEnable() {
        TrackCommand trackCommand = new TrackCommand(this);
        getCommand("settrackedplayer").setExecutor(trackCommand);
        getCommand("settrackedplayer").setTabCompleter(trackCommand);
        getCommand("removetrackedplayer").setExecutor(trackCommand);
        getCommand("removetrackedplayer").setTabCompleter(trackCommand);
        getCommand("listtrackedplayers").setExecutor(trackCommand);
        getLogger().info("CoordsTracker enabled.");
    }

    @Override
    public void onDisable() {
        trackingTasks.values().forEach(BukkitTask::cancel);
        trackingTasks.clear();
        getLogger().info("CoordsTracker disabled.");
    }

    /**
     * Start or replace tracking for the given world.
     */
    public void setTrackedPlayer(String worldName, String playerName) {
        // Cancel any existing task for this world
        BukkitTask existing = trackingTasks.remove(worldName);
        if (existing != null) {
            existing.cancel();
        }

        trackedPlayers.put(worldName, playerName);

        BukkitTask task = Bukkit.getScheduler().runTaskTimer(this, () -> {
            broadcastCoords(worldName, playerName);
        }, BROADCAST_INTERVAL_TICKS, BROADCAST_INTERVAL_TICKS);

        trackingTasks.put(worldName, task);
    }

    /**
     * Stop tracking for the given world.
     */
    public boolean removeTrackedPlayer(String worldName) {
        if (!trackedPlayers.containsKey(worldName)) {
            return false;
        }
        trackedPlayers.remove(worldName);
        BukkitTask task = trackingTasks.remove(worldName);
        if (task != null) {
            task.cancel();
        }
        return true;
    }

    public Map<String, String> getTrackedPlayers() {
        return trackedPlayers;
    }

    private void broadcastCoords(String worldName, String playerName) {
        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            getLogger().warning("World '" + worldName + "' not found. Cancelling tracking.");
            removeTrackedPlayer(worldName);
            return;
        }

        Player target = Bukkit.getPlayerExact(playerName);
        if (target == null || !target.isOnline()) {
            String message = "§e[Tracker] §cИгрок §f" + playerName + " §cсейчас не в сети.";
            world.getPlayers().forEach(p -> p.sendMessage(message));
            return;
        }

        int x = target.getLocation().getBlockX();
        int y = target.getLocation().getBlockY();
        int z = target.getLocation().getBlockZ();
        String targetWorld = target.getWorld().getName();

        String message = "§e[Tracker] §fИгрок §b" + playerName
                + " §fнаходится в мире §a" + targetWorld
                + " §fна координатах: §eX: " + x
                + " §fY: " + y
                + " §eZ: " + z;

        world.getPlayers().forEach(p -> p.sendMessage(message));
    }
}
