# SeedLens

SeedLens is a client-side mod for Minecraft Java Edition that combines a minimap and a full-screen world map with seed-based biome and structure predictions, live player tracking, and custom waypoints.

## Map previews

These images were generated from the mod's renderer with a test seed and sample waypoints. The headless preview harness uses Java2D for text and controls, so fonts and spacing can differ in Minecraft.

![World map with biome colors, waypoints and structure controls](docs/world-map.png)

![Circular minimap with coordinates, biome and nearest waypoint](docs/minimap.png)

## Installation

1. Install Fabric Loader 0.18 or later and Fabric API for Minecraft **1.21.11**. This build requires **Windows x64 and Java 21**.
2. Download the matching [release JAR](https://github.com/bolduiartem-glitch/SeedLens/releases) and place it in your profile's `mods` folder. Keep only one version of SeedLens installed.
3. Enter a world, press **M** or **J**, and select **Seed**. Enter a signed 64-bit seed. Give it a name to find it under **Saved worlds**. SeedLens can also receive a seed from an optional compatible SeedCrackerX installation.

## Controls

- Drag to pan and scroll to zoom. Right-click the map to add a waypoint. Open **Pins** to manage saved waypoints.
- Select a biome to highlight it, or open **Structures** to filter map markers. Switch between the Overworld, Nether, and End with the dimension button.
- **Terrain** draws the surface of loaded chunks. Beyond those chunks, predictions assume default world generation. Older chunks, datapacks, and server settings can change the results.
- The minimap follows the player using game coordinates. No F3 overlay or external window is required.

Settings, seeds and waypoints are stored locally under `config/seedlens`. Back up this folder when moving between profiles. Respect your server's rules.

## Building for 1.21.11

Use PowerShell 7, Git, JDK 21, Zig 0.13.0 and a local Fabric profile that has launched at least once with Fabric API installed. Supply a SeedCrackerX 2.15.6 JAR as a compile-time API dependency. It is not bundled in the release.

```powershell
./build.ps1 -GameDir 'C:\Minecraft\game' -Jdk 'C:\Java\jdk-21' -Zig 'C:\Zig\zig.exe' -SeedCrackerApiJar 'C:\deps\seedcrackerX-2.15.6.jar'
```

Use `-Libraries` if the launcher libraries are stored outside the game directory. Use `-ApiJar` to specify a Fabric API JAR explicitly. The script compiles against the local intermediary client, builds the native library, runs the checks, and prints the SHA-256 of the JAR in `dist`. Tests cover seed history, input, API integration, surface rendering, and all three dimensions. In-game verification is separate.

## Dependencies

Predictions use [Cubiomes](https://github.com/Cubitect/cubiomes) with changes from [SeedForge](https://github.com/fwsoapy/seedforge). Their MIT license notices are included. Public releases use SeedLens's own structure symbols. Game files, other mods, private settings and third-party icon packs are excluded.

