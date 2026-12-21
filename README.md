# Adventures of Lil Akber

A top-down desktop maze adventure built with Java and libGDX. Choose your character, explore dungeons and a space station, collect keys and coins, avoid traps and enemies, and find your way to the exit.

**Official YouTube channel:** [Adventures of Lil Akber](https://www.youtube.com/channel/UClRvbVGIsHT_L30II9WBlLw)
**Gameplay demo:** [Watch the video](https://youtu.be/8-G8sVo2WdE)

## Story

Akber was an ordinary student until one evening, while exercising, he was abducted by aliens and taken to an orbital station. After becoming the subject of their experiments, he escapes and discovers the Hypertrix, a device that allows him to transform into powerful alien forms.

As Akber explores the station and its corridors, he uncovers a secret: his captors are connected to mysterious beings from ancient Britain. Skeletons and ghosts haunt their facilities, while iron knights and arcane mages guard their secrets. With the Hypertrix and his newfound abilities, Akber fights his way toward freedom.

During his escape, Akber destroys a console in the station corridors. The resulting explosion sends him back through time, where he crash-lands in ancient Britain. Surrounded by the forces behind the mystery, he must navigate the old kingdom and find a way to escape.

## Requirements

- JDK 21
- A desktop environment with OpenGL support
- Internet access for the initial Gradle dependency download

## Build and run

From the project directory on Linux or macOS:

```bash
./gradlew build
./gradlew lwjgl3:run
```

## Controls

| Input | Action |
| --- | --- |
| W, A, S, D or arrow keys | Move |
| Left mouse button | Attack or select a menu item |
| Escape | Pause or resume |
| B | Activate Akber V's Hypertrix |
| F11 | Toggle fullscreen |
| Shift + movement keys | Sprint |

## Start an adventure

1. Select **Start** to open the character selector and choose your character.
2. Choose a level. **Play** starts a new level, while **Continue** restores saved progress when available. **New Game** clears the selected level's saved progress.
3. Explore the map, collect keys and coins, avoid traps and enemies, and reach the exit with at least one key. Enemy spawn markers randomly select between Skeletons, Ghosts, Iron Knights, and Arcane Mages.

The pause menu provides **Resume**, **Load Map**, **Settings**, **Restart**, **Leaderboard**, and **Exit to Menu** options. Restart clears the current level's saved progress. Victory and game-over screens offer replay options and a return to the menu.

### Gameplay

- **Health and stamina:** Enemies and traps damage the player. Sprinting consumes stamina, which regenerates over time. The game ends when health reaches zero.
- **Keys and doors:** Collect keys to unlock matching doors. At least one key is required to complete a map. Keys do not carry over between stages.
- **Coins and time:** Coins contribute to the score, while the timer tracks elapsed play time. Both carry over between campaign stages.
- **Health potions:** Collect potions to restore up to 20 health. Health cannot exceed its maximum.
- **Enemies:** Encounter Skeletons, Ghosts, Iron Knights, and Arcane Mages. Attack using the left mouse button and avoid enemy attacks and traps.

## HUD, leaderboard, and save

The HUD displays health, stamina, keys, coins, elapsed time, and the selected character's portrait. An arrow points toward the current exit.

The leaderboard records the best result for a completed three-map campaign. Higher coin totals rank first, with shorter completion times breaking ties.

Game progress is saved locally, including player position, health, coins, elapsed time, collected keys, character selection, and enemy data. Some temporary gameplay states are not restored when loading a save. Progress is saved when selecting **Exit to Menu** or **Load Map** from the pause menu.

## Characters and Hypertrix

Players can select Akber V or choose an individual alien form for testing. The available forms are Alpha Alien, Embercore, Fangrage, Rushclaw, and Howlstrike.

Akber V uses **B** to activate the Hypertrix, which randomly selects an available form. Each transformation lasts 15 seconds, followed by an 8-second recharge period. A ring in the lower-left corner indicates the transformation and recharge status. Sound effects accompany activation, the final moments of a transformation, and the Hypertrix becoming ready again.

## Settings

Music volume can be adjusted from the main or pause menu. Sound effects and fog of war can be toggled on or off. Settings and progress are stored locally using libGDX Preferences. Fog of war is disabled by default and reveals the area around the player when enabled.

The menu screens feature an animated space background with drifting clouds and an astronaut beside a tethered spacecraft.

## Maps

The campaign consists of three maps, played in the following order: `STATION.properties`, `CORRIDORS.properties`, and `BRITAIN.properties`. Completing each map unlocks the next one. Health, coins, and elapsed time carry over between stages, while keys are specific to each map.

Unlocked maps can also be selected individually, but only a campaign started from the first map counts as a complete campaign result.

### Map formats

Maps are `.properties` files in `assets/maps/`. `MapLoader` supports two formats:

- **Layered maps:** The campaign maps specify `format.version=2`, grid dimensions, tilesets and numbered layers. Tile rows contain comma-separated IDs, where `0` is empty and `*` repeats an ID. Object layers define spawns, exits, keys, doors, traps, enemies and potions. See `STATION.properties` for a complete example. Layer and object numbers must be consecutive and start at zero; texture definitions are in `assets/maps/shared/tilesets.properties`.
- **Coordinate maps:** Unversioned files contain one `x,y=type` entry per line, using non-negative integer coordinates. Types are `0` (free), `1` (wall), `2` (entry), `3` (exit), `4` (trap) and `5` (enemy). Lines beginning with `#` or `!` and blank lines are ignored. Missing coordinates within the map bounds are treated as free cells. See `coordinate-test.properties` for an example.

Coordinate maps must contain exactly one entry and at least one exit on the bounding rectangle's border; at least one exit must be reachable from the entry. Duplicate coordinates, malformed values and types outside 0–5 are rejected. The game generates a key on a reachable free cell, falling back to the entry if no suitable free cell exists. These checks do not guarantee that hazards are survivable. Layered-map validation is separate and does not check path reachability.

Coordinate-map example:

```properties
0,0=2
1,0=0
2,0=3
```

### Tests

Run `./gradlew build` to compile the project and execute the JUnit tests. The tests cover coordinate-map parsing and validation, game rules, stamina and traps. Automated tests do not replace checking the full campaign, UI, audio and save/load in the running game.

## Project structure

- `core/src/main/java/AoLA/game/screens/` — menus, level selection, gameplay, and result screens
- `core/src/main/java/AoLA/game/HUD/` — health, keys, coin counter, and timer
- `core/src/main/java/AoLA/game/entities/` — player, enemies, and character forms
- `core/src/main/java/AoLA/game/world/` — properties map loading and door animation
- `core/src/main/java/AoLA/game/managers/` and `rules/` — collisions, game rules, saves, and leaderboard
- `core/src/main/java/AoLA/game/graphics/` — sound management
- `lwjgl3/` — desktop launcher
- `assets/` — maps, sprites, fonts, and audio

## Team

The project was developed collaboratively. The responsibilities below describe each member's main areas of contribution and are not an exclusive account of every contribution.

| Member | Main contribution |
| --- | --- |
| Faig0 | Built and loaded maze levels, including the orbital station, and worked on map objects and doors. |
| morphthenotorius | Developed player movement, enemies, and combat; integrated character sprites and animations. |
| Kanan | Worked on collisions, key and door rules, enemy spawning, and gameplay integration. |
| Aydın | Worked on rendering, camera and window behaviour, and the music and sound-effects system. |
| mnmdzad | Developed screens and HUD, character selection and sprite work, settings, leaderboard, save integration, and project documentation. |

## Dependencies and acknowledgements

The core module uses libGDX and its FreeType extension. The desktop module uses the libGDX LWJGL3 backend and desktop natives. Gradle plugins include Foojay Resolver and Construo, with optional GraalVM support disabled by default. See the Gradle files for the complete dependency configuration.

### Artwork and assets

- Some images and artwork were generated using ChatGPT.
- The project uses additional assets sourced from [itch.io](https://itch.io/).
- Art by N3XUS - n3xus.dev: [N3XUS Starter](https://samura133.itch.io/n3xus-starter-free).
- The menu font is [Press Start 2P](https://github.com/google/fonts/tree/main/ofl/pressstart2p) by CodeMan38 (Cody Boisclair), licensed under the [SIL Open Font License 1.1](assets/fonts/PressStart2P-OFL.txt).
- The individual creators and license terms for other itch.io assets and audio still need to be confirmed before distribution.
