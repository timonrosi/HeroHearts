package com.herohearts.hooks;

import com.herohearts.HeroHeartsPlugin;
import org.bukkit.entity.Player;

import java.util.List;

public class CommandHookManager {

    private final HeroHeartsPlugin plugin;

    public CommandHookManager(HeroHeartsPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Fired every time a player loses a heart but still has hearts remaining.
     */
    public void fireHeartLoss(Player player, int heartsRemaining) {
        List<String> cmds = plugin.getPluginConfig2().getOnHeartLossCommands();
        runCommands(cmds, player, heartsRemaining);
    }

    /**
     * Fired on every player death (before elimination check).
     */
    public void fireDeath(Player player, int heartsRemaining) {
        List<String> cmds = plugin.getPluginConfig2().getOnDeathCommands();
        runCommands(cmds, player, heartsRemaining);
    }

    /**
     * Fired when a player reaches 0 hearts and is eliminated.
     */
    public void fireElimination(Player player) {
        List<String> cmds = plugin.getPluginConfig2().getOnEliminationCommands();
        runCommands(cmds, player, 0);
    }

    // ── Internal helpers ──────────────────────────────────────────────────────

    private void runCommands(List<String> templates, Player player, int hearts) {
        if (templates == null || templates.isEmpty()) return;

        String worldName = player.getWorld().getName();

        for (String template : templates) {
            String cmd = applyPlaceholders(template, player.getName(), hearts, worldName);
            try {
                plugin.getServer().dispatchCommand(
                        plugin.getServer().getConsoleSender(), cmd);
            } catch (Exception e) {
                plugin.getLogger().warning("Hook command failed [" + cmd + "]: " + e.getMessage());
            }
        }
    }

    private String applyPlaceholders(String template, String playerName, int hearts, String world) {
        return template
                .replace("%player%", playerName)
                .replace("%hearts%", String.valueOf(hearts))
                .replace("%world%",  world);
    }
}
