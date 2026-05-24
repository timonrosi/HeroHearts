package com.herohearts.listeners;

import com.herohearts.HeroHeartsPlugin;
import com.herohearts.data.PlayerDataManager;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerJoinListener implements Listener {

    private final HeroHeartsPlugin plugin;

    public PlayerJoinListener(HeroHeartsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        PlayerDataManager data = plugin.getDataManager();

        data.initIfAbsent(player.getUniqueId());

        String gameWorld = plugin.getPluginConfig2().getGameWorld();

        if (!player.getWorld().getName().equals(gameWorld)) return;

        if (!data.isEliminated(player.getUniqueId())) return;

        if (player.hasPermission("herohearts.bypass")) return;

        player.sendMessage("§c§lYou are eliminated and cannot enter the game world.");

        plugin.getServer().getScheduler().runTask(plugin, () -> {
            Location lobbySpawn = plugin.getPluginConfig2().getLobbySpawn();

            if (lobbySpawn != null) {
                player.teleport(lobbySpawn);
                return;
            }

            String lobbyWorldName = plugin.getPluginConfig2().getLobbyWorld();
            World lobbyWorld = plugin.getServer().getWorld(lobbyWorldName);
            if (lobbyWorld != null) {
                player.teleport(lobbyWorld.getSpawnLocation());
            } else {
                plugin.getLogger().warning(
                        "Lobby world '" + lobbyWorldName + "' is not loaded! "
                        + "Cannot teleport eliminated player " + player.getName() + " on join.");
            }
        });
    }
}
