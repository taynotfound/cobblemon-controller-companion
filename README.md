![Pokemon Controller Companion](docs/images/banner.png)

# Pokemon Controller Companion

A small client add-on for **Cobblemon** on NeoForge 1.21.1 that makes the game fully playable with a
controller through **Controlify**. Built for a handheld (ROG Ally), works with any gamepad.
It does not modify Cobblemon or any other mod's jar.

It also carries two crash guards and a few fixes for mods often played with Cobblemon
(Legendary Monuments, Radical Cobblemon Trainers): see [Changes](#changes).

## Requirements

| | Version tested |
| --- | --- |
| Minecraft | 1.21.1 |
| NeoForge | 21.1.x |
| Cobblemon | 1.8.4 |
| Controlify | 3.0.1 |

Optional, supported when present: Legendary Monuments 8.2, Radical Cobblemon Trainers, Traveler's
Backpack, Xaero's World Map / Minimap, Patchouli (Cobblepedia).

## Install

Download `pokemon_controls-<version>.jar` from [Releases](../../releases) and put it in your
instance's `mods` folder. Open the help screen from the pause menu ("Controller buttons") to see
every button. Settings: `config/pokemon_controls.json` or Mods > Pokemon Controller Companion > Config.

## Screenshots

![What it adds](docs/images/features.png)

![Cobblemon on a controller](docs/images/controls.png)

![The "Controller buttons" help screen](docs/images/help.png)

The help screen image is a render of the mod's own screen, not an in-game capture.

## Features

* Controlify bindings (Controls > "Pokémon"): send out (X), party & summary (B), party prev/next
  (D-pad left/down), hide party, backpack, drop one item, controller help. They press Cobblemon's own
  key mappings by name each tick (hold + one click).
* Controller cursor (virtual mouse) in Cobblemon's mouse-only screens: battle, PC, Pokédex, PokéNav,
  summary, starter pick, trade, interact wheel, dialogues, RCT trainer card, Legendary Monuments.
* Riding: Cobblemon's horse/dolphin/rocket sprint and boost read the keyboard "forward" key, which
  Controlify never presses. While riding a Pokémon, stick forward also holds that key.
* Help screen listing live bindings: on join (once per session, toggle), chat hint, pause menu
  button, wheel menu entry, mods list Config button. Settings in config/pokemon_controls.json.

Hardcoded keys Cobblemon still has (not needed with the cursor): PokéNav arrows/WASD/Space,
Summary Esc/Enter, PC Shift-click (= Y with the cursor).

## Build

`python3 build.py` compiles against the jars of a Prism Launcher instance (default name "Pokemon",
`--instance NAME` for another) with a Java 21 JDK, no Gradle or downloads. `--install` copies the jar
into that instance and moves older versions to `backup/`.
Suggested Controlify setup (what the author uses): swap hands, pick block, drop and change perspective
unbound and put in the wheel menu, wheel menu on View.

Key names in Cobblemon texts ("Check out the starters! Press the "M" key", "Press R to battle",
party/battle hints): mixins on CurrentKeyAccessorKt.boundKey + InputConstants.Key.getDisplayName
swap the key name for a live text that shows the controller button while a controller is in use
(resolved at draw time, so texts Cobblemon built at start-up switch too).

## Changes

### 1.0.2 (2026-12-11)

* Trainer / gym wins crashed the world: Legendary Monuments' `battle_victory` scripts call
  `q.player.set_npc_variable(t.loser.npc, ...)` for every beaten NPC, but RCT trainers have no
  Cobblemon NPC, so the script threw, and Cobblemon's `PokemonBattle.stop()` then crashed the server
  ("Cannot read property 'write' of undefined"). `CallbackGuardMixin` skips a callback script that
  throws (logged once); `BattleStopGuardMixin` lets `stop()` finish if Showdown already closed the battle.
* Arc Phone (Legendary Tracking, Quests) drop-down lists did not scroll: they do `offset -= (int) amount`
  and Controlify's stick scrolling sends fractions. `Phone*ScrollMixin` + `ScrollSteps` turn it into whole rows.
* Party screen reopening after B closed it: a button now only fires after it was seen released in game.
* Cursor also in Xaero's world map and waypoint list, Patchouli books, backpack tools screen.

## License

MIT, see [LICENSE](LICENSE). Not affiliated with the Cobblemon, Controlify or Legendary Monuments teams.
