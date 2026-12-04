# LDCubicChunks

An **unofficial fork** of [Cubic Chunks](https://github.com/OpenCubicChunks/CubicChunks) by the
[OpenCubicChunks](https://github.com/OpenCubicChunks) developers, maintained by
[Mica Technologies](https://github.com/Mica-Technologies) for **Minecraft Forge 1.12.2 only**.
"LD" is for Limitless Development, the prefix all of our mod forks carry.

Cubic Chunks extends Minecraft's world height and depth. It splits the world into 16×16×16 cubes
instead of 16×256×16 columns, so the only height limit left is the size of a 32-bit integer.

> ### ⚠️ This is not the official Cubic Chunks mod
>
> - This repository is **not affiliated with, endorsed by, or supported by the OpenCubicChunks
>   developers.**
> - Builds published here are **not** the official mod. They are our own builds, with our own
>   changes, and they carry our own version numbers.
> - **Do not report problems with this fork to the upstream project.** The OpenCubicChunks
>   developers did not write these changes and cannot support them.
> - This fork is maintained for our own servers and modpack. We do not offer support for it
>   outside of that.
> - **If you want Cubic Chunks, use the official mod:** the
>   [upstream repository](https://github.com/OpenCubicChunks/CubicChunks) and its
>   [CurseForge page](https://www.curseforge.com/minecraft/mc-mods/opencubicchunks). For versions
>   after 1.12.2, see [CubicChunks2](https://github.com/OpenCubicChunks/CubicChunks2).

## Why this fork exists

Our servers and modpack run **Forge 1.12.2**. This fork keeps Cubic Chunks building on our
release infrastructure. It is where we work on compatibility with the mods in our pack, and on
moving existing worlds over to Cubic Chunks without losing data.

**Scope of support:**

| | |
|---|---|
| **Minecraft version** | 1.12.2 |
| **Mod loader** | Forge only |
| **Other versions** | Not supported here. Use the [official mod](https://github.com/OpenCubicChunks/CubicChunks) |

We track only the `MC_1.12` line. The branches upstream keeps for other Minecraft versions were
not carried into this fork.

### A drop-in replacement

Only the names you see changed: the repository, the jar's file name and the name shown in the mod
list. The mod id (`cubicchunks`), the Java packages, the API and the save format are all
upstream's. So addons written for Cubic Chunks, such as
[CubicWorldGen](https://github.com/OpenCubicChunks/CubicWorldGen), keep working. Existing Cubic
Chunks worlds load unchanged.

### Downloads

Builds are published to this repository's [Releases](../../releases) page.

- **Releases** are versioned `1.12.2-YYYY.MM.DD` and are the ones to use.
- **Pre-releases** are cut automatically on every push to `MC_1.12`. They are not guaranteed to
  be stable, and they are pruned after 90 days.

Use the jar with no classifier: `LDCubicChunks-<version>.jar`.

---

## Building

You need **git** and **JDK 17** to run Gradle. The mod itself compiles to Java 8; Gradle
downloads a Java 8 toolchain on its own if none is installed.

The build depends on a git submodule (`buildSrc`, upstream's
[CubicGradle](https://github.com/OpenCubicChunks/CubicGradle) plugins), so clone recursively:

```sh
git clone --recursive https://github.com/Mica-Technologies/LDCubicChunks.git
```

If you already cloned without `--recursive`:

```sh
git submodule update --init --recursive
```

Then, on Windows without the `./`:

```sh
./gradlew build        # compile, run the unit tests, produce the jars in build/libs/
./gradlew runClient    # dev client, in run/
./gradlew runServer    # dev dedicated server, in run/server/
```

A local build is versioned from git as `1.12.2-0.0.<commits>.0-SNAPSHOT`, upstream's scheme,
which sorts below every dated release. Only the release workflow stamps a date, through
`-PmodVersionOverride=<date>`.

## Development environment

The build uses ForgeGradle 6. In IntelliJ IDEA, open the project folder as a Gradle project,
then run `./gradlew genIntellijRuns` to create the client and server run configurations. The
[Minecraft Development plugin](https://plugins.jetbrains.com/plugin/8327-minecraft-development)
is recommended.

The run configurations already pass the JVM options the mod needs, including:

- `-Dfml.coreMods.load=io.github.opencubicchunks.cubicchunks.core.asm.coremod.CubicChunksCoreMod`:
  loads the core mod, which the mixins need.
- `-Dmixin.debug.export=true`: writes the classes after mixins are applied to `run/.mixin.out/`,
  useful for debugging mixins.
- `-Dcubicchunks.debug=true`: turns on Cubic Chunks' debug options, including items that are not
  normally there.
- `-XX:-OmitStackTraceInFastThrow`: some failures otherwise show up as an exception with no stack
  trace.

## Credits and acknowledgements

Cubic Chunks is the work of the **OpenCubicChunks** developers and contributors. **All original
credit goes to them.** This fork exists only to keep the 1.12.2 line building and to adapt it to
our own pack.

- Created and maintained upstream by **Barteks2x**, with **Cuchaz** and **Razaekel**.
- Based on Cuchaz's Tall Worlds mod. Initial idea and first implementation by **Robinton**.
- Notable contributors include Cyclonit, xcube16, Boreeas, Foghrye4, DaPorkchop_, Malte Schütze
  and many others. See the [upstream contributors](https://github.com/OpenCubicChunks/CubicChunks/graphs/contributors).
- Thanks to jellysquid3 for allowing the Phosphor light engine to be used under the MIT license.

Upstream project: <https://github.com/OpenCubicChunks/CubicChunks>

### Third-party code

- **Async chunk loading.** The asynchronous chunk loading executor in
  `io.github.opencubicchunks.cubicchunks.core.server.chunkio.async.forge` is based on parts of
  [MinecraftForge](https://github.com/MinecraftForge/MinecraftForge) and licensed under the
  [GNU Lesser General Public License v2.1](http://www.gnu.org/licenses/lgpl-2.1.html)
  ([original license text](https://github.com/MinecraftForge/MinecraftForge/blob/279380b4f1aa02a4df5e2b323c11ca6ab1531431/LICENSE-new.txt),
  [original sources](https://github.com/MinecraftForge/MinecraftForge/tree/279380b4f1aa02a4df5e2b323c11ca6ab1531431/src/main/java/net/minecraftforge/common/chunkio)).
- **Phosphor.** The `io.github.opencubicchunks.cubicchunks.core.lighting.phosphor` package is
  based on Phosphor, MIT licensed, © 2018 PhiPro95 and Mathe172, © 2021 jellysquid_.

The full notices are in [NOTICE.md](NOTICE.md).

## License

Unchanged from upstream: **[MIT](license.txt)**, © OpenCubicChunks and contributors, with the
third-party exceptions above. Nothing has been relicensed.
