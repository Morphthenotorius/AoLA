# Adventures of Lil Akber

A top-down desktop maze adventure built with Java and libGDX. Pick your character, explore a dungeon or space station, collect keys and coins, and find your way past traps and enemies to the exit.

## Story

Akber was an ordinary student until one evening, while exercising, he was abducted by aliens and taken to an orbital station. After becoming the subject of their experiments, he escapes and discovers the Hypertrix, a device that lets him transform into powerful alien forms.

As Akber fights through the station and its corridors, he uncovers a secret: his captors are connected to beings from ancient Britain. Skeletons and ghosts haunt their facilities, while iron knights and arcane mages guard their secrets. With the Hypertrix and his newfound abilities, Akber makes his way past them in search of an escape.

In the station corridors, Akber destroys a console to break free. The explosion sends him back through time, and he crash-lands in ancient Britain. Surrounded by the forces behind the mystery, he must find his way through the old kingdom and escape.

## Requirements

- JDK 21, as configured for the Gradle daemon
- A desktop environment with OpenGL support
- Internet access for the first Gradle dependency download

The repository includes Gradle Wrapper 9.8.0. The project targets Java 8 bytecode and uses libGDX 1.14.2 and LWJGL 3.4.3. Check the course's required versions with the teaching team before submission.

## Build and run

From the project directory on Linux or macOS:

```bash
./gradlew build
./gradlew lwjgl3:run
```

The desktop run task uses `assets/` as its working directory. The current repository includes the Unix `gradlew` script but does not include `gradlew.bat`; a Windows wrapper script must be added before using the wrapper directly on Windows.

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

1. Choose **Start**, browse the character selector, and select a character.
2. Choose a level. **Play** starts a level, or **Continue** restores its saved progress when available. **New Game** clears that level's saved progress.
3. Find keys to open their matching doors, collect coins, avoid traps and enemies, and reach the exit with a key. Enemy spawn markers randomly choose among Skeleton, Ghost, Iron Knight, and Arcane Mage.

The pause menu contains Resume, Load Map, Settings, Restart, Leaderboard, and Exit to Menu. Restart clears the current level's saved progress. Victory and game-over screens offer replay and a way back to the menu.

### Gameplay

- **Health and stamina:** Enemies and traps damage the player. Sprinting uses stamina; it recovers over time. The game ends when health reaches zero.
- **Keys and doors:** Collect a key to unlock doors with its matching ID. At least one collected key is required to finish a map; keys do not carry to the next stage.
- **Coins and time:** Coins contribute to the score, and the timer records elapsed play time. Both carry between campaign stages.
- **Health potions:** Touch a potion to collect it and restore up to 20 health. Health cannot exceed its maximum; the potion is consumed even when health is already full. Potions are available in all three campaign maps.
- **Enemies:** Skeletons, Ghosts, Iron Knights and Arcane Mages can be encountered while exploring. Attack with the left mouse button and avoid their attacks and the map's traps.

## HUD, leaderboard, and save

The HUD shows health, stamina, three key indicators, coins, elapsed time and a character portrait. The health bar changes colour with health, and portraits change between health states. Collected keys are highlighted; an arrow points toward the current exit.

The leaderboard shows one best result for a complete three-map campaign. A result is recorded after completing all three maps in order: more coins rank first, and a shorter total time breaks a score tie. Previous per-map records remain stored but are not used as campaign results.

The current save stores progress per map: player position and health, coins, elapsed time, collected key IDs, character selection, and enemy types, positions and health. It saves when using **Exit to Menu** or **Load Map** from pause. Finish or lose the level to clear that level's save. Saving on direct window close is not implemented. Coin placements/visibility, trap phases, enemy behaviour state and an active Akber V transformation or cooldown are not restored exactly. Enemy patrol points are recreated at their saved positions. New Game and Restart clear the selected map's progress. Old saves for removed character forms fall back to Akber V.

## Characters and Hypertrix

