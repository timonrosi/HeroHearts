package com.herohearts.data;

import com.herohearts.HeroHeartsPlugin;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerDataManager {

    private final HeroHeartsPlugin plugin;
    private final File dataFile;
    private YamlConfiguration yaml;

    private final Map<UUID, Integer> heartMap      = new HashMap<>();
    private final Map<UUID, Boolean> eliminatedMap = new HashMap<>();

    public PlayerDataManager(HeroHeartsPlugin plugin) {
        this.plugin   = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "playerdata.yml");
    }

    // ── Load / Save ──────────────────────────────────────────────────────────

    public void load() {
        if (!dataFile.exists()) {
            plugin.getDataFolder().mkdirs();
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Could not create playerdata.yml: " + e.getMessage());
            }
        }

        yaml = YamlConfiguration.loadConfiguration(dataFile);

        var playersSection = yaml.getConfigurationSection("players");
        if (playersSection == null) return;

        for (String key : playersSection.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                int hearts      = playersSection.getInt(key + ".hearts",
                        plugin.getPluginConfig2().getStartingHearts());
                boolean elim    = playersSection.getBoolean(key + ".eliminated", false);
                heartMap.put(uuid, hearts);
                eliminatedMap.put(uuid, elim);
            } catch (IllegalArgumentException ignored) {
                plugin.getLogger().warning("Invalid UUID in playerdata.yml: " + key);
            }
        }

        plugin.getLogger().info("Loaded data for " + heartMap.size() + " player(s).");
    }

    public void save() {
        yaml = new YamlConfiguration();

        for (Map.Entry<UUID, Integer> entry : heartMap.entrySet()) {
            String path = "players." + entry.getKey();
            yaml.set(path + ".hearts",     entry.getValue());
            yaml.set(path + ".eliminated", eliminatedMap.getOrDefault(entry.getKey(), false));
        }

        try {
            yaml.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Could not save playerdata.yml: " + e.getMessage());
        }
    }

    // ── Hearts ────────────────────────────────────────────────────────────────

    public int getHearts(UUID uuid) {
        return heartMap.getOrDefault(uuid, plugin.getPluginConfig2().getStartingHearts());
    }

    public void setHearts(UUID uuid, int hearts) {
        heartMap.put(uuid, Math.max(0, hearts));
        save();
    }

    public void addHearts(UUID uuid, int amount) {
        setHearts(uuid, getHearts(uuid) + amount);
    }

    /**
     * Removes {@code amount} hearts. Returns the new heart count.
     */
    public int removeHearts(UUID uuid, int amount) {
        int newHearts = Math.max(0, getHearts(uuid) - amount);
        setHearts(uuid, newHearts);
        return newHearts;
    }

    // ── Elimination ───────────────────────────────────────────────────────────

    public boolean isEliminated(UUID uuid) {
        return eliminatedMap.getOrDefault(uuid, false);
    }

    public void setEliminated(UUID uuid, boolean eliminated) {
        eliminatedMap.put(uuid, eliminated);
        save();
    }

    /**
     * Fully resets a player: restores starting hearts and clears elimination.
     */
    public void reset(UUID uuid) {
        heartMap.put(uuid, plugin.getPluginConfig2().getStartingHearts());
        eliminatedMap.put(uuid, false);
        save();
    }

    /**
     * Initialises a player if they have no stored data yet.
     */
    public void initIfAbsent(UUID uuid) {
        heartMap.putIfAbsent(uuid, plugin.getPluginConfig2().getStartingHearts());
        eliminatedMap.putIfAbsent(uuid, false);
    }
}
