package com.herohearts.listeners;

import com.herohearts.HeroHeartsPlugin;
import com.herohearts.data.PlayerDataManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

public class PlayerDeathListener implements Listener {

    private final HeroHeartsPlugin plugin;

    public PlayerDeathListener(HeroHeartsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        String gameWorld = plugin.getPluginConfig2().getGameWorld();

        if (!player.getWorld().getName().equals(gameWorld)) return;

        PlayerDataManager data = plugin.getDataManager();

        data.initIfAbsent(player.getUniqueId());

        if (data.isEliminated(player.getUniqueId())) return;

        int newHearts = data.removeHearts(player.getUniqueId(), 1);

        plugin.getHookManager().fireDeath(player, newHearts);

        if (newHearts <= 0) {
            data.setEliminated(player.getUniqueId(), true);
            plugin.getHookManager().fireElimination(player);

            player.sendMessage("§c§lYou have been eliminated! §7You will be sent to the lobby.");
        } else {
            plugin.getHookManager().fireHeartLoss(player, newHearts);

            player.sendMessage("§c❤ §7You lost a heart! §eHearts remaining: §c" + newHearts);
        }
    }
}
