package com.herohearts;

import com.herohearts.commands.HeartsCommand;
import com.herohearts.config.PluginConfig;
import com.herohearts.data.PlayerDataManager;
import com.herohearts.hooks.CommandHookManager;
import com.herohearts.listeners.PlayerDeathListener;
import com.herohearts.listeners.PlayerJoinListener;
import com.herohearts.listeners.PlayerRespawnListener;
import com.herohearts.listeners.PlayerTeleportListener;
import org.bukkit.plugin.java.JavaPlugin;

public final class HeroHeartsPlugin extends JavaPlugin {

    private PluginConfig pluginConfig;
    private PlayerDataManager dataManager;
    private CommandHookManager hookManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        pluginConfig  = new PluginConfig(this);
        dataManager   = new PlayerDataManager(this);
        hookManager   = new CommandHookManager(this);

        dataManager.load();

        registerListeners();
        registerCommands();

        getLogger().info("HeroHearts enabled — game world: "
                + pluginConfig.getGameWorld()
                + ", lobby world: " + pluginConfig.getLobbyWorld());
    }

    @Override
    public void onDisable() {
        if (dataManager != null) {
            dataManager.save();
        }
        getLogger().info("HeroHearts disabled — player data saved.");
    }

    private void registerListeners() {
        var pm = getServer().getPluginManager();
        pm.registerEvents(new PlayerDeathListener(this),     this);
        pm.registerEvents(new PlayerRespawnListener(this),   this);
        pm.registerEvents(new PlayerJoinListener(this),      this);
        pm.registerEvents(new PlayerTeleportListener(this),  this);
    }

    private void registerCommands() {
        var executor = new HeartsCommand(this);
        var cmd = getCommand("hearts");
        if (cmd != null) {
            cmd.setExecutor(executor);
            cmd.setTabCompleter(executor);
        }
    }

    public PluginConfig getPluginConfig2()   { return pluginConfig; }
    public PlayerDataManager getDataManager() { return dataManager; }
    public CommandHookManager getHookManager() { return hookManager; }
}
