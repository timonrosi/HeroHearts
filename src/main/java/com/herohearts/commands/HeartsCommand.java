package com.herohearts.commands;

import com.herohearts.HeroHeartsPlugin;
import com.herohearts.data.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class HeartsCommand implements CommandExecutor, TabCompleter {

    private final HeroHeartsPlugin plugin;

    public HeartsCommand(HeroHeartsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender,
                             @NotNull Command command,
                             @NotNull String label,
                             @NotNull String[] args) {

        if (!sender.hasPermission("herohearts.admin")) {
            sender.sendMessage("§cYou do not have permission to use this command.");
            return true;
        }

        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        return switch (args[0].toLowerCase()) {
            case "set"          -> cmdSet(sender, args);
            case "add"          -> cmdAdd(sender, args);
            case "remove"       -> cmdRemove(sender, args);
            case "get"          -> cmdGet(sender, args);
            case "reset"        -> cmdReset(sender, args);
            case "setgameworld" -> cmdSetGameWorld(sender, args);
            case "setlobbyworld"-> cmdSetLobbyWorld(sender, args);
            case "reload"       -> cmdReload(sender);
            case "help"         -> { sendHelp(sender); yield true; }
            default             -> { sendHelp(sender); yield true; }
        };
    }

    // ── /hearts set <player> <amount> ────────────────────────────────────────

    private boolean cmdSet(CommandSender sender, String[] args) {
        if (args.length < 3) return usage(sender, "/hearts set <player> <amount>");

        Player target = resolvePlayer(sender, args[1]);
        if (target == null) return true;

        int amount = parseInt(sender, args[2]);
        if (amount < 0) return true;

        plugin.getDataManager().setHearts(target.getUniqueId(), amount);
        sender.sendMessage("§aSet §e" + target.getName() + "'s §ahearts to §e" + amount + "§a.");
        target.sendMessage("§aYour hearts have been set to §e" + amount + "§a.");
        return true;
    }

    // ── /hearts add <player> <amount> ────────────────────────────────────────

    private boolean cmdAdd(CommandSender sender, String[] args) {
        if (args.length < 3) return usage(sender, "/hearts add <player> <amount>");

        Player target = resolvePlayer(sender, args[1]);
        if (target == null) return true;

        int amount = parseInt(sender, args[2]);
        if (amount < 0) return true;

        PlayerDataManager data = plugin.getDataManager();
        data.addHearts(target.getUniqueId(), amount);
        int newTotal = data.getHearts(target.getUniqueId());

        sender.sendMessage("§aAdded §e" + amount + " §ahearts to §e" + target.getName()
                + "§a. Total: §e" + newTotal);
        target.sendMessage("§aYou gained §e" + amount + " §aheart(s)! Total: §e" + newTotal);
        return true;
    }

    // ── /hearts remove <player> <amount> ─────────────────────────────────────

    private boolean cmdRemove(CommandSender sender, String[] args) {
        if (args.length < 3) return usage(sender, "/hearts remove <player> <amount>");

        Player target = resolvePlayer(sender, args[1]);
        if (target == null) return true;

        int amount = parseInt(sender, args[2]);
        if (amount < 0) return true;

        PlayerDataManager data = plugin.getDataManager();
        int newTotal = data.removeHearts(target.getUniqueId(), amount);

        sender.sendMessage("§cRemoved §e" + amount + " §chearts from §e" + target.getName()
                + "§c. Remaining: §e" + newTotal);
        target.sendMessage("§cYou lost §e" + amount + " §cheart(s)! Remaining: §e" + newTotal);
        return true;
    }

    // ── /hearts get <player> ─────────────────────────────────────────────────

    private boolean cmdGet(CommandSender sender, String[] args) {
        if (args.length < 2) return usage(sender, "/hearts get <player>");

        Player target = resolvePlayer(sender, args[1]);
        if (target == null) return true;

        PlayerDataManager data = plugin.getDataManager();
        int hearts    = data.getHearts(target.getUniqueId());
        boolean elim  = data.isEliminated(target.getUniqueId());

        sender.sendMessage("§e" + target.getName() + "§7: §c" + hearts + " heart(s)"
                + (elim ? " §4[ELIMINATED]" : ""));
        return true;
    }

    // ── /hearts reset <player> ───────────────────────────────────────────────

    private boolean cmdReset(CommandSender sender, String[] args) {
        if (args.length < 2) return usage(sender, "/hearts reset <player>");

        Player target = resolvePlayer(sender, args[1]);
        if (target == null) return true;

        plugin.getDataManager().reset(target.getUniqueId());
        int starting = plugin.getPluginConfig2().getStartingHearts();

        sender.sendMessage("§aReset §e" + target.getName() + "§a. Hearts restored to §e"
                + starting + "§a, elimination cleared.");
        target.sendMessage("§aYour hero status has been reset. Hearts: §e" + starting);
        return true;
    }

    // ── /hearts setgameworld <world> ─────────────────────────────────────────

    private boolean cmdSetGameWorld(CommandSender sender, String[] args) {
        if (args.length < 2) return usage(sender, "/hearts setgameworld <world>");

        String worldName = args[1];
        if (plugin.getServer().getWorld(worldName) == null) {
            sender.sendMessage("§cWorld '§e" + worldName + "§c' is not loaded on this server.");
            return true;
        }

        plugin.getPluginConfig2().setGameWorld(worldName);
        sender.sendMessage("§aGame world set to §e" + worldName + "§a.");
        return true;
    }

    // ── /hearts setlobbyworld <world> ────────────────────────────────────────

    private boolean cmdSetLobbyWorld(CommandSender sender, String[] args) {
        if (args.length < 2) return usage(sender, "/hearts setlobbyworld <world>");

        String worldName = args[1];
        if (plugin.getServer().getWorld(worldName) == null) {
            sender.sendMessage("§cWorld '§e" + worldName + "§c' is not loaded on this server.");
            return true;
        }

        plugin.getPluginConfig2().setLobbyWorld(worldName);
        sender.sendMessage("§aLobby world set to §e" + worldName + "§a.");
        return true;
    }

    // ── /hearts reload ───────────────────────────────────────────────────────

    private boolean cmdReload(CommandSender sender) {
        plugin.getPluginConfig2().reload();
        sender.sendMessage("§aHeroHearts config reloaded.");
        return true;
    }

    // ── Tab completion ────────────────────────────────────────────────────────

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender,
                                                @NotNull Command command,
                                                @NotNull String label,
                                                @NotNull String[] args) {
        if (!sender.hasPermission("herohearts.admin")) return List.of();

        if (args.length == 1) {
            return filter(List.of("set", "add", "remove", "get", "reset",
                    "setgameworld", "setlobbyworld", "reload", "help"), args[0]);
        }

        String sub = args[0].toLowerCase();

        if (args.length == 2) {
            if (List.of("set", "add", "remove", "get", "reset").contains(sub)) {
                return Bukkit.getOnlinePlayers().stream()
                        .map(Player::getName)
                        .filter(n -> n.toLowerCase().startsWith(args[1].toLowerCase()))
                        .collect(Collectors.toList());
            }
            if (sub.equals("setgameworld") || sub.equals("setlobbyworld")) {
                return Bukkit.getWorlds().stream()
                        .map(w -> w.getName())
                        .filter(n -> n.toLowerCase().startsWith(args[1].toLowerCase()))
                        .collect(Collectors.toList());
            }
        }

        if (args.length == 3 && List.of("set", "add", "remove").contains(sub)) {
            return filter(List.of("1", "2", "3", "5", "10"), args[2]);
        }

        return List.of();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(new String[]{
                "§6§l── HeroHearts Commands ──",
                "§e/hearts set <player> <n>      §7— Set hearts",
                "§e/hearts add <player> <n>      §7— Add hearts",
                "§e/hearts remove <player> <n>   §7— Remove hearts",
                "§e/hearts get <player>          §7— Check hearts",
                "§e/hearts reset <player>        §7— Restore & un-eliminate",
                "§e/hearts setgameworld <world>  §7— Set game world",
                "§e/hearts setlobbyworld <world> §7— Set lobby world",
                "§e/hearts reload                §7— Reload config.yml"
        });
    }

    private @Nullable Player resolvePlayer(CommandSender sender, String name) {
        Player target = Bukkit.getPlayer(name);
        if (target == null) {
            sender.sendMessage("§cPlayer '§e" + name + "§c' is not online.");
        }
        return target;
    }

    private int parseInt(CommandSender sender, String raw) {
        try {
            int v = Integer.parseInt(raw);
            if (v < 0) {
                sender.sendMessage("§cAmount must be 0 or greater.");
                return -1;
            }
            return v;
        } catch (NumberFormatException e) {
            sender.sendMessage("§c'§e" + raw + "§c' is not a valid number.");
            return -1;
        }
    }

    private boolean usage(CommandSender sender, String usage) {
        sender.sendMessage("§cUsage: §e" + usage);
        return true;
    }

    private List<String> filter(List<String> options, String prefix) {
        return options.stream()
                .filter(s -> s.toLowerCase().startsWith(prefix.toLowerCase()))
                .collect(Collectors.toList());
    }
}
