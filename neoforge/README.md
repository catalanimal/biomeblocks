# BiomeBlocks (NeoForge, Minecraft 26.4.1)

The NeoForge version of BiomeBlocks. It behaves the same as Fabric 1.0.1: biome-colored blocks keep their biome color as items. It is client-side only.

Built and tested with NeoForge 26.4.1.4-beta. No other mods are needed.

## Building

You need JDK 25, with `JAVA_HOME` pointing at it.

    gradlew.bat build

The jar will be at `build/libs/biomeblocks-neoforge-1.0.1+26.4.1.jar`.

## Automated in-game test

    gradlew.bat runClientTest

This installs the built jar in a separate test folder (`run-test/`), opens the game, moves a small stage through several biomes, and checks the color of held and dropped items. Look for `RESULT DONE checks=... failures=0` in the output. A failed check does not fail the Gradle build, so read that line. Screenshots go to `run-test/screenshots/`.

## Differences from the Fabric project

- `BiomeBlocks.java` starts through NeoForge's `@Mod` instead of Fabric's `ClientModInitializer`. The color logic is the same.
- The three mixins and `biomeblocks.mixins.json` are identical copies. If you change them in one project, change them in the other.
- `META-INF/neoforge.mods.toml` replaces `fabric.mod.json`.