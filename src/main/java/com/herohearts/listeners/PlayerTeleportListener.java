package com.herohearts.listeners;

import com.herohearts.HeroHeartsPlugin;
import com.herohearts.data.PlayerDataManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerTeleportEvent;

public class PlayerTeleportListener implements Listener {

    private final HeroHeartsPlugin plugin;

    public PlayerTeleportListener(HeroHeartsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        Player player = event.getPlayer();

        if (player.hasPermission("herohearts.bypass")) return;

        PlayerDataManager data = plugin.getDataManager();
        if (!data.isEliminated(player.getUniqueId())) return;

        var to = event.getTo();
        if (to == null) return;

        String gameWorld = plugin.getPluginConfig2().getGameWorld();
        if (!to.getWorld().getName().equals(gameWorld)) return;

        String fromWorld = event.getFrom().getWorld().getName();
        if (fromWorld.equals(gameWorld)) return;

        event.setCancelled(true);
        player.sendMessage("§c§lYou are eliminated and cannot enter the game world.");
    }
}
