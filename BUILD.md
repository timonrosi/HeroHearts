# HeroHearts — Build & Install Guide

## Requirements

| Tool | Version |
|------|---------|
| Java JDK | 21+ |
| Apache Maven | 3.8+ |
| Paper Server | 1.21.4 |
| Multiverse-Core | 4.x (optional) |

---

## Build the JAR

```bash
cd hero-hearts
mvn clean package -DskipTests
```

The compiled plugin JAR will be at:

```
hero-hearts/target/hero-hearts-1.0.0.jar
```

---

## Install

1. Copy `target/hero-hearts-1.0.0.jar` into your Paper server's `plugins/` folder.
2. (Optional) Add [Multiverse-Core](https://dev.bukkit.org/projects/multiverse-core) to `plugins/` for multi-world support.
3. Start (or restart) your Paper server.
4. The plugin creates `plugins/HeroHearts/config.yml` and `plugins/HeroHearts/playerdata.yml` automatically.

---

## Configuration (`plugins/HeroHearts/config.yml`)

```yaml
starting-hearts: 5        # Hearts given to new / reset players
game-world: world         # Exact folder name of your survival world
lobby-world: world_lobby  # Exact folder name of your lobby world

lobby-spawn:              # Where eliminated players land (optional)
  x: 0.5
  y: 64.0
  z: 0.5
  yaw: 0.0
  pitch: 0.0

onHeartLoss:              # Console commands run when a player loses a heart
  - "say %player% lost a heart! They now have %hearts% remaining."

onDeath: []               # Console commands run on every death

onElimination:            # Console commands run when a player hits 0 hearts
  - "broadcast &c%player% has been eliminated from &e%world%!"
```

### Placeholders

| Placeholder | Replaced with |
|-------------|--------------|
| `%player%`  | Player's name |
| `%hearts%`  | Current heart count |
| `%world%`   | World name at time of event |

---

## Commands (`/hearts`)

| Command | Description |
|---------|-------------|
| `/hearts set <player> <n>` | Set a player's hearts to exactly n |
| `/hearts add <player> <n>` | Add n hearts to a player |
| `/hearts remove <player> <n>` | Remove n hearts from a player |
| `/hearts get <player>` | Show a player's current hearts + elimination status |
| `/hearts reset <player>` | Restore starting hearts and clear elimination flag |
| `/hearts setgameworld <world>` | Change the active game world |
| `/hearts setlobbyworld <world>` | Change the lobby world |
| `/hearts reload` | Reload config.yml without restarting |

All commands require the `herohearts.admin` permission (default: **op**).

---

## Permissions

| Permission | Description | Default |
|------------|-------------|---------|
| `herohearts.admin` | Use all `/hearts` commands | op |
| `herohearts.bypass` | Skip elimination restrictions (enter game world freely) | false |

---

## How It Works

1. A player dies in the **game world** → they lose 1 heart.
2. If hearts > 0 → normal respawn, `onHeartLoss` hook fires.
3. If hearts reach 0 → player is **eliminated**:
   - `onElimination` hook fires.
   - On respawn they are sent to the **lobby world**.
   - Any future attempt to teleport or join in the game world is blocked.
4. An admin can restore a player with `/hearts reset <player>`.

---

## Project Structure

```
hero-hearts/
├── pom.xml
└── src/main/
    ├── java/com/herohearts/
    │   ├── HeroHeartsPlugin.java          ← Main plugin entry point
    │   ├── commands/
    │   │   └── HeartsCommand.java         ← All /hearts subcommands + tab-complete
    │   ├── config/
    │   │   └── PluginConfig.java          ← Config.yml wrapper
    │   ├── data/
    │   │   └── PlayerDataManager.java     ← YAML persistence (playerdata.yml)
    │   ├── hooks/
    │   │   └── CommandHookManager.java    ← onHeartLoss / onDeath / onElimination
    │   └── listeners/
    │       ├── PlayerDeathListener.java   ← Subtract heart on death
    │       ├── PlayerRespawnListener.java ← Redirect eliminated players to lobby
    │       ├── PlayerJoinListener.java    ← Kick eliminated players out on login
    │       └── PlayerTeleportListener.java← Block teleport into game world
    └── resources/
        ├── plugin.yml
        └── config.yml
```
