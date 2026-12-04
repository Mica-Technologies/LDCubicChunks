# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Purpose

**LDCubicChunks** is Mica Technologies' unofficial fork of
[Cubic Chunks](https://github.com/OpenCubicChunks/CubicChunks), scoped to **Minecraft 1.12.2 /
Forge only** and maintained for our own servers and modpack. Cubic Chunks replaces 16×256×16
columns with 16×16×16 cubes, removing the world height limit. It is a coremod: most of it is
Mixins into vanilla and Forge.

The default branch is `MC_1.12`. Only the display name, jar name and repository carry the
fork's name: the mod id `cubicchunks`, the Java packages (`io.github.opencubicchunks...`), the API
and the save format are upstream's, so the jar stays a drop-in replacement for addons
(CubicWorldGen, RoughlyEnoughIDs) and existing worlds. Do not rename them without a decision.

## Upstream issues: never link them

Upstream's issue tracker is a source of bugs to fix, but **never reference an upstream issue in
anything that leaves this machine**: commits, PR bodies, our own issues, release notes, code
comments, docs. No `OpenCubicChunks/CubicChunks#N`, no upstream issue URLs. GitHub turns them into
backlinks, and we do not want to draw upstream's users here or support them. Describe a fix by
its symptom. Never comment on or react to anything upstream. Issue numbers live only in the local
plan (below).

## Commands

Gradle needs **JDK 17** (`JAVA_HOME`); the mod compiles to a Java 8 toolchain that Gradle finds
or downloads itself. `buildSrc` is a **git submodule** (upstream's CubicGradle plugins for the
version and the mixin configs): after cloning, `git submodule update --init --recursive`, or
Gradle cannot even configure.

```sh
./gradlew build                          # compile, unit tests, all jars -> build/libs/
./gradlew test                           # unit tests only
./gradlew test --tests cubicchunks.TestOpacityIndex   # one test class
./gradlew runClient                      # dev client, in run/
./gradlew runServer                      # dev dedicated server, in run/server/ (nogui)
./gradlew build -PmodVersionOverride=2026.01.01      # what CI does: stamps 1.12.2-2026.01.01
bash .github/scripts/server-smoke-test.sh            # boots a VanillaCubic world, checks region3d/
```

Never build while this repo's `runClient`/`runServer` is live: Gradle rewrites classes under the
running game.

## Architecture

- `src/main/java/io/github/opencubicchunks/cubicchunks/core/`: the mod. `asm/` holds the coremod
  (`coremod/CubicChunksCoreMod`) and the Mixins, grouped by config: `core` and `selectable`
  (required), `fixes`, `noncritical`, `core_sided.vanilla`/`core_sided.bukkit` (optional).
  `server/chunkio/` is cube storage (region2d/region3d), `lighting/` the light engine
  (Phosphor-based), `worldgen/`, `world/type/` the world types (`VanillaCubic`).
- `CubicChunksAPI/`: the API, an included build compiled into the main jar too (`api` source set).
- The mixin JSON configs (`src/main/resources/cubicchunks.mixins.*.json`) are committed and must
  list every mixin class. **Edit them by hand** when you add, move or delete a mixin class (keep
  the lists sorted). A config that lists a missing class logs an `InvalidMixinException` on every
  boot; a class missing from its config never applies. Do not run `./gradlew generateMixinConfigs`
  (upstream's generator, `mixinGen { }` in `build.gradle.kts`): on Windows it writes every config
  with empty lists.
- A world is cubic only if its world type is cubic, it was saved as cubic, or config forces it
  (`CommonEventHandler`). A server on a vanilla world runs the mixins but not cubic storage.

## Conventions & gotchas

- **Versions:** releases are `1.12.2-YYYY.MM.DD`, stated by CI through `-PmodVersionOverride`.
  Local builds get upstream's `1.12.2-0.0.<commits>.0-SNAPSHOT`, which sorts below every release.
- **Shippable jar:** `LDCubicChunks-<version>.jar` (reobfuscated shadow jar, no classifier). The
  `-dev` jar is what dev runs put on the classpath.
- **The `-dev` jar must not carry `ForceLoadAsMod`.** Mixin then registers it as a reparseable
  coremod, Forge's classpath scan skips it, and the `@Mod` never loads in dev runs (coremod and
  mixins still do, so it looks half-working).
- **License headers are checked** (`license` plugin, strict). `HEADER.txt` uses `${project}`
  from `projectName` in `gradle.properties`, so do not change `projectName` for branding.
- **CI:** `.github/workflows/` follows dev-configurations' `minecraft-mod-workflows` template
  (FG6 + submodule variant); deltas are listed at the top of each workflow. A push to `MC_1.12`
  publishes a public pre-release.
- **MCMCP:** this repo is an `mcmcp-deploy` target: `run/mods` (client, port 25626) and
  `run/server/mods` (dev server, port 25627). Mute the client (`run/options.txt`).
- **Plans:** `docs/agent-plans/MASTER_PLAN.md` (gitignored) holds the roadmap: upstream bug
  triage, MCMCP testing, Alto pack compatibility, REID/JEID world upgrades. Read its STATUS first.
- **Git:** commit identity is `mica-alex` (check `git config user.email`). Stage exact paths. Push
  only when the user says so in the session.
