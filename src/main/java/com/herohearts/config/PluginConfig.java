package com.herohearts.config;

import com.herohearts.HeroHeartsPlugin;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.List;

public class PluginConfig {

    private final HeroHeartsPlugin plugin;

    public PluginConfig(HeroHeartsPlugin plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        plugin.reloadConfig();
    }

    public int getStartingHearts() {
        return plugin.getConfig().getInt("starting-hearts", 5);
    }

    public String getGameWorld() {
        return plugin.getConfig().getString("game-world", "world");
    }

    public void setGameWorld(String worldName) {
        plugin.getConfig().set("game-world", worldName);
        plugin.saveConfig();
    }

    public String getLobbyWorld() {
        return plugin.getConfig().getString("lobby-world", "world_lobby");
    }

    public void setLobbyWorld(String worldName) {
        plugin.getConfig().set("lobby-world", worldName);
        plugin.saveConfig();
    }

    /**
     * Returns the configured lobby spawn, or null if the world doesn't exist yet
     * (caller should fall back to world spawn).
     */
    public Location getLobbySpawn() {
        World world = plugin.getServer().getWorld(getLobbyWorld());
        if (world == null) return null;

        var section = plugin.getConfig().getConfigurationSection("lobby-spawn");
        if (section == null) return world.getSpawnLocation();

        double x   = section.getDouble("x",   0.5);
        double y   = section.getDouble("y",   64.0);
        double z   = section.getDouble("z",   0.5);
        float  yaw = (float) section.getDouble("yaw",   0.0);
        float  pitch = (float) section.getDouble("pitch", 0.0);

        return new Location(world, x, y, z, yaw, pitch);
    }

    public List<String> getOnHeartLossCommands() {
        return plugin.getConfig().getStringList("onHeartLoss");
    }

    public List<String> getOnDeathCommands() {
        return plugin.getConfig().getStringList("onDeath");
    }

    public List<String> getOnEliminationCommands() {
        return plugin.getConfig().getStringList("onElimination");
    }
}
