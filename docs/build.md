## Building for 1.21.11

Use PowerShell 7, Git, JDK 21, Zig 0.13.0 and a local Fabric profile that has launched at least once with Fabric API installed. Supply a SeedCrackerX 2.15.6 JAR as a compile-time API dependency. It is not bundled in the release.

```powershell
./build.ps1 -GameDir 'C:\Minecraft\game' -Jdk 'C:\Java\jdk-21' -Zig 'C:\Zig\zig.exe' -SeedCrackerApiJar 'C:\deps\seedcrackerX-2.15.6.jar'
```

Use `-Libraries` if the launcher libraries are stored outside the game directory. Use `-ApiJar` to specify a Fabric API JAR explicitly. The script compiles against the local intermediary client, builds the native library, runs the checks, and prints the SHA-256 of the JAR in `dist`. Tests cover seed history, input, API integration, surface rendering, and all three dimensions. In-game verification is separate.

## Dependencies

Predictions use [Cubiomes](https://github.com/Cubitect/cubiomes) with changes from [SeedForge](https://github.com/fwsoapy/seedforge). Their MIT license notices are included. Public releases use SeedLens's own structure symbols. Game files, other mods, private settings and third-party icon packs are excluded.


## Experimental ports

After preparing the native source tree with build.ps1, run the following command using Python 3.12. Supply the actual target client remapped into intermediary names, a directory with the matching Fabric API nested JARs (base, lifecycle events, rendering), the launcher library directory, SeedCrackerX API JAR and Zig. The build directory for each target must be clean. The script compiles against the target client, selects its native generator version, and runs terrain and seed transfer checks.

```powershell
py -3.12 port.py 1.21.9 C:\Java\jdk-21\bin client-intermediary.jar api libraries seedcrackerX-2.15.6.jar C:\Zig\zig.exe
```

## Legacy Fabric 1.12.2

Prepare the patched native sources with build.ps1. Place an intermediary client built with the matching Legacy Fabric mappings at build/ports/1.12.2/intermediary.jar and include the legacy LWJGL 2, Gson, JNA, Mixin and Loader JARs in the launcher library directory. Run the following command using JDK 21 to produce Java 17 class files.

    py -3.12 legacy.py C:\Java\jdk-21\bin C:\Minecraft\libraries C:\Zig\zig.exe

This version uses separate Legacy Fabric mixins and requires Java 17 at runtime. Loaded terrain and seed import are unavailable.
