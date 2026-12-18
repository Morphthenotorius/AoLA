# Adventures of Lil Akber

A top-down desktop maze adventure built with Java and libGDX. Pick your character, explore a dungeon or space station, collect keys and coins, and find your way past traps and enemies to the exit.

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

On Windows, use `gradlew.bat build` and `gradlew.bat lwjgl3:run`. The desktop run task uses `assets/` as its working directory.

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

The game loads properties maps using its own loader, with tile images referenced through a shared catalog under `assets/maps/`. The selector checks that a map loads and has an exit, but missing player spawn falls back to a default position; it does not verify reachability. The exit arrow targets one exit rather than selecting the nearest of several exits. The properties format and validation should be checked against the course requirements.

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
- Additional artwork uses the [N3XUS Starter](https://n3xus.dev/) pack. Review its license and attribution/distribution requirements before publishing.
