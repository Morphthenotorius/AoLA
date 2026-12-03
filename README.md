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
| Left mouse click | Attack in the direction Akber is facing |
| Escape | Pause or resume |
| F11 | Toggle fullscreen |
| Left mouse click | Select menu items |
| B | Transform when playing as Akber10 |

Choose **Start**, use the left and right arrows to select a character, then choose a map and select **Play** or **Continue**. The pause menu also offers map selection, settings, restart, leaderboard, and a return to the main menu.

## Gameplay

- Collect keys to unlock matching doors.
- Enemy spawn markers select random enemies by default.
- Collect coins for score. The HUD shows health, key count, coins, elapsed time, and a character portrait. The portrait changes when health reaches 50% and 20%.
- The exit arrow points towards the map's exit. Victory and game-over screens offer replay and return to the menu.
- The leaderboard stores the best coin score and its time between runs.

## Characters and Hypertrix

Choose Classic Akber, Akber10, or an individual form for testing. The forms are Alpha Alien, Embercore, Titanor, Fangrage, Shadeveil, Shockcharge, Prismguard, Rushclaw, Howlstrike, and Frostveil. While playing Akber10, press **B** to start the activation animation; an available form is selected randomly. The form lasts 15 seconds, followed by an 8-second recharge. The lower-left Hypertrix ring is green when ready, decreases during a transformation, and fills red while recharging.

## Settings

The settings screen is available from the main and pause menus. Music, sound effects, and fog of war can be toggled individually. Preferences are saved locally through libGDX; there is currently no custom key-binding configuration file. Fog of war is off by default and reveals the area around the player when enabled.

## Maps

- **Maze** and **Faig** are dungeon levels.

Editable Tiled maps live in `assets/maps`. The level selector searches this directory for `.tmx` files and checks whether the selected map can be loaded and has a player spawn and exit. Referenced tilesets and images must also be present. There is currently no system file chooser.

## Project structure

- `core/` — gameplay, screens, HUD, and save logic
- `lwjgl3/` — desktop launcher
- `assets/` — maps, sprites, fonts, and audio

## Dependencies

The core module uses libGDX and its FreeType extension. The desktop module uses the libGDX LWJGL3 backend and desktop natives. Gradle plugins include Foojay Resolver and Construo. Optional GraalVM support is disabled by default. See the Gradle files for versions and platform dependencies.

## Known limitations

- The current selector loads TMX files. The course's `.properties` map format is not implemented.
- Map validation checks only part of the required map structure and does not verify that the exit is reachable.
- The exit arrow uses one exit position. The game does not yet choose the nearest of multiple exits.
- Collected keys are saved per map. Restart clears that map’s progress.
- Enemy patrol endpoints currently coincide at spawn. Arcane Mage and Iron Knight use the new four-direction attack and hurt sprite sheets.
- Window-position warnings can appear on Wayland when switching fullscreen.
- The course brief specifies different Gradle and libGDX versions. Confirm the required versions with the course staff.

## Team credits

| Team member | Contributions |
| --- | --- |
| Faiq (`Faig0`) | Level design, maps, and level loading |
| Məhəmməd (`morphthenotorius`) | Player controls, enemy gameplay, and code integration for character sprites and animations |
| Kənan (`KenanAsgarli`) | Collision detection and game rules |
| Aydın | Rendering, camera, and window resizing |
| Əkbər (`mnmdzad`) | **Character Designer & Sprite Artist.** Character concepts, sprite creation, and animation direction. Also contributed screens, HUD, and documentation. |

## Art and asset credits

- **Sprite creation assistance** — Google Gemini.
- **Additional artwork** — [N3XUS](https://n3xus.dev/). The N3XUS Starter license requires credit and restricts uploading the asset files to public repositories.

Check the licenses and attribution requirements for the other artwork, fonts, and audio before distribution.
