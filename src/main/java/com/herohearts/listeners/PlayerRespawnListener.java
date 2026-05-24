package com.herohearts.listeners;

import com.herohearts.HeroHeartsPlugin;
import com.herohearts.data.PlayerDataManager;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerRespawnEvent;

public class PlayerRespawnListener implements Listener {

    private final HeroHeartsPlugin plugin;

    public PlayerRespawnListener(HeroHeartsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        String gameWorld = plugin.getPluginConfig2().getGameWorld();

        if (!player.getWorld().getName().equals(gameWorld)) return;

        PlayerDataManager data = plugin.getDataManager();

        if (!data.isEliminated(player.getUniqueId())) return;

        Location lobbySpawn = plugin.getPluginConfig2().getLobbySpawn();

        if (lobbySpawn != null) {
            event.setRespawnLocation(lobbySpawn);
        } else {
            String lobbyWorldName = plugin.getPluginConfig2().getLobbyWorld();
            World lobbyWorld = plugin.getServer().getWorld(lobbyWorldName);
            if (lobbyWorld != null) {
                event.setRespawnLocation(lobbyWorld.getSpawnLocation());
            } else {
                plugin.getLogger().warning(
                        "Lobby world '" + lobbyWorldName + "' is not loaded! "
                        + "Player " + player.getName() + " cannot be teleported on respawn.");
            }
        }
    }
}
