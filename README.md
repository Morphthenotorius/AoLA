# Adventures of Lil Akber

AoLA is a desktop, top-down maze game built with Java and libGDX. Guide Akber through a maze, collect keys, avoid enemies and traps, and reach the exit.

## Requirements

- JDK 21 for the configured Gradle daemon
- A desktop environment with OpenGL support
- Network access for the first Gradle dependency download

The project includes the Gradle 9.8.0 wrapper. It targets Java 8 bytecode and uses libGDX 1.14.2 and LWJGL 3.4.3.

## Build and run

From the project root on Linux or macOS:

```bash
./gradlew build
./gradlew lwjgl3:run
```

On Windows, use `gradlew.bat` in place of `./gradlew`. The desktop run task uses `assets/` as its working directory.

## Controls

| Control | Action |
| --- | --- |
| W, A, S, D or arrow keys | Move |
| Space | Attack in the direction Akber is facing |
| Escape | Pause or resume |
| F11 | Toggle fullscreen |
| Mouse | Select menu items |

Choose **Start**, use **Previous** and **Next** to select a map, then select **Play**. The pause menu also offers map selection, settings, restart, leaderboard, and a return to the main menu.

## Gameplay

- Collect keys to unlock matching doors. A collected key is required to win at the exit.
- Enemies are chosen at random at spawn markers. Contact and attacks can reduce health.
- Collect coins for score. Health, key count, coins, and elapsed time appear in the HUD.
- The exit arrow points towards the map's exit. Victory and game-over screens offer replay and return to the menu.
- The leaderboard stores the best coin score and its time between runs.

## Settings

The settings screen is available from the main and pause menus. Music, sound effects, and fog of war can be toggled individually. Preferences are saved locally through libGDX. Fog of war is off by default and reveals the area around the player when enabled.

## Maps

The level selector lists `.tmx` files in `assets/maps`. The bundled levels are `maze.tmx` and `Faig.tmx`. Maps use the Tiled format and require their referenced tilesets and images.

The current game loader expects a tile layer named `Walls`, an object named `PlayerSpawn`, and an `Exit` rectangle in `triggersObjects`. Keys use a `keyId` property, matching rectangles in `doorsObjects`. Enemy markers are in `enemiesObjects`. Compatible rectangle traps can be placed in `trapsObjects` using the `traps` tileset.

## Project structure

- `core/src/main/java/AoLA/game/screens` contains menus and gameplay screens.
- `core/src/main/java/AoLA/game/HUD` contains the health, key, score, and timer displays.
- `core/src/main/java/AoLA/game/entities` contains the player and enemies.
- `core/src/main/java/AoLA/game/world`, `managers`, and `rules` contain map loading, collision, and game rules.
- `assets` contains maps, textures, fonts, and audio.
- `lwjgl3` contains the desktop launcher.

## Dependencies

The core module uses libGDX and its FreeType extension. The desktop module uses the libGDX LWJGL3 backend and desktop natives. Gradle plugins include Foojay Resolver and Construo. Optional GraalVM support is disabled by default. See the Gradle files for versions and platform dependencies.

## Known limitations

- The current selector loads TMX files. The course's `.properties` map format is not implemented.
- Map validation checks only part of the required map structure and does not verify that the exit is reachable.
- The exit arrow uses one exit position. The game does not yet choose the nearest of multiple exits.
- Full game save/load, configurable controls, and the required event system are not implemented.
- Enemy patrol endpoints currently coincide at spawn. Arcane Mage and Iron Knight use the new four-direction attack and hurt sprite sheets.
- Window-position warnings can appear on Wayland when switching fullscreen.
- The course brief specifies different Gradle and libGDX versions. Confirm the required versions with the course staff.

## Team responsibilities

- Faiq — maps and level loading
- Məhəmməd — player, input, and enemies
- Kənan — collisions and game mechanics
- Aydın — rendering, camera, and resizing
- Əkbər — screens, HUD, and project documentation

## Asset credits

Art by N3XUS - n3xus.dev. The N3XUS Starter license requires credit and restricts uploading the asset files to public repositories. Check the licenses and attribution requirements for the other artwork, fonts, and audio before distribution.