Choose Akber V or an individual form for testing. The selectable forms are Alpha Alien, Embercore, Fangrage, Rushclaw and Howlstrike. Akber V uses **B** to begin an activation animation and selects an available form randomly. A form lasts 15 seconds, followed by an 8-second recharge. The lower-left ring indicates the transformation or recharge state. Sound effects play when activation begins, shortly before the form expires, and when the Hypertrix is ready again.

## Settings

Music volume can be adjusted with a slider from the main or pause menu; setting it to zero mutes the music. Sound effects and fog of war can be toggled on or off. Settings and progress are stored locally with libGDX Preferences. Fog is off by default and reveals the area around the player when enabled. Custom key bindings are not currently available.

The menu screens use an animated space background, with drifting clouds and an astronaut moving beside a tethered spacecraft.

## Maps

The campaign uses `STATION.properties`, `CORRIDORS.properties`, and `BRITAIN.properties` in that order. Complete each map to unlock and enter the next one. Health, coins, and elapsed time carry between stages; keys are specific to each map. Unlocked maps may also be selected separately, but only a run started on the first map can be recorded as a complete campaign result.

### Map format

Maps are `.properties` files in `assets/maps/`, loaded by `PropertiesMapLoader`. They use the project's layer-based format, rather than a simple `x,y=value` grid. `meta.width`, `meta.height`, `meta.tilewidth` and `meta.tileheight` describe the grid; tileset entries reference image definitions in `assets/maps/shared/tilesets.properties`.

Tile layers use numbered rows. Comma-separated tile IDs describe cells from left to right; `0` is an empty cell and `*` repeats a tile ID. For example:

```properties
layer.0=ground;tiles;true;1.0;0.0;0.0
layer.0.row.0=0*4,1*3,0*2
```

Object layers contain numbered objects with a name, position, dimensions, tile ID and typed attributes such as `keyId=i:2` or `type=s:HealthPotion`. Layer and object numbers must be consecutive, starting at zero. See the existing maps for working examples of spawn, exit, key, door, trap, enemy and potion entries.

The selector attempts to load a selected map and checks for an exit. A missing player spawn falls back to a default position; the loader does not verify that the exit is reachable. The exit arrow targets one exit rather than selecting the nearest of several. Compatibility with other `.properties` map formats is not implemented.

## Project structure

- `core/src/main/java/AoLA/game/screens/` — menus, level selection, gameplay and result screens
- `core/src/main/java/AoLA/game/HUD/` — health, keys, coin counter and timer
- `core/src/main/java/AoLA/game/entities/` — player, enemies and character forms
- `core/src/main/java/AoLA/game/world/` — properties map loading and door animation
- `core/src/main/java/AoLA/game/managers/` and `rules/` — collisions, game rules, saves and leaderboard
- `core/src/main/java/AoLA/game/graphics/` — sound management
- `lwjgl3/` — desktop launcher
- `assets/` — maps, sprites, fonts and audio

## Team

The work was collaborative; the responsibilities below describe the project's main areas, not an exclusive account of every contribution.

| Member | Main contribution |
| --- | --- |
| Faig0| Built and loaded maze levels, including the orbital station, and worked on map objects and doors. |
| morphthenotorius | Developed player movement, enemies and combat; integrated character sprites and animations. |
| Kanan  | Worked on collisions, key and door rules, enemy spawning and gameplay integration. |
| Aydın | Worked on rendering, camera and window behaviour, and the music and sound-effects system. |
| mnmdzad | Built screens and HUD, character selection and sprite work, settings, leaderboard, save integration and project documentation. |

## Dependencies and acknowledgements

The core module uses libGDX and its FreeType extension. Desktop uses the libGDX LWJGL3 backend and desktop natives. Gradle plugins include Foojay Resolver and Construo; optional GraalVM support is disabled by default. See the Gradle files for exact dependencies.

### Artwork and assets

- Some images and artwork were generated with ChatGPT.
- The project also uses assets sourced from [itch.io](https://itch.io/). Individual asset creators and license terms should be credited alongside their packs.
- Additional artwork uses the [N3XUS Starter](https://n3xus.dev/) pack. Review its license and attribution/distribution requirements before publishing.
