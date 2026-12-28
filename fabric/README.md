# BiomeBlocks (Fabric, Minecraft 26.4.1)

A client-side mod. Blocks that change color by biome (grass blocks, short and tall grass, ferns, oak/jungle/acacia/dark oak/mangrove leaves, vines, and modded blocks that use biome tints) keep that biome color as items.

| Where the item is | Color comes from |
|---|---|
| Lying on the ground | the biome the dropped item is in |
| Your inventory, hotbar, first-person hand | the biome you're standing in |
| Held by another player or mob, on an armor stand, in an item frame | the biome that entity is in |

## How it works

In 26.4, each block's in-world color comes from a `BlockTintSource`, which you can get with `Minecraft.getBlockColors().getTintSources(state)`. When the game prepares a tinted item model (`CuboidItemModelWrapper.update`), the mod replaces the item's fixed default color with the color the block's own tint source would give at the item's position. So:

- No list of blocks to maintain. Any block item whose model is already tinted is handled, including modded ones.
- Blocks with a fixed color (spruce and birch leaves) stay the same, since their in-world color doesn't change by biome either.
- Items with no tint layers (sugar cane, for example, whose item picture is pre-colored) are left alone.

## Building

You need **JDK 25** (for example, Eclipse Temurin 25).

```
cd fabric
./gradlew build          # Windows: gradlew.bat build
```

The mod jar will be at `build/libs/biomeblocks-fabric-1.0.1+26.4.1.jar`. Put it in your `.minecraft/mods` folder along with **Fabric Loader 0.20.1+** for 26.4.1. Fabric API is listed as a build dependency, but the mod doesn't need it at runtime.

To test without touching your normal install, run `./gradlew runClient`.

## Files

- `BiomeBlocks.java`: the color logic and position lookup
- `mixin/CuboidItemModelWrapperMixin.java`: swaps the item's tint colors
- `mixin/EntityRenderDispatcherMixin.java`: items shown by any entity use that entity's position
- `mixin/ItemEntityRendererMixin.java`: dropped items use their own position (backup hook)

## Automated screenshot test

`gradlew runClientGameTest` starts the game with the mod, builds a test stage, switches it through several biomes with `/fillbiome`, and saves screenshots to `build/run/clientGameTest/screenshots/`. The test code is in `src/gametest/` and isn't included in the mod jar. Its one patch (`HeadlessGlMixin`) is only there so the game can open a window on a machine with no graphics card.
