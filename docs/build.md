## Building for 1.21.11

Use PowerShell 7, Git, JDK 21, Zig 0.13.0 and a local Fabric profile that has launched at least once with Fabric API installed. Supply a SeedCrackerX 2.15.6 JAR as a compile-time API dependency. It is not bundled in the release.

```powershell
./build.ps1 -GameDir 'C:\Minecraft\game' -Jdk 'C:\Java\jdk-21' -Zig 'C:\Zig\zig.exe' -SeedCrackerApiJar 'C:\deps\seedcrackerX-2.15.6.jar'
```

Use `-Libraries` if the launcher libraries are stored outside the game directory. Use `-ApiJar` to specify a Fabric API JAR explicitly. The script compiles against the local intermediary client, builds the native library, runs the checks, and prints the SHA-256 of the JAR in `dist`. Tests cover seed history, input, API integration, surface rendering, and all three dimensions. In-game verification is separate.

## Dependencies

Predictions use [Cubiomes](https://github.com/Cubitect/cubiomes) with changes from [SeedForge](https://github.com/fwsoapy/seedforge). Their MIT license notices are included. Public releases use SeedLens's own structure symbols. Game files, other mods, private settings and third-party icon packs are excluded.

