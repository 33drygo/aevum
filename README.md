![Header](https://assets.drygo.dev/uploads/aevum/modrinth/header-new.jpg)

<div align="center">

[![Available in Modrinth](https://assets.drygo.dev/uploads/aevum/modrinth/badge-modrinth-1.png)](https://modrinth.com/plugin/aevum-was-taken)
[![Available for Jitpack](https://assets.drygo.dev/uploads/aevum/modrinth/badge-jitpack-1.png)](https://wiki.drygo.dev/aevum/en/api/aevum-api)
<br/>
[![Supports PlaceholderAPI](https://assets.drygo.dev/uploads/aevum/modrinth/badge-papi-1.png)](https://modrinth.com/plugin/placeholderapi)
[![Supports Stella](https://assets.drygo.dev/uploads/aevum/modrinth/badge-stella-1.png)](https://modrinth.com/plugin/stella-was-taken)

</div>

# Aevum ⏳

A timer & stopwatch toolkit for **Paper / Spigot** servers. Create countdowns and
clocks that are **global**, **per-player**, or **per-team**, record named
**checkpoints**, and drive rewards from a simple condition/action config. Every
instance and mark is persisted to JSON and restored on restart.

> **Requires Minecraft 1.20.1** and **Java 17**. Team scope additionally needs the
> [Stella](https://wiki.drygo.dev/stella) plugin; placeholders need PlaceholderAPI.

---

## Features

- **Timers & stopwatches** — countdowns that fire on end, or clocks that count up.
- **Scopes** — one **global** instance, one **per player**, or one **per team**
  (owners resolved through Stella).
- **Flexible targeting** — act on a single player/team, on `@all` at once, or — when
  run by a player — on their own instance by default.
- **Checkpoints (marks)** — record named marks with both the elapsed/remaining time
  and the wall-clock timestamp; list, overwrite, or clear them.
- **JSON persistence** — every instance and mark is saved on shutdown and restored on
  startup; downtime is not counted (the frozen value is preserved).
- **Action engine** — run `console` / `player` / `message` / `broadcast` actions on
  tick, on end, or on a mark, gated by `%placeholder% OP value` conditions
  (including `%divisible_by_<n>%` for interval rewards).
- **Full tab-completion** — names, scopes (`global/player/team`) and targets
  (`@all`, players, teams).
- **Quality-of-life** — `list`, per-instance `status`, `marks`, sane errors instead of
  false successes.
- **Configurable** — restyle every message in `messages.yml`; edit actions in
  `config.yml`; reload live.
- **Placeholders & a developer API** — show times anywhere, or drive Aevum from your
  own plugin via events and `AevumAPI`.

## Installation

1. Download `Aevum-x.y.z.jar` (from releases or build it yourself).
2. Drop it into your server's `plugins/` folder.
3. Start the server on **Paper 1.20.1** running **Java 17**.
4. *(Optional)* install **Stella** for team-scoped timers and **PlaceholderAPI** for placeholders.

## Commands

Everything lives under `/aevum`. `<type>` is `timer` or `stopwatch`.

| Command | Description |
| --- | --- |
| `/aevum timer create <name> <time> [scope] [target]` | Create a countdown timer |
| `/aevum stopwatch create <name> [scope] [target]` | Create a stopwatch |
| `/aevum <type> add\|remove\|set <name> <time> [target]` | Adjust the time |
| `/aevum <type> status <name> [target]` | Show time and state |
| `/aevum <type> pause\|resume <name> [target]` | Pause or resume |
| `/aevum stopwatch reset <name> [target]` | Reset a stopwatch to zero |
| `/aevum <type> mark <name> <label> [target]` | Record a checkpoint |
| `/aevum <type> marks <name> [target]` | List checkpoints |
| `/aevum <type> unmark <name> <label\|*> [target]` | Remove a checkpoint (`*` = all) |
| `/aevum <type> list` | List all timers / stopwatches |
| `/aevum <type> delete <name> [target]` | Remove an instance |
| `/aevum help [page]` | Show the command list |
| `/aevum reload` | Reload config & messages |

**Scopes:** `global` (default), `player`, `team`. **Targets:** a player name, a team id,
or `@all`; omit it to act on your own instance. **Time:** `90`, `90s`, `5m`, `1h30m`, `2d`.

## Permissions

| Permission | Default | Grants |
| --- | --- | --- |
| `aevum.admin` | `op` | Everything (inherits the nodes below) |
| `aevum.timer` | `op` | The `/aevum timer` commands |
| `aevum.stopwatch` | `op` | The `/aevum stopwatch` commands |
| `aevum.reload` | `op` | `/aevum reload` |

## Placeholders

Resolve to the viewing player's own instance (or their team's); global timers resolve
for anyone:

```
%aevum_timer_<name>_time%        %aevum_stopwatch_<name>_time%
%aevum_timer_<name>_seconds%     %aevum_stopwatch_<name>_seconds%
%aevum_timer_<name>_status%      %aevum_stopwatch_<name>_status%
%aevum_<type>_<name>_mark_<label>%   (+ _seconds, _at)
```

## Configuration

`config.yml` holds the action engine. Each group runs when **all** its conditions pass;
the audience follows the instance scope (global → everyone, player → the owner, team →
online members):

```yaml
stopwatch:
  actions:
    - id: minute_reward
      conditions:
        - "%player_is_op% == no"
        - "%divisible_by_60% == true"
      actions:
        - "console: give %player% diamond 64"
        - "message: &b&l⭐ A minute passed — have a stack of diamonds!"
```

Context placeholders: `%event%` (`tick`/`end`/`mark`), `%name%`, `%time%`, `%seconds%`,
`%mark%`, `%mark_time%`, `%scope%`, `%owner%`, `%team%`, plus `%divisible_by_<n>%` and any
PlaceholderAPI placeholder (e.g. `%player_is_op%`).

Every player-facing line lives in `messages.yml` and supports `#RRGGBB` hex plus legacy
`&` color codes.

## Developer API

Drive Aevum from your own plugin via `AevumAPI` (instances are addressed by `ScopedId`)
and react to its Bukkit events.

```java
import dev.drygo.aevum.api.AevumAPI;
import dev.drygo.aevum.scope.ScopedId;

// Create instances
AevumAPI.createGlobalTimer("event", 300);                       // global, 5 min
AevumAPI.createTimer(ScopedId.player("event", uuid), 300);      // per player
AevumAPI.createStopwatch(ScopedId.team("raid", "red"));         // per team

// Record a checkpoint (e.g. "time to reach the Nether")
AevumAPI.markStopwatch(ScopedId.player("speedrun", uuid), "nether");
long seconds = AevumAPI.getStopwatchMark(ScopedId.player("speedrun", uuid), "nether");

// Lightweight per-second callbacks (id carries name/scope/owner)
AevumAPI.onTimerTick((id, remaining) -> {
    if (id.name().equals("event") && remaining == 10) {
        Bukkit.broadcastMessage("10 seconds left!");
    }
});
```

Or listen to the events in `dev.drygo.aevum.timer.events` / `…stopwatch.events`:
`TimerStartEvent`, `TimerTickEvent`, `TimerEndEvent`, `TimerMarkEvent`, and the
`Stopwatch*` equivalents — each exposes `getName()`, `getScope()` and `getOwner()`.

Add Aevum as a `compileOnly` dependency and `softdepend` it in your `plugin.yml`:

```gradle
repositories {
    maven { url = 'https://jitpack.io' }
}

dependencies {
    compileOnly "com.github.33drygo:aevum:x.y.z"
}
```

## Building

Requires a **JDK 17** toolchain.

```bash
./gradlew build
```

The shaded jar (ACF relocated) is written to `build/libs/Aevum-<version>.jar`.

---

*Aevum — timers and stopwatches with scopes, checkpoints, and an API.*
