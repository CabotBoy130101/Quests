## Commands

| Command | Description |
|---|---|
| `/quest` | Shows help |
| `/quest list` | Shows every available quest, grouped by category |
| `/quest active` | Shows only your activated quests, with progress |
| `/quest activate <name>` | Activates a quest (tab-completes) |
| `/quest deactivate <name>` | Stops tracking a quest (tab-completes) |
| `/quest info <name>` | Shows full quest details (tab-completes) |
| `/quest debug` | Toggles debug logging to console (OP) - use this to troubleshoot |
| `/quest reload` | Reloads quest files without restarting (OP) |

## Default quests

**Decimation Zombies**

Kill 20 Infected, 10 Infected Crawler, 10 Infected Dog,
5 Bloater, 10 Frail, 5 Gawker, 1 Hulk

**Decimation Humans**

Kill 5 Bandit, 3 Soldier, 3 Hazmat, 1 Mech.

**PvP**

Kill 5 players, Kill 15 players.

**Drug Production**

Produce 5 Meth, 5 Cocaine, package 10 Meth,
Package 10 Cocaine, Craft/Find 5 Morphine Syringes.

**Decimation Resources** - Collect 10 Duct Tape, 10 WD-40, 5 Computer
CPU, 5 Propane Tanks. (No Bottle Cap collection quest - see above.)

**Requiem Gear** - Collect an AS-Val, AA-12, Barrett 50cal, 5 AKM
Magazines, Juggernaut Helmet, Special Operations Chestplate, Marshal
Night Vision Goggles.

## Quest file format

```yml
quests:
  
  Zombie:                          # internal id, sequential per category, never shown to players
    description: "Free text description"
    type: KILL_ENTITY               # KILL_ENTITY, COLLECT_ITEM, or KILL_PLAYER
    target: Infected                 # not needed for KILL_PLAYER
    target-display-name: Infected    # used to auto-build "Kill 20 Infected" as the quest name
    amount: 20
    category: decimation_zombies
    reward-item: ItemBottlecap       # optional: real item id, added to inventory
    reward-item-amount: 15
    reward-caps: 25                  # optional: Bottle Caps credited directly via CapsBridge
    reward-commands:                 # optional: any OTHER console commands, %player% placeholder
      - "eco give %player% 10"       # this is an example
```
The `name` field is optional but u can still add it, the quest's
display name is generated automatically from the objective.

Wherever a quest's name is shown to players (`/quest list`, `/quest
active`, `/quest info`), a `(N caps)` tag is appended automatically
next to the name if `reward-caps` is set - no extra config needed.